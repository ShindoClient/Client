package com.shindoclient.management.quickplay

import net.minecraft.util.ResourceLocation
import java.util.ArrayList

open class QuickPlay(val name: String?, val icon: ResourceLocation?) {
    var commands: ArrayList<QuickPlayCommand?>? = ArrayList<QuickPlayCommand?>()

    init {
        this.addCommands()
    }

    open fun addCommands() {}
}
