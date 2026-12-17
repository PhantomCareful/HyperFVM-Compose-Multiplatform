package com.careful.hyperfvm.compose.desktop

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberDialogState
import androidx.compose.ui.window.rememberWindowState
import com.careful.hyperfvm.compose.HyperFVMApp
import com.careful.hyperfvm.compose.data.settings.CloseAction
import com.careful.hyperfvm.compose.data.settings.SettingsStore
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.platform.DesktopAppEnv
import com.careful.hyperfvm.compose.ui.theme.keyColorFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import java.awt.GraphicsEnvironment
import java.awt.Toolkit
import java.io.File

/**
 * Windows 桌面入口：窗口 + 托盘常驻。
 *
 * 生命周期约定（与 Android 不同，桌面端没有「系统管家」来托住进程）：
 * - 点窗口右上角的关闭按钮**不退出**，只是把窗口收回托盘，进程继续跑；
 * - 托盘图标左键单击 / 右键菜单第一项 = 重新显示窗口；
 * - 托盘右键菜单的「退出」才是真正的结束；
 * - 重复双击启动不会开第二个窗口：后启动的进程把激活请求递给已在跑的实例后立刻退出
 *   （见 [SingleInstance]），已有窗口则从托盘 / 最小化状态回到前台。
 *
 * 界面与数据全部来自 :shared，这里只做窗口与托盘的壳。
 */
/** 安装包生成 AppCDS 归档时用的命令行参数（见 HyperFVM.iss）。 */
private const val CdsTrainArg = "--cds-train"

/** 训练模式的数据目录：落在用户临时目录，与真实配置/缓存/单实例隔离。 */
private const val CdsTrainDataDirProperty = "hyperfvm.dataDir"

fun main(args: Array<String>) {
    configureRenderApi()
    // 安装包装完文件后会以 --cds-train 静默跑一遍完整启动流程再正常退出：JVM 退出时把新版
    // AppCDS 归档（app.jsa）写好，升级后第一次打开也是热启动，不必再冷加载好几秒。
    // 训练跑在临时数据目录里，不碰用户的真实数据，也不必抢单实例锁。
    val cdsTraining = args.contains(CdsTrainArg)
    val trainDir = if (cdsTraining) {
        // 训练只关心把类加载与渲染路径走一遍，不联网：把 HTTP(S) 指到没有监听的本地端口，
        // 安装阶段不会偷偷下载数据包 / 配置或刷接口，各仓库按离线路径失败即可。
        System.setProperty("http.proxyHost", "127.0.0.1")
        System.setProperty("http.proxyPort", "1")
        System.setProperty("https.proxyHost", "127.0.0.1")
        System.setProperty("https.proxyPort", "1")
        System.setProperty("http.nonProxyHosts", "")
        File(System.getProperty("java.io.tmpdir"), "HyperFVM-cds-train").also {
            runCatching { it.deleteRecursively() }
            System.setProperty(CdsTrainDataDirProperty, it.absolutePath)
        }
    } else {
        null
    }
    // 环境与设置在窗口出现之前就建好：首帧直接是用户上次选择的配色。
    val env = DesktopAppEnv()

    // 单实例：已经有一个在跑时，这一次启动只负责把它的窗口唤到前台，自己不再开窗口。
    // dev 版（不是 Gradle 注入版本号的那种）单独用一格实例目录，免得 IDE 里调试时
    // 把用户装好的正式版顶掉。
    val instance = if (cdsTraining) {
        null
    } else {
        val instanceDir = File(env.filesDir, if (env.appVersionName == "dev") "instance-dev" else "instance")
        val acquired = SingleInstance.acquire(instanceDir)
        if (acquired == null) {
            val delivered = SingleInstance.requestActivate(instanceDir)
            println("[single-instance] 已有实例在运行，激活请求送达=$delivered")
            return
        }
        acquired.also { it.start() }
    }

    val store = SettingsStore(env)
    // 桌面端没有下载通知这类外部入口，仍保留同一个参数以复用 Android 的根组合函数。
    val pendingRoute = MutableStateFlow<Route?>(null)

    application {
        var windowVisible by remember { mutableStateOf(true) }
        // 训练模式下的启动完成标记：启动流程走完（含预热的各页组合）后退出。
        var bootComplete by remember { mutableStateOf(false) }
        // 「屏幕高度 80%，长宽比 16:9」；如果 80% 会盖到任务栏，就退到可用高度。
        // 在窗口创建前直接按 AWT 的屏幕尺寸算好（AWT 的用户单位跟 Compose 的 dp 在这里是同一套），
        // 窗口首帧就是最终尺寸并居中，不用先按占位尺寸出现再二次调整。
        val initialWindowSize = remember {
            val screen = Toolkit.getDefaultToolkit().screenSize
            val work = GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds
            val height = minOf((screen.height * 0.8f).toInt(), work.height)
            val width = height * 9 / 16
            println("[window] screen=${screen.width}x${screen.height} work=${work.width}x${work.height} -> ${width}x$height")
            DpSize(width.dp, height.dp)
        }
        val windowState = rememberWindowState(
            size = initialWindowSize,
            position = WindowPosition(Alignment.Center),
        )

        // 托盘与菜单共用：最小化状态也一并复位，否则「显示」之后窗口还是收起的。
        fun showWindow() {
            windowState.isMinimized = false
            windowVisible = true
        }

        // 托盘的图标建在 AWT/Win32 侧（见 AppTray），右键菜单是独立的 Compose 窗口
        // （见 TrayMenuWindow），这里只把两边接起来。
        val menuHost = remember { TrayMenuHost() }
        val tray = remember {
            AppTray(
                onShowWindow = ::showWindow,
                onMenuRequest = menuHost::showAt,
            )
        }
        if (!cdsTraining) {
            DisposableEffect(tray) {
                onDispose { tray.uninstall() }
            }
        }

        // 菜单窗口首次右键时才挂载：启动时不必为一个还没人用的隐藏窗口
        // 多建一个带整套主题的 Compose 窗口，首帧更快出现。
        if (menuHost.mounted) {
            // 菜单的配色跟随设置：单独一个窗口不共享主窗口的 MiuixTheme，所以参数要显式传。
            val settings = store.settings
            TrayMenuWindow(
                host = menuHost,
                colorMode = settings.colorMode,
                keyColor = keyColorFor(settings.keyColorIndex),
                paletteStyle = settings.paletteStyle,
                colorSpec = settings.colorSpec,
                onShowWindow = ::showWindow,
                onExit = ::exitApplication,
            )
        }

        if (cdsTraining) {
            // 训练窗口必须处于“显示”状态：Skiko 的帧循环只在窗口 showing 时真正绘制，
            // 隐藏窗口不会推进 Compose 的帧时钟，预热会停在 withFrameNanos 上。
            // 用无边框、不抢焦点、不进任务栏的对话框窗口摆到屏幕外：用户看不到，
            // 但组合、布局、绘制与启动预热都照真实路径跑完。
            val trainState = rememberDialogState(
                size = initialWindowSize,
                position = WindowPosition((-16000).dp, (-16000).dp),
            )
            DialogWindow(
                onCloseRequest = ::exitApplication,
                state = trainState,
                visible = true,
                title = "HyperFVM",
                undecorated = true,
                resizable = false,
                focusable = false,
                alwaysOnTop = false,
            ) {
                LaunchedEffect(bootComplete) {
                    if (!bootComplete) return@LaunchedEffect
                    // 启动流程已经走完：稍等片刻让首帧与后续组合落稳，再正常退出。
                    // 必须是正常退出（不是强杀），JVM 才会在关闭阶段写出 AppCDS 归档。
                    delay(800)
                    exitApplication()
                }
                // 兜底：画面环境异常导致启动流程迟迟不完成时，也不能把安装卡住。
                LaunchedEffect(Unit) {
                    delay(30_000)
                    exitApplication()
                }
                HyperFVMApp(
                    env = env,
                    store = store,
                    pendingRoute = pendingRoute,
                    onBootComplete = { bootComplete = true },
                )
            }
        } else {
            Window(
                // 关闭按钮的行为由设置决定：默认收回托盘继续跑（桌面端没有系统管家托住进程），
                // 选「直接退出」才结束进程。托盘菜单里的「退出」始终直接退出，不受这个设置影响。
                onCloseRequest = {
                    if (store.settings.closeAction == CloseAction.Exit) {
                        exitApplication()
                    } else {
                        windowVisible = false
                    }
                },
                state = windowState,
                visible = windowVisible,
                title = "HyperFVM",
                icon = AppIcon,
            ) {
                LaunchedEffect(tray) {
                    // 托盘图标绘制与 Win32 注册放到首帧之后再装：先让主窗口的启动页出现，托盘稍后补上。
                    withFrameNanos { }
                    withFrameNanos { }
                    tray.install()
                }

                // 第二次双击启动时，另一个进程会通过单实例通道把请求送到这里：
                // 走和托盘左键单击同一条路径把窗口拉回来。状态写入要等下一帧才落到 AWT
                // 窗口上，所以这里直接把窗口置为可见再要焦点，否则 toFront 可能作用在
                // 还隐藏着的窗口上、顶不到最前面。
                LaunchedEffect(Unit) {
                    while (true) {
                        instance?.activateRequests?.receive()
                        showWindow()
                        window.isVisible = true
                        // 第二个进程已经把前台权限让过来了（见 SingleInstance）；这里再「临时置顶」兜一次底，
                        // 保证窗口真的冒到最前面，而不是只闪一下任务栏。
                        window.isAlwaysOnTop = true
                        window.isAlwaysOnTop = false
                        window.toFront()
                        window.requestFocus()
                    }
                }
                HyperFVMApp(
                    env = env,
                    store = store,
                    pendingRoute = pendingRoute,
                )
            }
        }
    }

    // 训练结束顺手清掉临时数据目录（个别文件还被后台线程占用时删不掉也无妨，下次训练开头会清）。
    if (trainDir != null) runCatching { trainDir.deleteRecursively() }

    // 正常退出时把锁和端口文件一起清掉；被强杀的情况由操作系统释放锁。
    instance?.close()
}

/**
 * Windows 桌面端默认走 OpenGL 渲染。
 *
 * Skiko 在 Windows 上默认用 Direct3D，miuix 的 RuntimeShader 首次绘制会在 RenderThread
 * 同步编译，每次新页面的第一条着色器管线要几百毫秒，表现为首次进入二级页整帧冻结。
 * OpenGL 下同一批着色器编译快一个数量级、渲染效果一致。显式设置了 SKIKO_RENDER_API
 * 或 skiko.renderApi 时尊重外部覆盖；ARM64 版 Skiko 不支持 OpenGL，保持默认。
 */
private fun configureRenderApi() {
    if (!System.getProperty("os.name").orEmpty().startsWith("Windows", ignoreCase = true)) return
    val arch = System.getProperty("os.arch").orEmpty().lowercase()
    if (arch.contains("aarch64") || arch.contains("arm64")) return
    if (System.getenv("SKIKO_RENDER_API") != null) return
    if (System.getProperty("skiko.renderApi") != null) return
    System.setProperty("skiko.renderApi", "OPENGL")
}
