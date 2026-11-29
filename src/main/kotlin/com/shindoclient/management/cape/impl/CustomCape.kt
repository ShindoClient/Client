package com.shindoclient.management.cape.impl

import com.shindoclient.management.cape.CapeCategory
import net.minecraft.util.ResourceLocation
import java.io.File

class CustomCape(name: String?, val sample: File?, cape: ResourceLocation?, category: CapeCategory?) : Cape(name, cape, category)
