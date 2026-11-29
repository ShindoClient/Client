package com.shindoclient.management.cape

import com.shindoclient.Shindo
import net.minecraft.client.Minecraft
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.cape.impl.NormalCape
import com.shindoclient.management.cape.impl.CustomCape
import com.shindoclient.management.cape.impl.Cape
import com.shindoclient.logger.ShindoLogger
import net.minecraft.client.renderer.texture.DynamicTexture
import com.shindoclient.utils.ImageUtils
import com.shindoclient.utils.file.FileUtils
import net.minecraft.util.ResourceLocation
import java.io.File
import java.io.IOException
import java.lang.Exception
import java.util.ArrayList
import javax.imageio.ImageIO

class CapeManager {
    private val mc: Minecraft = Minecraft.getMinecraft()

    val capes: ArrayList<Cape> = ArrayList<Cape>()
    private var currentCape: Cape?

    init {
        val instance: Shindo = Shindo.Companion.getInstance()
        val fileManager = instance.getFileManager()
        val customCapeDir = fileManager.getCustomCapeDir()
        val cacheDir = fileManager.getCapeCacheDir()

        capes.add(NormalCape("None", null, null, CapeCategory.ALL))

        add("Minecon 2011", "minecon/2011-sample.png", "minecon/2011.png", CapeCategory.MINECON)
        add("Minecon 2012", "minecon/2012-sample.png", "minecon/2012.png", CapeCategory.MINECON)
        add("Minecon 2013", "minecon/2013-sample.png", "minecon/2013.png", CapeCategory.MINECON)
        add("Minecon 2015", "minecon/2015-sample.png", "minecon/2015.png", CapeCategory.MINECON)
        add("Minecon 2016", "minecon/2016-sample.png", "minecon/2016.png", CapeCategory.MINECON)

        add("Canada", "flag/canada-sample.png", "flag/canada.png", CapeCategory.FLAG)
        add("commonwealth", "flag/commonwealth-sample.png", "flag/commonwealth.png", CapeCategory.FLAG)
        add("England", "flag/england-sample.png", "flag/england.png", CapeCategory.FLAG)
        add("Europe", "flag/europe-sample.png", "flag/europe.png", CapeCategory.FLAG)
        add("France", "flag/france-sample.png", "flag/france.png", CapeCategory.FLAG)
        add("Germany", "flag/germany-sample.png", "flag/germany.png", CapeCategory.FLAG)
        add("India", "flag/india-sample.png", "flag/india.png", CapeCategory.FLAG)
        add("Indonesia", "flag/indonesia-sample.png", "flag/indonesia.png", CapeCategory.FLAG)
        add("Italy", "flag/italy-sample.png", "flag/italy.png", CapeCategory.FLAG)
        add("Japan", "flag/japan-sample.png", "flag/japan.png", CapeCategory.FLAG)
        add("Korea", "flag/korean-sample.png", "flag/korean.png", CapeCategory.FLAG)
        add("LGBT", "flag/lgbt-sample.png", "flag/lgbt.png", CapeCategory.FLAG)
        add("NATO", "flag/nato-sample.png", "flag/nato.png", CapeCategory.FLAG)
        add("Scotland", "flag/scotland-sample.png", "flag/scotland.png", CapeCategory.FLAG)
        add("Trans", "flag/trans-sample.png", "flag/trans.png", CapeCategory.FLAG)
        add("Ukraine", "flag/ukraine-sample.png", "flag/ukraine.png", CapeCategory.FLAG)
        add("UN", "flag/un-sample.png", "flag/un.png", CapeCategory.FLAG)
        add("United Kingdom", "flag/united-kingdom-sample.png", "flag/united-kingdom.png", CapeCategory.FLAG)
        add("United States", "flag/united-states-sample.png", "flag/united-states.png", CapeCategory.FLAG)

        add("Blue", "shindo/blue-sample.png", "shindo/blue.png", CapeCategory.SOAR)
        add("Orange", "shindo/orange-sample.png", "shindo/orange.png", CapeCategory.SOAR)
        add("Terminal", "shindo/terminal-sample.png", "shindo/terminal.png", CapeCategory.SOAR)
        add("Candy", "shindo/candy-sample.png", "shindo/candy.png", CapeCategory.SOAR)
        add("Candy Floss", "shindo/candyfloss-sample.png", "shindo/candyfloss.png", CapeCategory.SOAR)
        add("Northern Lights", "shindo/northenlights-sample.png", "shindo/northenlights.png", CapeCategory.SOAR)
        add("Ocean", "shindo/ocean-sample.png", "shindo/ocean.png", CapeCategory.SOAR)
        add("Parrot", "shindo/parrot-sample.png", "shindo/parrot.png", CapeCategory.SOAR)
        add("Skylight", "shindo/skylight-sample.png", "shindo/skylight.png", CapeCategory.SOAR)
        add("Sour Apple", "shindo/sourapple-sample.png", "shindo/sourapple.png", CapeCategory.SOAR)
        add("Glide", "shindo/glide-sample.png", "shindo/glide.png", CapeCategory.SOAR)

        add("Aurora", "cartoon/aurora-sample.png", "cartoon/aurora.png", CapeCategory.CARTOON)
        add("Beach Girl", "cartoon/beachgirl-sample.png", "cartoon/beachgirl.png", CapeCategory.CARTOON)
        add("Beach Hut", "cartoon/beachhut-sample.png", "cartoon/beachhut.png", CapeCategory.CARTOON)
        add("Bridgeend", "cartoon/bridgeend-sample.png", "cartoon/bridgeend.png", CapeCategory.CARTOON)
        add("Cat", "cartoon/cat-sample.png", "cartoon/cat.png", CapeCategory.CARTOON)
        add("Cyber Cat", "cartoon/cybercat-sample.png", "cartoon/cybercat.png", CapeCategory.CARTOON)
        add("Decayed", "cartoon/decayed-sample.png", "cartoon/decayed.png", CapeCategory.CARTOON)
        add("Kitty", "cartoon/kitty-sample.png", "cartoon/kitty.png", CapeCategory.CARTOON)
        add("Lost World", "cartoon/lostworld-sample.png", "cartoon/lostworld.png", CapeCategory.CARTOON)
        add("Mountain", "cartoon/mountain-sample.png", "cartoon/mountain.png", CapeCategory.CARTOON)
        add("Stargazing Girl", "cartoon/stargazinggirl-sample.png", "cartoon/stargazinggirl.png", CapeCategory.CARTOON)
        add("Stellagate", "cartoon/stellagate-sample.png", "cartoon/stellagate.png", CapeCategory.CARTOON)
        add("Stray", "cartoon/stray-sample.png", "cartoon/stray.png", CapeCategory.CARTOON)

        add("BreadCat", "misc/breadcat-sample.png", "misc/breadcat.png", CapeCategory.MISC)
        add("Horse", "misc/horse-sample.png", "misc/horse.png", CapeCategory.MISC)
        add("Trans Arch", "misc/transarch-sample.png", "misc/transarch.png", CapeCategory.MISC)

        currentCape = getCapeByName(InternalSettingsMod.Companion.getInstance().getCapeConfigName())

        for (f in customCapeDir.listFiles()) {
            if (FileUtils.isImageFile(f)) {
                val file = File(cacheDir, f.getName() + ".png")

                if (!file.exists()) {
                    try {
                        val image = ImageIO.read(f)
                        val width = image.getWidth()
                        val height = image.getHeight()

                        val outputImage = ImageUtils.scissor(image, (width * 0.03125).toInt(), (height * 0.0625).toInt(), (width * 0.125).toInt(), (height * 0.46875).toInt())

                        ImageIO.write(ImageUtils.resize(outputImage, 1000, 1700), "png", file)
                    } catch (e: IOException) {
                        ShindoLogger.error("Failed to load image", e)
                        continue
                    }
                }

                if (file.exists()) {
                    try {
                        val cape = DynamicTexture(ImageIO.read(f))

                        addCustomCape(f.getName().replace("." + FileUtils.getExtension(f), ""), file,
                            mc.getTextureManager().getDynamicTextureLocation(f.getName().hashCode().toString(), cape), CapeCategory.CUSTOM)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }

        for (c in capes) {
            if (c is NormalCape) {
                val cape = c

                if (cape.getSample() != null) {
                    instance.getNanoVGManager().loadImage(cape.getSample())
                }
            }

            if (c is CustomCape) {
                val cape = c

                if (cape.getSample() != null) {
                    instance.getNanoVGManager().loadImage(cape.getSample())
                }
            }
            if (c.getCape() != null) {
                mc.getTextureManager().bindTexture(c.getCape())
            }
        }
    }

    private fun add(name: String, samplePath: String, capePath: String, category: CapeCategory) {
        val cosmeticPath = "shindo/cosmetics/cape/"

        capes.add(NormalCape(name, ResourceLocation(cosmeticPath + samplePath), ResourceLocation(cosmeticPath + capePath), category))
    }

    private fun addCustomCape(name: String, sample: File, cape: ResourceLocation?, category: CapeCategory) {
        capes.add(CustomCape(name, sample, cape, category))
    }

    fun getCurrentCape(): Cape? {
        return currentCape
    }

    fun setCurrentCape(currentCape: Cape) {
        this.currentCape = currentCape
        InternalSettingsMod.Companion.getInstance().setCapeConfigName(currentCape.getName())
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
