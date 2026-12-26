package com.shindoclient.injection.interfaces.gui;

import net.minecraft.client.gui.GuiScreen;

public interface IMixinGuiMultiplayer {
	GuiScreen client$getParentScreen();
}
