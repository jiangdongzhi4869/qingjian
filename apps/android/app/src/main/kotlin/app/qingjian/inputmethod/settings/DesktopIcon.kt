//! 桌面图标的开关：桌面与应用列表的启动入口由 LauncherAlias 承载，隐藏时只禁用这个 alias，应用本体与输入法服务照常运行。

package app.qingjian.inputmethod.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

internal object DesktopIcon {
    private const val ALIAS = "app.qingjian.inputmethod.LauncherAlias"
    private const val ALIAS_SUFFIX = "LauncherAlias"

    private fun component(context: Context): ComponentName {
        val pm = context.packageManager
        val fixed = ComponentName(context, ALIAS)
        if (runCatching { pm.getActivityInfo(fixed, PackageManager.MATCH_DISABLED_COMPONENTS) }.isSuccess) return fixed
        return ComponentName(context, "${context.packageName}.$ALIAS_SUFFIX")
    }

    fun hidden(context: Context): Boolean =
        context.packageManager.getComponentEnabledSetting(component(context)) == PackageManager.COMPONENT_ENABLED_STATE_DISABLED

    fun setHidden(context: Context, hidden: Boolean) {
        val state = if (hidden) PackageManager.COMPONENT_ENABLED_STATE_DISABLED else PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        context.packageManager.setComponentEnabledSetting(component(context), state, PackageManager.DONT_KILL_APP)
    }
}
