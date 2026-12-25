package com.shindoclient.injection.interfaces;

import net.minecraft.client.gui.GuiScreen;

public interface IMixinGuiSelectWorld {
	GuiScreen client$getParentScreen();
}
