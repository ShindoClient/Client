package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.nanovg.font.Icons

class MenuDesignScene(
    parent: SettingCategory?,
    nameTranslate: TranslateText?,
    descriptionTranslate: TranslateText?,
    icon: String?,
    show: Boolean
) //todo: add main menu and hud customisation
    : SettingScene(parent, TranslateText.NONE, TranslateText.NONE, Icons.GLIDE, false)
