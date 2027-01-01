package app.qingjian.inputmethod.settings

import app.qingjian.inputmethod.R
import app.qingjian.inputmethod.panel.base.PanelIcons.Icon
import app.qingjian.inputmethod.settings.page.KeyboardSettingsActivity

/**
 * 全面屏底栏左右两个角各放什么（键盘设置里选，两边不能一样，见 [KeyboardSettingsActivity]）。
 * [NONE] 那一角空着；输入法切换与语音输入不再放底栏（语音仍可长按空格或点工具栏话筒）。
 */
enum class BottomAction(val label: Int, val icon: Icon?) {
    CLIPBOARD(R.string.bottom_clipboard, Icon.CLIPBOARD),
    HIDE_KEYBOARD(R.string.bottom_hide, Icon.HIDE),
    NONE(R.string.bottom_none, null),
    ;

    companion object {
        fun of(name: String?, fallback: BottomAction): BottomAction = entries.firstOrNull { it.name == name } ?: fallback
    }
}
