package com.shindoclient.injection.mixin.mixins.gui;

import com.shindoclient.animation.normal.Animation;
import com.shindoclient.animation.normal.easing.EaseBackIn;
import com.shindoclient.animation.simple.SimpleAnimation;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.impl.InventoryMod;
import com.shindoclient.management.mods.settings.impl.combo.Option;
import com.shindoclient.ui.particle.ParticleEngine;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("AddedMixinMembersNamePattern")
@Mixin(GuiContainer.class)
public abstract class MixinGuiContainer extends GuiScreen {

    @Unique private final ParticleEngine particle = new ParticleEngine();
    @Shadow private int dragSplittingButton;
    @Shadow private int dragSplittingRemnant;
    @Unique private SimpleAnimation xAnimation;
    @Unique private SimpleAnimation yAnimation;
    @Unique private Animation xAnimationBackIn;
    @Unique private Animation yAnimationBackIn;
    @Unique private boolean pushedAnimMatrix;

    @Shadow
    protected abstract boolean checkHotbarKeys(int keyCode);

    @Inject(method = "initGui", at = @At("RETURN"))
    public void initGui(CallbackInfo ci) {

        InventoryMod mod = InventoryMod.getInstance();

        if (mod.isToggled() && mod.getAnimationSetting().isToggled()) {

            Option option = mod.getAnimationTypeSetting().getOption();

            if (option.getTranslate().equals(TranslateText.NORMAL)) {
                xAnimation = new SimpleAnimation(0.0F);
                yAnimation = new SimpleAnimation(0.0F);
            } else {
                xAnimationBackIn = new EaseBackIn(380, this.width, 2);
                yAnimationBackIn = new EaseBackIn(380, this.height, 2);
            }
        }
    }

    @Inject(method = "drawScreen", at = @At("HEAD"))
    public void drawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {

        InventoryMod mod = InventoryMod.getInstance();
        pushedAnimMatrix = false;

        if (!mod.isToggled() || (mod.isToggled() && mod.getBackgroundSetting().isToggled())) {
            this.drawDefaultBackground();
        }

        if (mod.isToggled() && mod.getParticleSetting().isToggled()) {
            particle.draw(mouseX, mouseY);
        }

        if (mod.isToggled() && mod.getAnimationSetting().isToggled() && this.width > 0 && this.height > 0) {

            double xmod = 0;
            double ymod = 0;

            Option option = mod.getAnimationTypeSetting().getOption();
            GlStateManager.pushMatrix();
            pushedAnimMatrix = true;

            if (option.getTranslate().equals(TranslateText.NORMAL)) {
                if (xAnimation == null)
                    xAnimation = new SimpleAnimation(0.0F);
                if (yAnimation == null)
                    yAnimation = new SimpleAnimation(0.0F);

                xAnimation.setAnimation(this.width, 18);
                yAnimation.setAnimation(this.height, 18);

                xmod = this.width / 2.0 - (xAnimation.getValue() / 2.0);
                ymod = this.height / 2.0 - (yAnimation.getValue() / 2.0);

                GlStateManager.translate(xmod, ymod, 0);
                GlStateManager.scale(xAnimation.getValue() / this.width, yAnimation.getValue() / this.height, 1);
            } else {
                if (xAnimationBackIn == null)
                    xAnimationBackIn = new EaseBackIn(380, this.width, 2);
                if (yAnimationBackIn == null)
                    yAnimationBackIn = new EaseBackIn(380, this.height, 2);

                xmod = this.width / 2.0 - (xAnimationBackIn.getValue() / 2.0);
                ymod = this.height / 2.0 - (yAnimationBackIn.getValue() / 2.0);

                GlStateManager.translate(xmod, ymod, 0);
                GlStateManager.scale(xAnimationBackIn.getValue() / this.width, yAnimationBackIn.getValue() / this.height, 1);
            }
        }
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    public void postDrawScreenAnim(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (pushedAnimMatrix) {
            GlStateManager.popMatrix();
            pushedAnimMatrix = false;
        }
    }

    @Inject(method = "updateDragSplitting", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;copy()Lnet/minecraft/item/ItemStack;"), cancellable = true)
    private void fixRemnants(CallbackInfo ci) {
        if (this.dragSplittingButton == 2) {
            this.dragSplittingRemnant = mc.thePlayer.inventory.getItemStack().getMaxStackSize();
            ci.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void preMouseClicked(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        if (mouseButton - 100 == mc.gameSettings.keyBindInventory.getKeyCode()) {
            mc.thePlayer.closeScreen();
            ci.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    private void postMouseClicked(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        checkHotbarKeys(mouseButton - 100);
    }

    @Redirect(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawDefaultBackground()V"))
    public void removeDrawDefaultBackground(GuiContainer instance) {
    }
}
