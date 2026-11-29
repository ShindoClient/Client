package com.shindoclient.gui.modmenu.category.impl.setting.impl;

import com.shindoclient.gui.modmenu.category.impl.SettingCategory;
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.nanovg.font.Icons;

public class MenuDesignScene extends SettingScene {

    public MenuDesignScene(SettingCategory parent, TranslateText nameTranslate, TranslateText descriptionTranslate, String icon, boolean show) {
        super(parent, TranslateText.NONE, TranslateText.NONE, Icons.GLIDE, false);
    }


    //todo: add main menu and hud customisation

}
