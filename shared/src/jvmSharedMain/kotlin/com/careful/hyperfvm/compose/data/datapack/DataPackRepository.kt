package com.careful.hyperfvm.compose.data.datapack

import com.careful.hyperfvm.compose.data.avatar.AvatarRepository
import com.careful.hyperfvm.compose.data.catalog.CatalogKind
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageState
import com.careful.hyperfvm.compose.data.foodContest.FoodContestRepository
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.limitShop.LimitShopRepository
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggRepository
import com.careful.hyperfvm.compose.data.newYear.ExchangeShopRepository
import com.careful.hyperfvm.compose.data.newYear.NewYearRepository
import com.careful.hyperfvm.compose.data.oddsDisclosure.OddsDataRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.scoreShop.ScoreShopRepository
import com.careful.hyperfvm.compose.data.startup.MainEntryGate
import com.careful.hyperfvm.compose.data.totalPay.TotalPayRepository
import com.careful.hyperfvm.compose.data.vip.VipRepository
import com.careful.hyperfvm.compose.data.wedding.WeddingRepository
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.URI
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/** 数据包的加载状态，首次启动界面据此渲染。 */
sealed interface DataPackState {

    /** 正在检查本地是否已安装数据包。 */
    data object Checking : DataPackState

    /** 本地没有数据包：首次使用，或数据被清理过。 */
    data object Missing : DataPackState

    /**
     * 正在下载数据包。[total] 为 0 表示版本文件没给出大小，
     * 界面只显示已下载的字节数。
     */
    data class Downloading(val received: Long, val total: Long) : DataPackState

    /** 压缩包已到手，正在解压并替换本地文件；索引与合集准备在就绪后放后台。 */
    data object Preparing : DataPackState

    /** 数据包就绪，可以进入主界面。 */
    data object Ready : DataPackState

    /** 下载、校验或解压失败：[message] 直接展示给用户，附带重试入口。 */
    data class Error(val message: String) : DataPackState
}

/**
 * 数据包仓储：所有随包分发的图片与概率公示都不打进安装包，而是从 Gitee 仓库
 * 下载一个 zip。
 *
 * 目录布局（zip 内与本地一致）：
 * ```
 * manifest.json                   版本信息，{ version, builtAt, fileCount }
 * data/odds_boxes.json            宝箱概率公示
 * data/odds_draws.json            抽奖概率公示
 * data/odds_sources.json          官方公示合集（概率公示页的来源列表）
 * images/{id}.webp|png            全部图片，id 即原来的资源名
 * ```
 *
 * 数据包不携带任何 XML 配置文件：道具表 / 续费表 / 扭蛋活动等一律读官方包
 * `config.data`（见 [com.careful.hyperfvm.compose.data.configPackage.GameConfigSource]），
 * 数据包只随 App 版本补充图片与概率公示这类静态资料，官方配置更新也不必重发数据包。
 *
 * 版本文件放在仓库根目录（版本信息很小，raw 直链不触发鉴权），
 * 数据包本体则放在 Releases 附件里——Gitee 对超过 10 MB 的仓库文件强制要求登录，
 * 附件地址（`/releases/download/...`）不需要。下载地址由版本文件的 url 字段给出，
 * 换版本只需重新发一个 Release 并改版本文件。
 *
 * 安装是「解压到 staging → 整体替换」的原子过程，中途失败不会破坏已有数据包。
 */
object DataPackRepository {

    /** 版本文件地址；仓库是发布公告 / 数据图共用的 hyper-fvm-updater。 */
    const val VersionUrl =
        "https://raw.giteeusercontent.com/phantom-careful/hyper-fvm-updater/raw/main/hyperfvm_data_version.json"

    /** 同一仓库的备用 raw 域名：主域名被 CDN 拦截时退到这里。 */
    private const val VersionUrlFallback =
        "https://gitee.com/phantom-careful/hyper-fvm-updater/raw/main/hyperfvm_data_version.json"

    private const val ConnectTimeoutMs = 15_000
    private const val ReadTimeoutMs = 60_000

    /**
     * 下载阶段遇到可恢复的网络中断（退后台被系统掐断连接、切网）时最多重试这么多轮。
     *
     * 退到后台时系统会断开后台连接（典型报错 Software caused connection abort）；
     * 等进程解冻 / 回到前台后，下一轮重试就能用断点续传接着下，不把这次中断报成失败。
     */
    private const val DownloadMaxRetries = 15

    /** 重试退避的上限（毫秒）：回到前台后最多等这么久就会重新连上。 */
    private const val DownloadRetryMaxDelayMs = 5_000L

    private val _state = MutableStateFlow<DataPackState>(DataPackState.Checking)
    val state: StateFlow<DataPackState> = _state.asStateFlow()

    /**
     * 下载 / 准备工作是否正在进行（不含失败）的布尔流。
     *
     * 进度字节每 64 KB 刷一次，普通订阅会跟着重组；这里先收敛成布尔值再去重，
     * 导航层用它做返回拦截时只在「开始 / 结束」两档变化。
     */
    val running: Flow<Boolean> = state
        .map { it is DataPackState.Downloading || it == DataPackState.Preparing }
        .distinctUntilChanged()

    /** 下载与安装不能并发：重复点「下载」只跑一次。 */
    private val mutex = Mutex()

    /**
     * 下载 / 安装期间的前台保活执行者：Android 在 MainActivity 启动时注入前台服务，
     * 桌面端保持空实现（没有系统通知）。通知内容与收尾由服务镜像 [state]：状态离开
     * 下载 / 安装后自动撤掉通知并停掉服务，成功与失败都不留在通知栏。
     */
    @Volatile
    var foregroundRunner: DataPackForegroundRunner = NoOpDataPackForegroundRunner

    /**
     * 数据包就绪后的后台准备：道具索引、合集条目与内容直达的几份配置。
     *
     * 用进程级作用域：离开更新页、切到其它页面都不打断它；解析进度由
     * [com.careful.hyperfvm.compose.data.index.DataIndexBuilding] 汇总，
     * 仪表盘顶部据此挂「正在构建数据索引」卡。
     */
    private val prepareScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** 当前这一轮后台准备；还在跑时不重复排下一轮。 */
    @Volatile
    private var prepareJob: Job? = null

    /** 本次进程是否已完成本地安装与就绪判定；Activity 重建会再调 [check]，靠它不重复跑。 */
    @Volatile
    private var initialized = false

    /** 图片索引是否已在本进程建好：启动时建过就不再重复列目录，避免清空缓存后又重解一遍。 */
    @Volatile
    private var imageIndexBuilt = false

    fun packDir(env: AppEnv): File = File(env.filesDir, "datapack")

    /** 放进 files 根目录的这个 zip，会在下次启动时被 [check] 自动安装掉。 */
    private const val IncomingPackName = "incoming.zip"

    fun dataDir(env: AppEnv): File = File(packDir(env), "data")

    fun imageDir(env: AppEnv): File = File(packDir(env), "images")

    /** 数据包内的一份数据文件；未安装或不存在时返回 null。 */
    fun dataFile(env: AppEnv, name: String): File? =
        File(dataDir(env), name).takeIf { it.isFile }

    /** 本地是否已安装数据包（以 manifest.json 为标记）。 */
    fun isInstalled(env: AppEnv): Boolean = File(packDir(env), "manifest.json").isFile

    /** 本地数据包版本号；未安装返回 0。 */
    fun installedVersion(env: AppEnv): Int = runCatching {
        JSONObject(File(packDir(env), "manifest.json").readText()).optInt("version")
    }.getOrDefault(0)

    /**
     * 在首帧之前同步定下初始状态：本地已安装就是 [DataPackState.Ready]，否则是
     * [DataPackState.Missing]。只做 manifest 存在性检查与图片索引，不碰网络也不解析概率表；
     * 那些交给后台的 [check]。
     *
     * 没有这一步时状态永远是 [DataPackState.Checking]，日常启动会先闪一帧「正在检查」；
     * Android 端在这里顺便建好图片索引，否则主界面首帧会有一瞬看到包里图片没加载出来。
     * 桌面端首帧不等列目录：状态先就绪，索引交给紧随其后的 [check] 在 IO 线程建，
     * 建好后由 [PackImages.version] 通知已组合的图片重新取图，窗口与启动页更早出现。
     */
    fun prime(env: AppEnv) {
        if (_state.value != DataPackState.Checking) return
        if (!isInstalled(env)) {
            _state.value = DataPackState.Missing
            return
        }
        if (isDesktopPlatform) {
            _state.value = DataPackState.Ready
            return
        }
        installImageIndex(env)
        _state.value = DataPackState.Ready
    }

    /**
     * 进程启动时调用一次：本地已安装就直接就绪（图片索引立即可用），
     * 否则进入 [DataPackState.Missing]，由首启界面引导下载。
     *
     * 道具索引、合集素材与内容直达的几份配置都不挡就绪：交给 [prepareInBackground]
     * 在后台补，重建进度显示在仪表盘顶部的卡片上，进合集页时也照旧按缺补。
     *
     * 下载 / 安装中的状态不会被重置（Activity 重建会再调一次），
     * 失败状态也保留到用户主动重试。
     */
    suspend fun check(env: AppEnv) {
        // 测试期旁路：把 zip 直接推到 files/incoming.zip，启动时就地装掉，不必再在设置里挑文件。
        // 装成功才删，失败留在原地——状态已是 Error，本次启动不会再去修它，下次启动再试。
        File(env.filesDir, IncomingPackName).takeIf { it.isFile }?.let { incoming ->
            installLocal(env, incoming)
            if (_state.value == DataPackState.Ready) incoming.delete()
        }
        if (initialized) return
        when (_state.value) {
            DataPackState.Preparing, is DataPackState.Downloading, is DataPackState.Error -> return
            else -> Unit
        }
        withContext(Dispatchers.IO) {
            if (!isInstalled(env)) {
                // 索引与概率表都清空：首次启动时它们本来就是空的，走到这里多是为了兼容数据被清理。
                syncIndex(env)
                _state.value = DataPackState.Missing
                initialized = true
                return@withContext
            }
            syncIndex(env)
            // 道具表与合集条目都来自 config.data：先把磁盘上的包装进内存，
            // 后台准备才能用包时间；这里不联网，没缓存就留到进页面时再拉。
            ConfigPackageRepository.peek(env)
            _state.value = DataPackState.Ready
            initialized = true
            // 首帧已让过去：道具索引晚 2 秒再读盘，合集与内容直达的配置也跟着在后台补。
            prepareInBackground(env, deferItemIndex = true)
        }
    }

    /** 准备全部合集的条目与预览图；单张图片失败不挡就绪，进合集页时按缺补图。 */
    private suspend fun prepare(env: AppEnv) {
        CatalogRepository.ensureAll(env)
    }

    /** 合集条目都已备好时连读缓存都省掉：数据包换新不影响来自 config.data 的条目。 */
    private suspend fun prepareIfNeeded(env: AppEnv) {
        if (CatalogKind.entries.all { CatalogRepository.isPrepared(env, it) }) return
        prepare(env)
    }

    /**
     * 数据包就绪后的后台准备：道具索引、合集条目与内容直达的几份配置。
     *
     * 三者互不依赖，一起跑，共用同一份配置包：首次使用还没下过 `config.data` 时，
     * 内容直达这一路也等同一个 [ConfigPackageRepository.load] 把包下完，包一到就和
     * 道具表、合集在同一次构建里一起登记、一起解析，仪表盘顶部的进度卡只弹一次。
     * 失败静默：合集与各配置都有自己的错误 / 重试入口，这里只是提前量。
     *
     * [deferItemIndex] 用于启动：道具索引晚 2 秒再读盘，不和首帧抢时间；
     * 数据包刚装好时则立即预建，新包第一次检索直接读盘。
     */
    private fun prepareInBackground(env: AppEnv, deferItemIndex: Boolean) {
        if (prepareJob?.isActive == true) return
        prepareJob = prepareScope.launch {
            // OOBE / 数据包引导页还停在「一切就绪」或正在向主界面转场时先挂起：等转场完全结束、
            // 闸门打开后再开始解析，避免和转场抢主线程，也避免仪表盘的进度卡在转场途中弹出来。
            MainEntryGate.awaitOpened()
            try {
                coroutineScope {
                    launch {
                        if (deferItemIndex) {
                            ItemQueryRepository.warmUp(env)
                        } else {
                            ItemQueryRepository.prebuild(env)
                        }
                    }
                    launch { prepareIfNeeded(env) }
                    launch {
                        // 内存 / 磁盘已有包就直接用，不碰网络；首次使用跟着道具表 / 合集
                        // 共用同一次下载，包一到立刻把内容直达的解析并进同一轮构建。
                        val packageState = ConfigPackageRepository.peek(env)
                            ?: when (val loaded = ConfigPackageRepository.load(env)) {
                                is ConfigPackageState.Ready -> loaded
                                else -> null
                            } ?: return@launch
                        warmUpContentDirect(env, packageState)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // 合集与各配置都有自己的错误态与重试入口；这里只是提前量。
            }
        }
    }

    /**
     * 内容直达各功能的内存预热：拿 [packageState] 这份已就绪的配置包，把还没解析过的
     * 几份先解析好。
     *
     * 数据包就绪后由 [prepareInBackground] 调一次，进内容直达、美食大赛与三级页直接
     * 读内存，不再等「正在获取配置」。它跟道具索引、合集素材一起在后台跑，包由调用方
     * 与道具表 / 合集共用同一次加载（首次使用共用同一次下载），所有任务都落在同一轮
     * 构建里，仪表盘顶部的进度卡只弹一次；主界面刷新确认换包后由各仓库的
     * syncPackage / warmUp 跟进。
     *
     * 各仓库都会先比对来源标记：包没换就走磁盘上的解析缓存，不重解析、不登记台账；
     * 真需要解析时才出现在仪表盘顶部的「正在构建数据索引」卡上。
     */
    private suspend fun warmUpContentDirect(env: AppEnv, packageState: ConfigPackageState.Ready) {
        coroutineScope {
            launch { RechargeActivityRepository.warmUp(env, packageState) }
            launch { TotalPayRepository.warmUp(env, packageState) }
            launch { NewYearRepository.warmUp(env, packageState) }
            launch { ExchangeShopRepository.warmUp(env, packageState) }
            // 扭蛋 / 婚礼 / 商城抢购 / 积分商城 / VIP 都是单份 XML，但解析结果同样按包时间落盘，
            // 避免进页面再转圈。
            launch { LuckyEggRepository.warmUp(env, packageState) }
            launch { WeddingRepository.warmUp(env, packageState) }
            launch { LimitShopRepository.warmUp(env, packageState) }
            launch { ScoreShopRepository.warmUp(env, packageState) }
            launch { VipRepository.warmUp(env, packageState) }
            // 美食大赛读同一份包的两份配置：预解析同样登记到重建台账，
            // 仪表盘顶部的进度卡会把这一步算进去；读盘命中时不弹卡。
            launch { FoodContestRepository.warmUp(env, packageState) }
            // 试衣间读同一份包的 card_desc.xml：预解析同样登记到重建台账，
            // 仪表盘顶部的进度卡会把这一步算进去；读盘命中时不弹卡。
            launch { AvatarRepository.warmUp(env, packageState) }
        }
    }

    /**
     * 建立「图片 id → 文件」索引并清空内存缓存；顺带重新解析数据包内的概率公示表。
     *
     * 道具表与合集条目不从数据包读取（来源是 config.data 配置包），
     * 换数据包不影响它们的缓存，这里只处理随包分发的图片与 JSON。
     * 磁盘上的道具索引不动：它由文件头的包时间校验自动失效。
     */
    private fun installIndex(env: AppEnv) {
        installImageIndex(env)
        OddsDataRepository.load(env)
    }

    /** 启动检查用：图片索引已在 [prime] 建过就不再重复列目录，只补概率公示解析。 */
    private fun syncIndex(env: AppEnv) {
        if (!imageIndexBuilt) installImageIndex(env)
        OddsDataRepository.load(env)
    }

    /** 只重建图片索引：列一遍 images 目录的文件名，不解析概率表。 */
    private fun installImageIndex(env: AppEnv) {
        val index = imageDir(env).listFiles()
            ?.filter { it.isFile }
            ?.associateBy { it.name.substringBeforeLast('.') }
            ?: emptyMap()
        PackImages.install(index)
        imageIndexBuilt = true
    }

    /**
     * 下载并安装数据包：下载、校验、解压后立即就绪。
     *
     * 道具索引、合集素材与内容直达的配置不挡就绪，交给 [prepareInBackground]
     * 在后台补（进度见仪表盘顶部的重建卡）；更新页停在「数据准备中」的只剩
     * 解压替换本地文件这一小段。
     *
     * 任何网络 / 校验 / 解压失败都收敛成 [DataPackState.Error]，不向界面抛异常；
     * 后台准备失败不回滚数据包状态——合集页与各配置页有自己的错误与重试。
     */
    suspend fun download(env: AppEnv) {
        mutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    _state.value = DataPackState.Downloading(0, 0)
                    foregroundRunner.start(env)
                    val meta = retryOnNetworkError { fetchVersion() }
                    val total = meta.optLong("size")
                    val urls = buildList {
                        meta.optString("url").takeIf { it.isNotBlank() }?.let(::add)
                        meta.optJSONArray("mirrors")?.let { mirrors ->
                            for (index in 0 until mirrors.length()) {
                                mirrors.optString(index).takeIf { it.isNotBlank() }?.let(::add)
                            }
                        }
                    }
                    if (urls.isEmpty()) error("版本文件里没有下载地址")

                    val zip = File(env.cacheDir, "hyperfvm_data.zip")
                    // 每轮把所有镜像地址各试一次；整轮都是网络中断才退避后重来，
                    // 半成品留在 .part 里，重试直接续传。
                    retryOnNetworkError {
                        var lastError: Exception? = null
                        for (url in urls) {
                            try {
                                downloadZip(withCacheBuster(url), zip, total) { received, length ->
                                    _state.value = DataPackState.Downloading(received, length)
                                }
                                lastError = null
                                break
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                lastError = e
                            }
                        }
                        lastError?.let { throw it }
                    }

                    val expected = meta.optString("sha256")
                    if (expected.isNotBlank() && !expected.equals(sha256Of(zip), ignoreCase = true)) {
                        zip.delete()
                        error("数据包校验失败，请重新下载")
                    }

                    // 解压替换是必须等完的一小段：状态从 100% 的下载切到安装。
                    _state.value = DataPackState.Preparing
                    installZip(env, zip)
                    zip.delete()

                    // 数据包换了只重建随包分发的东西：道具表 / 合集条目来自 config.data，不受影响。
                    installIndex(env)
                    _state.value = DataPackState.Ready
                    initialized = true
                    // 索引、合集与内容直达的配置放后台补：这里一就绪，更新页马上就能回主界面。
                    prepareInBackground(env, deferItemIndex = false)
                } catch (e: CancellationException) {
                    // Activity 重建 / 退出页面：不是错误，但状态不能停在 Downloading / Preparing——
                    // 旧协程已死，没人会把进度推下去，界面会卡死且锁住返回。
                    // 按本地是否存在数据包退回可重试的状态：首次安装回到 Missing，
                    // 已装包的更新回到 Ready（下次进更新页重新开始）。
                    _state.value = if (isInstalled(env)) DataPackState.Ready else DataPackState.Missing
                    throw e
                } catch (e: Exception) {
                    _state.value = DataPackState.Error(friendlyMessage(e))
                }
            }
        }
    }

    /**
     * 用本机上的 zip 直接安装数据包（开发测试用）。
     *
     * 唯一入口是 [check] 里的 `files/incoming.zip`：把包拷到那里重启进程就装好，
     * 不用为每次改数据重发一遍网络包。
     *
     * 解压与建索引复用网络下载那套流程，只少了下载与 sha256 校验：
     * 文件就在本机，内容不对会在解压末尾的 manifest 检查里暴露。
     * 索引、合集与内容直达的配置同样在就绪后放后台，不挡引导页进入主界面。
     *
     * 索引与内存缓存会被整体替换，之后新进入的界面直接读新包；已经画在屏幕上的图片
     * 仍然持着旧位图，要重新进一次那个界面才会变。
     */
    suspend fun installLocal(env: AppEnv, zip: File) {
        mutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    _state.value = DataPackState.Preparing
                    foregroundRunner.start(env)
                    installZip(env, zip)
                    // 数据包换了只重建随包分发的东西：道具表 / 合集条目来自 config.data，不受影响。
                    installIndex(env)
                    _state.value = DataPackState.Ready
                    initialized = true
                    // 与网络安装一致：索引、合集与内容直达的配置放后台补，不挡就绪。
                    prepareInBackground(env, deferItemIndex = false)
                } catch (e: CancellationException) {
                    _state.value = if (isInstalled(env)) DataPackState.Ready else DataPackState.Missing
                    throw e
                } catch (e: Exception) {
                    _state.value = DataPackState.Error(friendlyMessage(e))
                }
            }
        }
    }

    // ==================== 版本文件与下载 ====================

    /**
     * 云端是否发布了比本地更新的数据包，供仪表盘的更新提示卡使用。
     *
     * 只比版本号、不看文件：版本文件里的 `version` 比本地 manifest 大就提示更新。
     * 网络或解析失败原样抛出，由调用方决定要不要保留上一次的结果。
     */
    suspend fun hasNewVersion(env: AppEnv): Boolean = withContext(Dispatchers.IO) {
        fetchVersion().optInt("version") > installedVersion(env)
    }

    private fun fetchVersion(): JSONObject {
        var lastError: Exception? = null
        for (url in listOf(VersionUrl, VersionUrlFallback)) {
            try {
                return JSONObject(downloadText(withCacheBuster(url)))
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("版本文件获取失败")
    }

    /** raw.giteeusercontent 与 gitee.com/raw 都有 CDN 缓存，版本号 / 包都带时间戳拿最新。 */
    private fun withCacheBuster(url: String): String {
        val separator = if (url.contains('?')) '&' else '?'
        return "$url${separator}t=${System.currentTimeMillis()}"
    }

    private fun downloadText(url: String): String {
        val connection = open(url)
        try {
            if (connection.responseCode !in 200..299) {
                error("内容获取失败，请检查网络后重试（HTTP ${connection.responseCode}）")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    /**
     * 网络 I/O 中断（退后台被系统掐断连接、切网）与临时性 HTTP 错误（5xx / 408 / 429，
     * 下载处会转成 [IOException]）自动重试：最多 [DownloadMaxRetries] 轮，每次重试前等
     * 一小段退避、上限 [DownloadRetryMaxDelayMs]；其余 HTTP 4xx、版本内容不对等非网络错误立即抛出。
     */
    private suspend fun <T> retryOnNetworkError(block: suspend () -> T): T {
        var attempt = 0
        while (true) {
            try {
                return block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e !is IOException || attempt >= DownloadMaxRetries) throw e
                attempt++
                delay((attempt * 1_000L).coerceAtMost(DownloadRetryMaxDelayMs))
            }
        }
    }

    /**
     * 下载到 `.part` 再改名：中途失败保留半成品，下一次重试按它的大小发 Range 接着下；
     * 服务端不支持断点续传（回 200）时自动清掉从头覆盖重下。
     */
    private fun downloadZip(
        url: String,
        target: File,
        expectedSize: Long,
        onProgress: (received: Long, total: Long) -> Unit,
    ) {
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, "${target.name}.part")
        var resumeFrom = if (temp.isFile) temp.length() else 0L
        if (expectedSize > 0L && resumeFrom > expectedSize) {
            // 残留的半成品比目标还大，不可能是这一份包：从头下。
            temp.delete()
            resumeFrom = 0L
        }
        val connection = open(url)
        if (resumeFrom > 0L) {
            connection.setRequestProperty("Range", "bytes=$resumeFrom-")
        }
        try {
            val code = connection.responseCode
            val contentRange = if (code == HttpURLConnection.HTTP_PARTIAL) {
                parseContentRange(connection.getHeaderField("Content-Range"))
            } else {
                null
            }
            val append = when {
                code == HttpURLConnection.HTTP_PARTIAL -> {
                    // 只有服务端下发的起点和本地半成品对得上才接着写，否则从头来。
                    if (contentRange?.first != resumeFrom) {
                        temp.delete()
                        throw IOException("断点续传位置不一致")
                    }
                    true
                }
                code == HttpURLConnection.HTTP_OK -> {
                    // 服务端不认 Range：整份重下，覆盖写。
                    if (resumeFrom > 0L) temp.delete()
                    false
                }
                code == 416 -> {
                    // 本地偏移超出服务端文件长度（包已换新 / 残留损坏）：清掉从头来。
                    temp.delete()
                    throw IOException("断点续传偏移无效")
                }
                code >= 500 || code == 408 || code == 429 -> throw IOException("数据包下载失败（HTTP $code）")
                code !in 200..299 -> error("数据包下载失败（HTTP $code）")
                else -> {
                    if (resumeFrom > 0L) temp.delete()
                    false
                }
            }
            val total = if (append) {
                contentRange?.second?.takeIf { it > 0L } ?: expectedSize
            } else {
                connection.contentLengthLong.takeIf { it > 0L } ?: expectedSize
            }
            val startOffset = if (append) resumeFrom else 0L
            onProgress(startOffset, total)
            var received = startOffset
            connection.inputStream.use { input ->
                FileOutputStream(temp, append).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        received += read
                        onProgress(received, total)
                    }
                }
            }
            // 服务端提前断开时 read 有时会干净地返回 -1：按总大小校验收尾，
            // 不完整就当网络中断抛 IOException，让重试接着从当前位置续传。
            if (total > 0L && temp.length() < total) throw IOException("数据包下载中断")
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
        } finally {
            connection.disconnect()
        }
    }

    /** 解析 `Content-Range: bytes 起点-终点/总长`：返回起点与总长，总长未知记 -1。 */
    private fun parseContentRange(header: String?): Pair<Long, Long>? {
        val raw = header?.trim().orEmpty()
        if (!raw.startsWith("bytes ", ignoreCase = true)) return null
        val spec = raw.substring("bytes ".length).trim()
        val start = spec.substringBefore('-').trim().toLongOrNull() ?: return null
        val total = spec.substringAfter('/', "").trim().toLongOrNull() ?: -1L
        return start to total
    }

    private fun open(url: String): HttpURLConnection =
        (URI.create(url).toURL().openConnection() as HttpURLConnection).apply {
            connectTimeout = ConnectTimeoutMs
            readTimeout = ReadTimeoutMs
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Mozilla/5.0")
        }

    // ==================== 校验与解压 ====================

    private fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * 解压到 staging 目录，校验 manifest.json 存在后整体替换旧数据包。
     *
     * 压缩包来自自己维护的仓库，仍做一次路径校验：条目路径跑出目标目录的一律跳过。
     */
    private fun installZip(env: AppEnv, zip: File) {
        val staging = File(env.cacheDir, "datapack_staging")
        staging.deleteRecursively()
        staging.mkdirs()
        val root = staging.canonicalFile
        ZipInputStream(zip.inputStream().buffered()).use { stream ->
            while (true) {
                val entry = stream.nextEntry ?: break
                val out = File(staging, entry.name)
                if (!out.canonicalFile.path.startsWith(root.path + File.separator)) {
                    stream.closeEntry()
                    continue
                }
                if (entry.isDirectory) {
                    out.mkdirs()
                } else {
                    out.parentFile?.mkdirs()
                    out.outputStream().use { output -> stream.copyTo(output) }
                }
                stream.closeEntry()
            }
        }
        require(File(staging, "manifest.json").isFile) { "数据包内容不完整，请重新下载" }

        val target = packDir(env)
        if (target.exists() && !target.deleteRecursively()) {
            error("旧数据文件被占用，删除失败，请重启 App 后重试")
        }
        target.parentFile?.mkdirs()
        if (!staging.renameTo(target)) {
            staging.copyRecursively(target, overwrite = true)
            staging.deleteRecursively()
        }
    }

    // ==================== 错误文案 ====================

    private fun friendlyMessage(e: Exception): String = when (e) {
        is UnknownHostException, is ConnectException -> "网络连接失败，请检查网络后重试"
        is SocketTimeoutException -> "网络请求超时，请检查网络后重试"
        is SocketException -> "网络连接中断，请检查网络后重试"
        else -> e.message?.takeIf { it.isNotBlank() } ?: "数据包下载失败，请重试"
    }
}
