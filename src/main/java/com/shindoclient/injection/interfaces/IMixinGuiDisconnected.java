package com.shindoclient.injection.interfaces;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;

public interface IMixinGuiDisconnected {
	GuiScreen client$getParentScreen();
	String client$getReason();
	IChatComponent client$getMessage();
}
