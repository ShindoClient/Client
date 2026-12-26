package com.shindoclient.injection.mixin.mixins.render;

import com.shindoclient.management.mods.impl.InventoryMod;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.inventory.Container;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(InventoryEffectRenderer.class)
public abstract class MixinInventoryEffectRenderer extends GuiContainer {

    public MixinInventoryEffectRenderer(Container inventorySlotsIn) {
        super(inventorySlotsIn);
    }

    @Redirect(method = "updateActivePotionEffects", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/InventoryEffectRenderer;guiLeft:I", ordinal = 0, opcode = Opcodes.PUTFIELD))
    public void preventPotionShift(InventoryEffectRenderer instance, int value) {

        if (InventoryMod.getInstance().isToggled() && InventoryMod.getInstance().getPreventPotionShiftSetting().isToggled()) {
            guiLeft = (width - xSize) / 2;
            return;
        }

        guiLeft = value;
    }
}
