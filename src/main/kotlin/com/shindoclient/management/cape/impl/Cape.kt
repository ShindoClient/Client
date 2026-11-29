package com.shindoclient.management.cape.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.cape.CapeCategory
import net.minecraft.util.ResourceLocation

open class Cape(val name: String?, val cape: ResourceLocation?, val category: CapeCategory?) {
    val animation: SimpleAnimation = SimpleAnimation()
}
