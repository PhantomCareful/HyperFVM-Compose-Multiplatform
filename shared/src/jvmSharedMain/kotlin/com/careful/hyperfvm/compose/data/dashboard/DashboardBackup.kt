package com.careful.hyperfvm.compose.data.dashboard

import com.careful.hyperfvm.compose.platform.AppEnv
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Git 配置源原始报文的本地备份。
 *
 * 每次成功拿到的 Git 报文都会留一份到 `filesDir/dashboard_backup.json`；某次刷新
 * 连不上时，[fetch] 把上一次的报文交还给它原来的解析器重新解析一遍，卡片状态因此
 * 是按当天重新推算的（进度会继续往前走），而不是把上一轮的状态原样冻住。
 * 游戏配置（双爆 / 施肥 / 年活动 / 甜蜜岛）已改读官方配置包，不再经过这里。
 *
 * 只有「报文没拿到」才回退；报文拿到了但解析失败属于数据源自己的问题，
 * 拿旧报文重解也救不回来，那种情况仍按「获取失败」显示。
 */
internal class DashboardBackup(env: AppEnv) {

    private val file = File(env.filesDir, FileName)

    /**
     * URL → 报文。初始是盘上的旧备份，本轮成功的请求就地覆盖。
     * 几个数据源并行拉取，所以必须是线程安全的 Map。
     */
    private val bodies: MutableMap<String, String> = ConcurrentHashMap(readBodies())

    /** 本轮是否有数据源回退到了本地备份。 */
    @Volatile
    var simulated: Boolean = false
        private set

    /** 取一份报文：网络优先；失败时回退到本地备份，并记下本轮属于「本地模拟」。 */
    fun fetch(url: String): String? {
        val fresh = DashboardNetwork.fetch(url)
        if (fresh != null) {
            bodies[url] = fresh
            return fresh
        }
        val cached = bodies[url] ?: return null
        simulated = true
        return cached
    }

    /** 本轮结束落盘：成功的报文替换旧备份，失败的沿用旧值；一份都没有时什么也不写。 */
    fun save() {
        if (bodies.isEmpty()) return
        val json = JSONObject()
        bodies.forEach { (url, body) -> json.put(url, body) }
        val temp = File(file.parentFile, "${file.name}.part")
        try {
            file.parentFile?.mkdirs()
            temp.writeText(json.toString())
            if (!temp.renameTo(file)) {
                temp.copyTo(file, overwrite = true)
                temp.delete()
            }
        } catch (_: Exception) {
            temp.delete()
        }
    }

    private fun readBodies(): Map<String, String> {
        if (!file.isFile) return emptyMap()
        return try {
            val json = JSONObject(file.readText())
            json.keys().asSequence()
                .associateWith { key -> json.optString(key) }
                .filterValues { it.isNotBlank() }
        } catch (_: Exception) {
            // 备份坏了（写一半、格式变了）就删掉，下一轮刷新重建。
            file.delete()
            emptyMap()
        }
    }

    private companion object {
        const val FileName = "dashboard_backup.json"
    }
}
