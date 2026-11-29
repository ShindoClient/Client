package com.shindoclient.management.mods.impl.subtitle

import com.shindoclient.animation.simple.SimpleAnimation
import net.minecraft.client.Minecraft
import net.minecraft.util.Vec3

class Subtitle(val string: String?, var location: Vec3?) {
    var startTime: Long
        private set

    var isRemove: Boolean = false
    var isDone: Boolean = false

    var animation: SimpleAnimation = SimpleAnimation(0.0f)

    init {
        this.startTime = Minecraft.getSystemTime()
    }

    fun refresh(locationIn: Vec3?) {
        this.location = locationIn
        this.startTime = Minecraft.getSystemTime()
    }
}