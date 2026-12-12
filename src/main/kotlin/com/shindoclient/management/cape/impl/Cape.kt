package com.shindoclient.management.cape.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.cape.CapeCategory
import net.minecraft.util.ResourceLocation


open class Cape {

	private val name: String
	private val cape: ResourceLocation?
	private val category: CapeCategory

	private val animation = SimpleAnimation()

	constructor(name: String, cape: ResourceLocation?, category: CapeCategory) {
		this.name = name
		this.category = category
		this.cape = cape
	}

	fun getName(): String {
		return name
	}

	fun getCategory(): CapeCategory {
		return category
	}

	fun getAnimation(): SimpleAnimation {
		return animation
	}

	fun getCape(): ResourceLocation? {
		return cape
	}
}
