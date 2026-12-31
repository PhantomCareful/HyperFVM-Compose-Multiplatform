package com.careful.hyperfvm.compose

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import com.careful.hyperfvm.compose.data.bilibili.BiliAccount
import com.careful.hyperfvm.compose.data.cardanim.CardAnimGenerateController
import com.careful.hyperfvm.compose.data.cardanim.ServiceCardAnimGenerateRunner
import com.careful.hyperfvm.compose.data.datapack.DataPackRepository
import com.careful.hyperfvm.compose.data.datapack.ServiceDataPackRunner
import com.careful.hyperfvm.compose.data.fraud.FraudAuthKey
import com.careful.hyperfvm.compose.data.image.DataImageDownloadController
import com.careful.hyperfvm.compose.data.image.ServiceDownloadRunner
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.index.ServiceDataIndexRunner
import com.careful.hyperfvm.compose.data.settings.SettingsStore
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.platform.AndroidAppEnv
import com.careful.hyperfvm.compose.platform.AppLaunchTarget
import com.careful.hyperfvm.compose.platform.notificationRouteForIntent
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_LIGHT
import kotlinx.coroutines.flow.MutableStateFlow
import org.lsposed.hiddenapibypass.HiddenApiBypass

class MainActivity : ComponentActivity() {

    /**
     * 外部入口（目前是下载通知）指定的二级页面，交给 Compose 侧的导航器消费。
     * 导航完成后由 [HyperFVMApp] 置回 null，同一个请求不会被重复执行。
     */
    private val pendingRoute = MutableStateFlow<Route?>(null)

    /** 平台环境：onNewIntent 里也要用它撤完成态通知，所以提升到字段。 */
    private lateinit var env: AndroidAppEnv

    /** 已经写进 `ApplicationInfo` 的预见式返回取值；与设置同值时不再触发重建。 */
    private var appliedPredictiveBack: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // 平台环境与设置仓库在 setContent 之前建好，保证首帧就是用户上次选择的配色。
        // 同时要赶在 super.onCreate 之前把预见式返回写进 ApplicationInfo：
        // 系统在这一步决定返回手势走不走 OnBackInvokedDispatcher，晚写要等下次重建才生效。
        env = AndroidAppEnv(applicationContext)
        // 哔哩哔哩登录态（扫码登录留下的 Cookie）：启动时从磁盘读回，
        // 公告请求与账号页都直接读它，不必各自再碰一次存储（Activity 重建重复调用会直接返回）。
        BiliAccount.init(env)
        val store = SettingsStore(env)
        applyPredictiveBack(store.settings.predictiveBack)

        super.onCreate(savedInstanceState)

        // 系统启动画面默认带淡出退场动画，会和下方同形的 Compose splash 叠出一次淡入淡出式的闪烁。
        // 这里接管退出：等应用首帧（SplashCover）画好时直接移除系统视图，无缝交接给 Compose。
        splashScreen.setOnExitAnimationListener { it.remove() }

        // 查黑接口的 KEY 由 BuildConfig 注入，共享层通过 FraudAuthKey 读取。
        FraudAuthKey.value = BuildConfig.FRAUD_AUTH_KEY
        // 下载通知要跳回当前 Activity：共享层拿不到这个类，启动时注入一次。
        AppLaunchTarget.activityClass = MainActivity::class.java

        // 下载任务由前台服务执行：需要通知栏进度与暂停/取消按钮。
        DataImageDownloadController.runner = ServiceDownloadRunner(applicationContext)
        // 批量生成动态图同样由前台服务执行：生成期间在通知栏展示实时进度。
        CardAnimGenerateController.runner = ServiceCardAnimGenerateRunner(applicationContext)
        // 数据包下载 / 安装同样由前台服务保活：期间在通知栏展示进度，结束自动撤掉通知。
        DataPackRepository.foregroundRunner = ServiceDataPackRunner(applicationContext)
        // 数据索引构建也由前台服务保活：退到后台继续解析，本轮任务结束后自动撤掉通知。
        DataIndexBuilding.foregroundRunner = ServiceDataIndexRunner(applicationContext)

        // 只在首次创建时读启动参数：配置变更重建时返回栈已从 Bundle 恢复，
        // 再消费一次会把用户从当时所在的页面重新拽到数据图页。
        // （代价是进程被回收后再点通知会回到主界面——这种场景下 savedInstanceState
        // 同样非空，无法与配置变更区分，宁可不误跳。）
        if (savedInstanceState == null) applyRouteRequest(intent)

        setContent {
            // 系统栏图标的明暗必须跟着配色模式走，否则切到深色后状态栏会「黑底黑字」。
            val darkMode = when (store.settings.colorMode) {
                COLOR_MODE_LIGHT, COLOR_MODE_MONET_LIGHT -> false
                COLOR_MODE_DARK, COLOR_MODE_MONET_DARK -> true
                else -> isSystemInDarkTheme()
            }

            @Suppress("DEPRECATION") // Android 15 起标记废弃，低版本仍需要它关掉小米等机型的对比度遮罩。
            DisposableEffect(darkMode) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkMode },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkMode },
                )
                // 透明系统栏关闭对比度遮罩：小米等设备会强制给状态栏/导航栏加半透明
                // 遮罩，叠在查看器黑底/图片上会发灰。
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
                onDispose {}
            }

            // 预见式返回的运行时切换：写完 ApplicationInfo 后无转场重建一次。
            // 重建出的新实例在 onCreate 开头读到同样的值，不会反复触发。
            LaunchedEffect(store.settings.predictiveBack) {
                val enabled = store.settings.predictiveBack
                if (enabled == appliedPredictiveBack) return@LaunchedEffect
                applyPredictiveBack(enabled)
                // 重建自己会把整个界面再播一遍进出场，前后各压一次窗口动画。
                @Suppress("DEPRECATION")
                overridePendingTransition(0, 0)
                recreate()
                @Suppress("DEPRECATION")
                overridePendingTransition(0, 0)
            }

            HyperFVMApp(env = env, store = store, pendingRoute = pendingRoute)
        }

        installStableSystemBarInsets()
    }

    /**
     * 把窗口分发给 Compose 的 statusBars insets 固定为「忽略可见性」时的真实占位。
     *
     * 图片查看器打开时会隐藏状态栏内容，系统随之把 statusBars 的 insets 报成 0，
     * 所有按 insets 留白的页面都会跟着收缩、上移。这里在内容视图上把 statusBars
     * 替换成它忽略可见性时的真实高度，并保持可见标记：状态栏内容可以消失，
     * 但占位不变，查看器内外布局都不收缩。systemBars 由各系统栏 insets 取最大值
     * 合成，固定 statusBars 后它也会一起保持稳定。
     *
     * 系统栏显示/隐藏本身带过渡动画（例如退出查看器时恢复状态栏显示）。动画期间
     * 平台不再走 onApplyWindowInsets，而是通过 WindowInsetsAnimation 回调逐帧派发
     * 动画中的原始 insets：statusBars 会从 0 逐渐长回真实高度，Compose 在动画回调里
     * 直接拿它更新布局，页面顶栏会先跳到状态栏位置再落回。这里同时挂上动画回调，
     * 对动画中的 insets 做同样的固定并继续向子树派发，让 Compose 始终拿到稳定值。
     */
    private fun installStableSystemBarInsets() {
        val content = findViewById<View>(android.R.id.content) ?: return
        ViewCompat.setOnApplyWindowInsetsListener(content) { _, insets ->
            stabilizeStatusBarInsets(insets)
        }
        ViewCompat.setWindowInsetsAnimationCallback(
            content,
            object : WindowInsetsAnimationCompat.Callback(
                WindowInsetsAnimationCompat.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE,
            ) {
                override fun onProgress(
                    insets: WindowInsetsCompat,
                    runningAnimations: MutableList<WindowInsetsAnimationCompat>,
                ): WindowInsetsCompat = stabilizeStatusBarInsets(insets)
            },
        )
        ViewCompat.requestApplyInsets(content)
    }

    /** 把 statusBars 固定为忽略可见性时的真实占位，可见标记保持 true。 */
    private fun stabilizeStatusBarInsets(insets: WindowInsetsCompat): WindowInsetsCompat {
        val statusBars =
            insets.getInsetsIgnoringVisibility(WindowInsetsCompat.Type.statusBars())
        return WindowInsetsCompat.Builder(insets)
            .setInsets(WindowInsetsCompat.Type.statusBars(), statusBars)
            .setInsetsIgnoringVisibility(WindowInsetsCompat.Type.statusBars(), statusBars)
            .setVisible(WindowInsetsCompat.Type.statusBars(), true)
            .build()
    }

    /**
     * 把预见式返回开关写进 [ApplicationInfo]。
     *
     * `enableOnBackInvokedCallback` 没有公开的 setter，只能反射隐藏方法
     * `setEnableOnBackInvokedCallback(boolean)`；调用前先让 HiddenApiBypass 把这个
     * 方法签名单列进豁免名单，反射才不会被打回。Android 14（API 34）起才有这个
     * 运行时接口，更低版本直接跳过（设置页也不会显示这一项）。
     */
    private fun applyPredictiveBack(enabled: Boolean) {
        appliedPredictiveBack = enabled
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
        HiddenApiBypass.addHiddenApiExemptions(
            "Landroid/content/pm/ApplicationInfo;->setEnableOnBackInvokedCallback",
        )
        runCatching {
            ApplicationInfo::class.java
                .getDeclaredMethod("setEnableOnBackInvokedCallback", Boolean::class.javaPrimitiveType)
                .apply { isAccessible = true }
                .invoke(applicationInfo, enabled)
        }
    }

    // Activity 是 singleTop + CLEAR_TOP 复用的，新 Intent 要显式替换旧值，
    // 否则 getIntent() 会一直返回启动时那一个。
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyRouteRequest(intent)
    }

    /** 把外部入口的通知 Intent 翻译成一次导航请求（数据图合集 / App 自更新都在共享层翻译）。 */
    private fun applyRouteRequest(intent: Intent?) {
        val route = notificationRouteForIntent(intent, env) ?: return
        pendingRoute.value = route
    }
}
