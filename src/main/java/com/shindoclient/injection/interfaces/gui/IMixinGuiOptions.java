package com.shindoclient.injection.interfaces.gui;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;

public interface IMixinGuiOptions {
    GuiScreen client$getParentScreen();
    GameSettings client$getGameSettingsObject();
}
