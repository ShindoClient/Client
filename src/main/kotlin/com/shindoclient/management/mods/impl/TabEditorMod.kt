package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class TabEditorMod : Mod(Icons.TEXT_BULLET_LIST_SQUARE_EDIT_24, TranslateText.TAB_EDITOR, TranslateText.TAB_EDITOR_DESCRIPTION, ModCategory.RENDER, "", false) {
    @JvmField val backgroundSetting: BooleanSetting = BooleanSetting(TranslateText.BACKGROUND, this, true)
    @JvmField val headSetting: BooleanSetting = BooleanSetting(TranslateText.HEAD, this, true)

    init {
        instance = this
    }

    companion object {
        @JvmField val instance: TabEditorMod?
    }
}
