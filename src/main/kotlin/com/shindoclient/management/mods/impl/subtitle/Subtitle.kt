package com.shindoclient.management.mods.impl.subtitle

import com.shindoclient.animation.simple.SimpleAnimation
import net.minecraft.client.Minecraft
import net.minecraft.util.Vec3

class Subtitle {
	private val subtitle: String
	private var startTime: Long
	private var location: Vec3

	private var remove = false
	private var done = false

	var animation: SimpleAnimation = SimpleAnimation(0.0f)

	constructor(subtitleIn: String, locationIn: Vec3) {
		this.subtitle = subtitleIn
		this.location = locationIn
		this.startTime = Minecraft.getSystemTime()
		this.remove = false
		this.done = false
	}

	fun getString(): String {
		return this.subtitle
	}

	fun getStartTime(): Long {
		return this.startTime
	}

	fun getLocation(): Vec3 {
		return this.location
	}

	fun refresh(locationIn: Vec3) {
		this.location = locationIn
		this.startTime = Minecraft.getSystemTime()
	}

	fun isRemove(): Boolean {
		return remove
	}

	fun setRemove(remove: Boolean) {
		this.remove = remove
	}

	fun isDone(): Boolean {
		return done
	}

	fun setDone(done: Boolean) {
		this.done = done
	}

}