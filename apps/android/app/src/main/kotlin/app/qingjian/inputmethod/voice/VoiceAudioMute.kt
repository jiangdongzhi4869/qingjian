//! 语音输入期间临时静音媒体音量：只调 STREAM_MUSIC，不请求音频焦点（焦点会让不少播放器暂停、说完要手动点播放）。
//! 说话继续播放只是没声，结束后恢复原来的媒体音量；铃声、闹钟、通知音不动。

package app.qingjian.inputmethod.voice

import android.content.Context
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import app.qingjian.inputmethod.core.AppLog

internal class VoiceAudioMute(context: Context) {
    private val audio = context.applicationContext.getSystemService(AudioManager::class.java)
    private val main = Handler(Looper.getMainLooper())
    private var savedVolume: Int? = null
    private val restoreOnTimeout = Runnable { restore() }

    /** 开始说话前调用；用户本来就把媒体音量调成 0 时不动它，也就不会在结束时误开声音。 */
    fun mute() {
        if (savedVolume != null) return
        if (runCatching { audio.isVolumeFixed }.getOrDefault(false)) {
            AppLog.info("voice mute: media volume is fixed, continuing")
            return
        }
        val before = runCatching { audio.getStreamVolume(AudioManager.STREAM_MUSIC) }.getOrNull() ?: return
        if (before <= 0) return
        val set = runCatching { audio.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0) }
        if (set.isFailure) {
            AppLog.warn("voice mute: set media volume failed: ${set.exceptionOrNull()}")
            return
        }
        val after = runCatching { audio.getStreamVolume(AudioManager.STREAM_MUSIC) }.getOrNull()
        if (after != 0) {
            AppLog.warn("voice mute: media stream not muted, current=$after, continuing")
            return
        }
        savedVolume = before
        main.removeCallbacks(restoreOnTimeout)
        main.postDelayed(restoreOnTimeout, SAFETY_TIMEOUT_MS)
        AppLog.info("voice mute: media stream muted, restoreVolume=$before")
    }

    /** 说完、撤回、出错、服务销毁时恢复；静音期间若音量已被别人改过（不再为 0），不覆盖。 */
    fun restore() {
        val before = savedVolume ?: return
        main.removeCallbacks(restoreOnTimeout)
        val now = runCatching { audio.getStreamVolume(AudioManager.STREAM_MUSIC) }.getOrNull()
        if (now == null) {
            AppLog.warn("voice mute: read media volume failed, saved=$before; will retry on next session end")
            return
        }
        if (now != 0) {
            savedVolume = null
            AppLog.info("voice mute: skip restore, volume changed to $now")
            return
        }
        val set = runCatching { audio.setStreamVolume(AudioManager.STREAM_MUSIC, before, 0) }
        if (set.isFailure) {
            AppLog.warn("voice mute: restore failed, saved=$before: ${set.exceptionOrNull()}; will retry on next session end")
            return
        }
        val after = runCatching { audio.getStreamVolume(AudioManager.STREAM_MUSIC) }.getOrNull()
        if (after == null || after == 0) {
            AppLog.warn("voice mute: restore not confirmed, current=$after, saved=$before; will retry on next session end")
            return
        }
        savedVolume = null
        if (after == before) {
            AppLog.info("voice mute: media stream restored, volume=$before")
        } else {
            AppLog.info("voice mute: skip restore, volume changed to $after during mute")
        }
    }

    private companion object {
        /** 进程被杀等异常情况下最多静音这么久，避免音量一直留在 0。 */
        const val SAFETY_TIMEOUT_MS = 2 * 60 * 1000L
    }
}
