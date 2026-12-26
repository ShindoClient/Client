package com.shindoclient.injection.mixin.mixins.entity;

import com.shindoclient.events.impl.EventAttackEntity;
import com.shindoclient.events.impl.EventJump;
import com.shindoclient.injection.interfaces.IMixinEntityPlayer;
import com.shindoclient.management.mods.impl.skin3d.render.CustomizableModelPart;
import com.shindoclient.management.mods.impl.waveycapes.sim.StickSimulation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer implements IMixinEntityPlayer {

    @Unique private final StickSimulation client$stickSimulation = new StickSimulation();
    @Unique private CustomizableModelPart client$headLayer;
    @Unique private CustomizableModelPart[] client$skinLayer;

    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At("HEAD"))
    public void attackEntity(Entity entity, CallbackInfo ci) {
        if (entity.canAttackWithItem()) {
            new EventAttackEntity(entity).call();
        }
    }

    @Inject(method = "jump", at = @At("HEAD"))
    public void preJump(CallbackInfo ci) {
        new EventJump().call();
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void moveCloakUpdate(CallbackInfo info) {
        if ((Object) this instanceof EntityPlayer) {
            simulate((EntityPlayer) (Object) this);
        }
    }

    @Override
    public StickSimulation client$getSimulation() {
        return client$stickSimulation;
    }

    @Override
    public CustomizableModelPart[] client$getSkinLayers() {
        return client$skinLayer;
    }

    @Override
    public void client$setupSkinLayers(CustomizableModelPart[] box) {
        this.client$skinLayer = box;
    }

    @Override
    public CustomizableModelPart client$getHeadLayers() {
        return client$headLayer;
    }

    @Override
    public void client$setupHeadLayers(CustomizableModelPart box) {
        this.client$headLayer = box;
    }
}
