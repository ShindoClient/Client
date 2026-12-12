package com.shindoclient.utils

import net.minecraft.util.EnumFacing

@Suppress("UNUSED")
object EnumFacings {

	@JvmStatic var FACINGS: Array<EnumFacing> = arrayOf(EnumFacing.DOWN, EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST)
	@JvmStatic var HORIZONTAL_FACINGS: Array<EnumFacing> = arrayOf(EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST)
	@JvmStatic var VERTICAL_FACINGS: Array<EnumFacing> = arrayOf(EnumFacing.UP, EnumFacing.DOWN)
}
