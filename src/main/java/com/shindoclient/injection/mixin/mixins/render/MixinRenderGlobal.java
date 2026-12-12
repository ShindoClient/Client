package com.shindoclient.injection.mixin.mixins.render;

import java.util.Set;

import net.minecraft.util.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.shindoclient.injection.interfaces.IMixinRenderGlobal;
import com.shindoclient.injection.interfaces.IMixinVisGraph;
import com.shindoclient.utils.EnumFacings;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.util.EnumFacing;

@Mixin(RenderGlobal.class)
public class MixinRenderGlobal implements IMixinRenderGlobal {

    @Shadow
    private WorldClient theWorld;

    @Redirect(method = "setupTerrain", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/EnumFacing;values()[Lnet/minecraft/util/EnumFacing;"))
    private EnumFacing[] setupTerrain$getCachedArray() {
        return EnumFacings.getFACINGS();
    }
    
    @Redirect(method = "getVisibleFacings", at = @At(value = "NEW", target = "Lnet/minecraft/client/renderer/chunk/VisGraph;<init>()V", remap = false))
    private VisGraph setLimitScan() {
        VisGraph visGraph = new VisGraph();
        ((IMixinVisGraph) visGraph).client$setLimitScan(true);
        return visGraph;
    }
    
	@Override
	public WorldClient client$getWorldClient() {
		return theWorld;
	}
}
