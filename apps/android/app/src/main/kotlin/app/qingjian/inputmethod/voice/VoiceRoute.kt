//! 麦克风入口和设置页共用的选择规则。未知配置按关闭处理。

package app.qingjian.inputmethod.voice

internal enum class VoiceRoute {
    OFF, LOCAL, CLOUD;

    companion object {
        fun select(provider: String): VoiceRoute = when (provider) {
            VoiceConfig.PROVIDER_LOCAL -> LOCAL
            VoiceConfig.PROVIDER_VOLCENGINE -> CLOUD
            else -> OFF
        }
    }
}
