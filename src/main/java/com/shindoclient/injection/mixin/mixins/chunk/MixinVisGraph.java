package com.shindoclient.injection.mixin.mixins.chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.shindoclient.injection.interfaces.IMixinVisGraph;
import net.minecraft.client.renderer.chunk.VisGraph;

@Mixin(VisGraph.class)
public class MixinVisGraph implements IMixinVisGraph {

    @Unique
    private boolean client$limitScan;

    @Override
    public void client$setLimitScan(boolean limitScan) {
        this.client$limitScan = limitScan;
    }
}
