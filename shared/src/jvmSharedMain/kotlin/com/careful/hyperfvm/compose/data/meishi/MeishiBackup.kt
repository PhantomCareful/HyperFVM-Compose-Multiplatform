package com.careful.hyperfvm.compose.data.meishi

import org.json.JSONArray
import org.json.JSONObject

/**
 * 温馨礼包的备份与还原：JSON 编解码与格式校验。
 *
 * 备份格式与旧版保持一致：顶层是一个非空 JSON 数组，每项含 openid / serverName / playerName
 * 三个字符串，两边的备份数据可以互相还原。
 */
object MeishiBackup {

    /** 导出到下载目录的备份文件名。 */
    const val ExportFileName = "温馨礼包数据备份.json"

    /** 把账号表编成带缩进的 JSON 文本，便于用户直接阅读与手动搬运。 */
    fun encode(accounts: List<MeishiAccount>): String {
        val array = JSONArray()
        accounts.forEach { account ->
            array.put(
                JSONObject()
                    .put("openid", account.openId)
                    .put("serverName", account.serverName)
                    .put("playerName", account.playerName),
            )
        }
        return array.toString(4)
    }

    /**
     * 解析备份文本。
     *
     * 顶层必须是非空数组，每一项都必须是对象且三项字段均为字符串、openid 非空；
     * 任何一处不符都返回 null，界面据此提示「备份数据格式不正确」。
     */
    fun parse(json: String): List<MeishiAccount>? {
        val text = json.trim()
        if (text.isEmpty()) return null
        return runCatching {
            val array = JSONArray(text)
            if (array.length() == 0) return null
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.opt(index) as? JSONObject ?: return null
                    val openId = item.opt("openid") as? String ?: return null
                    val serverName = item.opt("serverName") as? String ?: return null
                    val playerName = item.opt("playerName") as? String ?: return null
                    if (openId.isEmpty()) return null
                    add(
                        MeishiAccount(
                            openId = openId,
                            serverName = serverName,
                            playerName = playerName,
                        ),
                    )
                }
            }
        }.getOrNull()
    }
}
