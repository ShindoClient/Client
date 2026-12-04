package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.lucide.Lucide

//todo: add main menu and hud customisation
class MenuDesignScene(parent: SettingCategory): SettingScene(parent, TranslateText.NONE, TranslateText.NONE, Lucide.Paintbrush, false)
