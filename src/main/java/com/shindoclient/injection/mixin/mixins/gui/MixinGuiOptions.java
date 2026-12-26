package com.shindoclient.injection.mixin.mixins.gui;

import com.shindoclient.injection.interfaces.gui.IMixinGuiOptions;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiOptions.class)
public class MixinGuiOptions extends GuiScreen implements IMixinGuiOptions {

    @Final @Shadow private GuiScreen field_146441_g;
    @Final @Shadow private GameSettings game_settings_1;

    @Override
    public void onGuiClosed() {
        mc.gameSettings.saveOptions();
    }

    @Override
    public GuiScreen client$getParentScreen() {
        return field_146441_g;
    }

    @Override
    public GameSettings client$getGameSettingsObject() {
        return game_settings_1;
    }


}
