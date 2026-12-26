package com.shindoclient.injection.mixin.mixins.gui;

import com.shindoclient.injection.interfaces.gui.IMixinGuiSelectWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiSelectWorld.class)
public abstract class MixinGuiSelectWorld implements IMixinGuiSelectWorld {

    @Shadow protected GuiScreen parentScreen;

    @Override
    public GuiScreen client$getParentScreen() {
        return parentScreen;
    }
}
