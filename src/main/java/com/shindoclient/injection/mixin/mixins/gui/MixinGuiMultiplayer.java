package com.shindoclient.injection.mixin.mixins.gui;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import com.shindoclient.gui.minecraft.views.ConnectingScreen;
import com.shindoclient.injection.interfaces.IMixinGuiMultiplayer;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.ServerData;

@Mixin(GuiMultiplayer.class)
public class MixinGuiMultiplayer extends GuiScreen implements IMixinGuiMultiplayer {

	@Shadow
	private GuiScreen parentScreen;

	@Override
	public GuiScreen client$getParentScreen() {
		return parentScreen;
	}
	
	@Overwrite
    private void connectToServer(ServerData server){
        mc.displayGuiScreen(new ConnectingScreen(this, server));
    }
}
