package com.shindoclient.injection.mixin.mixins.gui;

import com.shindoclient.gui.minecraft.views.McConnectingScreen;
import com.shindoclient.injection.interfaces.gui.IMixinGuiMultiplayer;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.ServerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiMultiplayer.class)
public class MixinGuiMultiplayer extends GuiScreen implements IMixinGuiMultiplayer {

    @Shadow private GuiScreen parentScreen;

    @Override
    public GuiScreen client$getParentScreen() {
        return parentScreen;
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    private void connectToServer(ServerData server) {
        mc.displayGuiScreen(new McConnectingScreen(this, server));
    }
}
