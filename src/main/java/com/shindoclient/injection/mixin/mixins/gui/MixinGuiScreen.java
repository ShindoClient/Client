package com.shindoclient.injection.mixin.mixins.gui;

import com.shindoclient.Shindo;
import com.shindoclient.events.impl.EventRenderNotification;
import com.shindoclient.gui.GuiEditHUD;
import com.shindoclient.gui.gamemenus.MenuManager;
import com.shindoclient.gui.mainmenu.GuiShindoMainMenu;
import com.shindoclient.gui.modmenu.GuiModMenu;
import com.shindoclient.management.mods.impl.InternalSettingsMod;
import com.shindoclient.utils.Sound;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

@Mixin(GuiScreen.class)
public abstract class MixinGuiScreen {

    @Shadow public int width;
    @Shadow public int height;
    @Shadow protected Minecraft mc;

    @Shadow
    public abstract void keyTyped(char typedChar, int keyCode);

    @Inject(method = "drawScreen", at = @At("TAIL"))
    public void postDrawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!(mc.currentScreen instanceof GuiModMenu || mc.currentScreen instanceof GuiEditHUD || mc.currentScreen instanceof GuiShindoMainMenu || mc.currentScreen instanceof MenuManager)) {
            new EventRenderNotification().call();
        }
        if (InternalSettingsMod.getInstance().getClickEffectsSetting().isToggled()) {
            Shindo.getInstance().getClickEffects().drawClickEffects();
        }
    }

    @Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
    public void preHandleMouseInput(CallbackInfo ci) {
        if (Mouse.getEventButtonState() && mc.displayWidth > 0 && mc.displayHeight > 0 && Shindo.getInstance().getNotificationManager() != null) {
            int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
            int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
            int mouseButton = Mouse.getEventButton();
            if (Shindo.getInstance().getNotificationManager().mouseClicked(mouseX, mouseY, mouseButton)) {
                Sound.play("shindo/audio/click.wav", true);
                ci.cancel();
            }
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    public void preMouseClicked(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        if (InternalSettingsMod.getInstance().getClickEffectsSetting().isToggled()) {
            Shindo.getInstance().getClickEffects().addClickEffect(mouseX, mouseY);
        }
        Sound.play("shindo/audio/click.wav", true);
    }

    @Overwrite
    public void handleKeyboardInput() throws IOException {
        char c = Keyboard.getEventCharacter();

        if ((Keyboard.getEventKey() == 0 && c >= ' ') || Keyboard.getEventKeyState()) {
            this.keyTyped(c, Keyboard.getEventKey());
        }

        mc.dispatchKeypresses();
    }
}
