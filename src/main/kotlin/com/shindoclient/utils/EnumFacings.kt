package com.shindoclient.utils

import net.minecraft.util.EnumFacing

@Suppress("UNUSED")
object EnumFacings {
    @JvmField val FACINGS: Array<EnumFacing> = arrayOf(EnumFacing.DOWN, EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST)
    @JvmField val HORIZONTAL_FACINGS: Array<EnumFacing> = arrayOf(EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST)
    @JvmField val VERTICAL_FACINGS: Array<EnumFacing> = arrayOf(EnumFacing.UP, EnumFacing.DOWN)
}
