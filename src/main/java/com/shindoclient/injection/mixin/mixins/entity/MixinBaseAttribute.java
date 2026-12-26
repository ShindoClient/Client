package com.shindoclient.injection.mixin.mixins.entity;

import net.minecraft.entity.ai.attributes.BaseAttribute;
import net.minecraft.entity.ai.attributes.IAttribute;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BaseAttribute.class)
public class MixinBaseAttribute {

    @Shadow @Final private String unlocalizedName;

    @Unique private int client$cachedHashcode;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void cacheHashcode(IAttribute i, String s, double d1, CallbackInfo ci) {
        this.client$cachedHashcode = this.unlocalizedName != null ? this.unlocalizedName.hashCode() : 0;
    }

    /**
     * @author EldoDebug
     * @reason Returns the pre-computed hashcode.
     */
    @Overwrite
    public int hashCode() {
        return this.client$cachedHashcode;
    }
}
