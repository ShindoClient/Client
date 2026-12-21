package com.shindoclient.management.cape

import com.shindoclient.Shindo
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.cape.impl.Cape
import com.shindoclient.management.cape.impl.CustomCape
import com.shindoclient.management.cape.impl.NormalCape
import com.shindoclient.management.file.FileManager
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.utils.ImageUtils.resize
import com.shindoclient.utils.ImageUtils.scissor
import com.shindoclient.utils.file.FileUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.util.ResourceLocation
import java.io.File
import java.io.IOException
import javax.imageio.ImageIO


class CapeManager {
	private val mc: Minecraft = Minecraft.getMinecraft()

	private val capes = ArrayList<Cape>()
	private var currentCape: Cape? = null

	constructor() {
		val instance = Shindo.getInstance()
		val fileManager: FileManager = instance.getFileManager()
		val customCapeDir: File = fileManager.getCustomCapeDir()
		val cacheDir: File = fileManager.getCapeCacheDir()

		capes.add(NormalCape("None", null, null, CapeCategory.ALL))

		add("Minecon 2011", "minecon/2011-sample.webp", "minecon/2011.webp", CapeCategory.MINECON)
		add("Minecon 2012", "minecon/2012-sample.webp", "minecon/2012.webp", CapeCategory.MINECON)
		add("Minecon 2013", "minecon/2013-sample.webp", "minecon/2013.webp", CapeCategory.MINECON)
		add("Minecon 2015", "minecon/2015-sample.webp", "minecon/2015.webp", CapeCategory.MINECON)
		add("Minecon 2016", "minecon/2016-sample.webp", "minecon/2016.webp", CapeCategory.MINECON)

		add("Canada", "flag/canada-sample.webp", "flag/canada.webp", CapeCategory.FLAG)
		add("commonwealth", "flag/commonwealth-sample.webp", "flag/commonwealth.webp", CapeCategory.FLAG)
		add("England", "flag/england-sample.webp", "flag/england.webp", CapeCategory.FLAG)
		add("Europe", "flag/europe-sample.webp", "flag/europe.webp", CapeCategory.FLAG)
		add("France", "flag/france-sample.webp", "flag/france.webp", CapeCategory.FLAG)
		add("Germany", "flag/germany-sample.webp", "flag/germany.webp", CapeCategory.FLAG)
		add("India", "flag/india-sample.webp", "flag/india.webp", CapeCategory.FLAG)
		add("Indonesia", "flag/indonesia-sample.webp", "flag/indonesia.webp", CapeCategory.FLAG)
		add("Italy", "flag/italy-sample.webp", "flag/italy.webp", CapeCategory.FLAG)
		add("Japan", "flag/japan-sample.webp", "flag/japan.webp", CapeCategory.FLAG)
		add("Korea", "flag/korean-sample.webp", "flag/korean.webp", CapeCategory.FLAG)
		add("LGBT", "flag/lgbt-sample.webp", "flag/lgbt.webp", CapeCategory.FLAG)
		add("NATO", "flag/nato-sample.webp", "flag/nato.webp", CapeCategory.FLAG)
		add("Scotland", "flag/scotland-sample.webp", "flag/scotland.webp", CapeCategory.FLAG)
		add("Trans", "flag/trans-sample.webp", "flag/trans.webp", CapeCategory.FLAG)
		add("Ukraine", "flag/ukraine-sample.webp", "flag/ukraine.webp", CapeCategory.FLAG)
		add("UN", "flag/un-sample.webp", "flag/un.webp", CapeCategory.FLAG)
		add("United Kingdom", "flag/united-kingdom-sample.webp", "flag/united-kingdom.webp", CapeCategory.FLAG)
		add("United States", "flag/united-states-sample.webp", "flag/united-states.webp", CapeCategory.FLAG)

		add("Blue", "soar/blue-sample.webp", "soar/blue.webp", CapeCategory.SOAR)
		add("Orange", "soar/orange-sample.webp", "soar/orange.webp", CapeCategory.SOAR)
		add("Terminal", "soar/terminal-sample.webp", "soar/terminal.webp", CapeCategory.SOAR)
		add("Candy", "soar/candy-sample.webp", "soar/candy.webp", CapeCategory.SOAR)
		add("Candy Floss", "soar/candyfloss-sample.webp", "soar/candyfloss.webp", CapeCategory.SOAR)
		add("Northern Lights", "soar/northenlights-sample.webp", "soar/northenlights.webp", CapeCategory.SOAR)
		add("Ocean", "soar/ocean-sample.webp", "soar/ocean.webp", CapeCategory.SOAR)
		add("Parrot", "soar/parrot-sample.webp", "soar/parrot.webp", CapeCategory.SOAR)
		add("Skylight", "soar/skylight-sample.webp", "soar/skylight.webp", CapeCategory.SOAR)
		add("Sour Apple", "soar/sourapple-sample.webp", "soar/sourapple.webp", CapeCategory.SOAR)
		add("Glide", "soar/glide-sample.webp", "soar/glide.webp", CapeCategory.SOAR)

		add("Aurora", "cartoon/aurora-sample.webp", "cartoon/aurora.webp", CapeCategory.CARTOON)
		add("Beach Girl", "cartoon/beachgirl-sample.webp", "cartoon/beachgirl.webp", CapeCategory.CARTOON)
		add("Beach Hut", "cartoon/beachhut-sample.webp", "cartoon/beachhut.webp", CapeCategory.CARTOON)
		add("Bridgeend", "cartoon/bridgeend-sample.webp", "cartoon/bridgeend.webp", CapeCategory.CARTOON)
		add("Cat", "cartoon/cat-sample.webp", "cartoon/cat.webp", CapeCategory.CARTOON)
		add("Cyber Cat", "cartoon/cybercat-sample.webp", "cartoon/cybercat.webp", CapeCategory.CARTOON)
		add("Decayed", "cartoon/decayed-sample.webp", "cartoon/decayed.webp", CapeCategory.CARTOON)
		add("Kitty", "cartoon/kitty-sample.webp", "cartoon/kitty.webp", CapeCategory.CARTOON)
		add("Lost World", "cartoon/lostworld-sample.webp", "cartoon/lostworld.webp", CapeCategory.CARTOON)
		add("Mountain", "cartoon/mountain-sample.webp", "cartoon/mountain.webp", CapeCategory.CARTOON)
		add("Stargazing Girl", "cartoon/stargazinggirl-sample.webp", "cartoon/stargazinggirl.webp", CapeCategory.CARTOON)
		add("Stellagate", "cartoon/stellagate-sample.webp", "cartoon/stellagate.webp", CapeCategory.CARTOON)
		add("Stray", "cartoon/stray-sample.webp", "cartoon/stray.webp", CapeCategory.CARTOON)

		add("BreadCat", "misc/breadcat-sample.webp", "misc/breadcat.webp", CapeCategory.MISC)
		add("Horse", "misc/horse-sample.webp", "misc/horse.webp", CapeCategory.MISC)
		add("Trans Arch", "misc/transarch-sample.webp", "misc/transarch.webp", CapeCategory.MISC)

		currentCape = getCapeByName(InternalSettingsMod.getInstance().getCapeConfigName())

		for (f in customCapeDir.listFiles()!!) {
			if (FileUtils.isImageFile(f)) {
				val file = File(cacheDir, f.getName() + ".webp")

				if (!file.exists()) {
					try {
						val image = ImageIO.read(f)
						val width = image.width
						val height = image.height

						val outputImage = scissor(image, (width * 0.03125).toInt(), (height * 0.0625).toInt(), (width * 0.125).toInt(), (height * 0.46875).toInt())

						ImageIO.write(resize(outputImage, 1000, 1700), "png", file)
					} catch (e: IOException) {
						ShindoLogger.error("Failed to load image", e)
						continue
					}
				}

				if (file.exists()) {
					try {
						val cape = DynamicTexture(ImageIO.read(f))

						addCustomCape(f.getName().replace("." + FileUtils.getExtension(f), ""), file, mc.textureManager.getDynamicTextureLocation(f.getName().hashCode().toString(), cape), CapeCategory.CUSTOM)
					} catch (e: Exception) {
						ShindoLogger.error("Failed to load custom cape", e)
					}
				}
			}
		}

		for (c in capes) {
			when (c) {
				is NormalCape -> c.getSample()?.let { instance.getNanoVGManager().loadImage(it) }
				is CustomCape -> c.getSample()?.let { instance.getNanoVGManager().loadImage(it) }
			}

			if (c.getCape() != null) {
				mc.textureManager.bindTexture(c.getCape()!!)
			}
		}
	}

	private fun add(name: String, samplePath: String, capePath: String, category: CapeCategory) {
		val cosmeticPath = "shindo/cosmetics/cape/"

		capes.add(NormalCape(name, ResourceLocation(cosmeticPath + samplePath), ResourceLocation(cosmeticPath + capePath), category))
	}

	private fun addCustomCape(name: String, sample: File, cape: ResourceLocation, category: CapeCategory) {
		capes.add(CustomCape(name, sample, cape, category))
	}

	fun getCapes(): ArrayList<Cape> {
		return capes
	}

	fun getCurrentCape(): Cape? {
		return currentCape
	}

	fun setCurrentCape(currentCape: Cape) {
		this.currentCape = currentCape
		InternalSettingsMod.getInstance().setCapeConfigName(currentCape.getName())
	}

	fun getCapeByName(name: String?): Cape {
		for (c in capes) {
			if (c.getName() == name) {
				return c
			}
		}

		return getCapeByName("None")
	}

}
