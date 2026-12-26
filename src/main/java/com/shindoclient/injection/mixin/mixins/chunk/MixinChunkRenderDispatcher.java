package com.shindoclient.injection.mixin.mixins.chunk;

import com.shindoclient.logger.ShindoLogger;
import com.shindoclient.management.mods.impl.FPSBoostMod;
import net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkRenderDispatcher.class)
public class MixinChunkRenderDispatcher {

    @Inject(method = "getNextChunkUpdate", at = @At("HEAD"))
    private void limitChunkUpdates(final CallbackInfoReturnable<ChunkCompileTaskGenerator> cir) {

        FPSBoostMod mod = FPSBoostMod.getInstance();

        if (mod != null && mod.isToggled() && mod.getChunkDelaySetting().isToggled()) {
            try {
                Thread.sleep(mod.getDelaySetting().getValueLong() * 15);
            } catch (InterruptedException e) {
                ShindoLogger.error("Error while limiting chunk updates", e);
            }
        }
    }
}
