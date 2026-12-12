package com.shindoclient.injection.mixin.mixins.block;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import com.shindoclient.injection.interfaces.ICachedHashcode;
import net.minecraft.block.properties.PropertyInteger;

@Mixin(PropertyInteger.class)
public class MixinPropertyInteger {

    /**
     * @author EldoDebug
     * @reason Redirects hashCode lookup to use the cached hashcode from ICachedHashcode interface.
     */
    @Overwrite
    public int hashCode() {
        return ((ICachedHashcode) (Object) this).client$getCachedHashcode();
    }
}