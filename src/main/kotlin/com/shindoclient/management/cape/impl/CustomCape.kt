package com.shindoclient.management.cape.impl

import com.shindoclient.management.cape.CapeCategory
import net.minecraft.util.ResourceLocation
import java.io.File


class CustomCape : Cape{
	private var sample: File?

	constructor(name: String, sample: File, cape: ResourceLocation, category: CapeCategory) : super(name, cape, category) {

		this.sample = sample
	}

	fun getSample(): File? {
		return sample
	}
}
