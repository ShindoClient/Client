package com.shindoclient.injection.mixin.mixins.block;

import com.shindoclient.management.mods.impl.ClearGlassMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.material.Material;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockGlass.class)
public class MixinBlockGlass extends Block {

    protected MixinBlockGlass(Material materialIn) {
        super(materialIn);
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess worldIn, BlockPos pos, EnumFacing side) {

        ClearGlassMod clearGlass = ClearGlassMod.getInstance();

        if (clearGlass != null && clearGlass.isToggled() && clearGlass.getNormalSetting().isToggled()) {
            return false;
        }
        return super.shouldSideBeRendered(worldIn, pos, side);
    }
}
