package com.shindoclient.injection.mixin.mixins.world;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.impl.WeatherChangerMod;
import com.shindoclient.management.mods.settings.impl.ComboSetting;
import com.shindoclient.management.mods.settings.impl.combo.Option;
import net.minecraft.world.biome.WorldChunkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldChunkManager.class)
public class MixinWorldChunkManager {

    @Inject(method = "getTemperatureAtHeight", at = @At("HEAD"), cancellable = true)
    public void preGetTemperatureAtHeight(float p_76939_1_, int p_76939_2_, CallbackInfoReturnable<Float> cir) {

        WeatherChangerMod mod = WeatherChangerMod.getInstance();
        ComboSetting setting = mod.getWeatherSetting();
        Option weather = setting.getOption();

        if (mod.isToggled() && weather.getTranslate().equals(TranslateText.SNOW)) {
            cir.setReturnValue(0F);
        }
    }
}
