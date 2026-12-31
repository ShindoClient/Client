package com.shindoclient.injection.interfaces.gui;

import net.minecraft.client.gui.GuiYesNoCallback;

public interface IMixinGuiYesNo {
	GuiYesNoCallback client$getCallback();
	String client$getLine1();
	String client$getLine2();
	String client$getConfirmText();
	String client$getCancelText();
	int client$getButtonId();
}
