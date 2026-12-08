package com.shindoclient.management.cape.impl

import com.shindoclient.management.cape.CapeCategory
import net.minecraft.util.ResourceLocation


class NormalCape : Cape {

	private var sample: ResourceLocation?

	constructor(name: String, sample: ResourceLocation?, cape: ResourceLocation?, category: CapeCategory) : super(name, cape!!, category){

		this.sample = sample
	}

	fun getSample(): ResourceLocation? {
		return sample
	}
}
