package com.shindoclient.injection.interfaces;

import net.minecraft.client.gui.GuiScreen;

public interface IMixinGuiMultiplayer {
	GuiScreen client$getParentScreen();
}
