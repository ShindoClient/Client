package com.shindoclient.injection.mixin.mixins.gui;

import com.shindoclient.injection.interfaces.gui.IMixinGuiYesNo;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiYesNo.class)
public abstract class MixinGuiYesNo implements IMixinGuiYesNo {

    @Shadow protected GuiYesNoCallback parentScreen;

    @Shadow protected String messageLine1;

    @Shadow private String messageLine2;

    @Shadow protected String confirmButtonText;

    @Shadow protected String cancelButtonText;

    @Shadow protected int parentButtonClickedId;

    @Override
    public GuiYesNoCallback client$getCallback() {
        return parentScreen;
    }

    @Override
    public String client$getLine1() {
        return messageLine1;
    }

    @Override
    public String client$getLine2() {
        return messageLine2;
    }

    @Override
    public String client$getConfirmText() {
        return confirmButtonText;
    }

    @Override
    public String client$getCancelText() {
        return cancelButtonText;
    }

    @Override
    public int client$getButtonId() {
        return parentButtonClickedId;
    }
}
