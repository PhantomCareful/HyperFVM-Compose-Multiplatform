package com.careful.hyperfvm.compose.data.oobe

import com.careful.hyperfvm.compose.platform.AppEnv

/**
 * OOBE（首次启动引导）的完成标记。
 *
 * 存在独立的 `hyperfvm_oobe` 偏好里，与主题等设置分开：
 * - `first_run`：默认 true，流程走到最后一页点「开启新世界」时才置 false；
 * - `oobe_version`：引导内容版本号，每次改版 +1，启动时比对不到当前版本即重走引导
 *   （老用户没有此记录默认 0，天然落后）。
 *
 * 中途杀进程或退出重进不会写标记，因此仍从欢迎页开始；只有完整走完整个流程才落盘，
 * 与 Java 版完毕页点「开始」才写库的语义一致。
 */
object OobeStore {

    /** 当前引导内容版本。 */
    const val CurrentVersion = 2

    private const val PrefsName = "hyperfvm_oobe"
    private const val KeyFirstRun = "first_run"
    private const val KeyOobeVersion = "oobe_version"

    /** 是否还需要走首次启动引导。 */
    fun isPending(env: AppEnv): Boolean {
        val prefs = env.prefs(PrefsName)
        return prefs.getBoolean(KeyFirstRun, true) ||
            prefs.getInt(KeyOobeVersion, 0) < CurrentVersion
    }

    /** 引导完整走完（在「一切就绪」页点「开启新世界」时）写入完成标记并落盘。 */
    fun markCompleted(env: AppEnv) {
        val prefs = env.prefs(PrefsName)
        prefs.putBoolean(KeyFirstRun, false)
        prefs.putInt(KeyOobeVersion, CurrentVersion)
        prefs.commit()
    }
}
