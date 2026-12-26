package com.shindoclient.injection.mixin.mixins.gui;

import com.shindoclient.injection.interfaces.gui.IMixinGuiDisconnected;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiDisconnected.class)
public abstract class MixinGuiDisconnected implements IMixinGuiDisconnected {

    @Shadow private String reason;

    @Shadow private IChatComponent message;

    @Final @Shadow private GuiScreen parentScreen;

    @Override
    public GuiScreen client$getParentScreen() {
        return parentScreen;
    }

    @Override
    public String client$getReason() {
        return reason;
    }

    @Override
    public IChatComponent client$getMessage() {
        return message;
    }
}
