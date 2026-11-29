package com.shindoclient.management.nanovg.asset

import net.minecraft.client.Minecraft
import org.lwjgl.nanovg.NanoVG
import com.shindoclient.logger.ShindoLogger
import org.lwjgl.nanovg.NanoVGGL2
import org.lwjgl.stb.STBImage
import org.lwjgl.nanovg.NanoSVG
import com.shindoclient.utils.IOUtils
import net.minecraft.util.ResourceLocation
import org.lwjgl.system.MemoryUtil
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.lang.Exception
import java.lang.StringBuilder
import java.util.HashMap
import kotlin.math.max

class AssetManager {
    private val mc: Minecraft = Minecraft.getMinecraft()

    private val imageCache = HashMap<String?, NVGAsset?>()
    private val glTextureCache = HashMap<Int?, Int?>()
    private val svgCache = HashMap<String?, NVGAsset?>()

    @JvmOverloads fun loadImage(nvg: Long, texture: Int, width: Float, height: Float, flags: Int = 0): Boolean {
        if (!glTextureCache.containsKey(texture)) {
            glTextureCache.put(texture, NanoVGGL2.nvglCreateImageFromHandle(nvg, texture, width.toInt(), -height.toInt(), flags))

            return true
        }

        return true
    }

    fun loadImage(nvg: Long, location: ResourceLocation): Boolean {
        if (!imageCache.containsKey(location.getResourcePath())) {
            val width = intArrayOf(0)
            val height = intArrayOf(0)
            val channels = intArrayOf(0)

            val image = IOUtils.resourceToByteBuffer(location)

            if (image == null) {
                return false
            }

            val buffer = STBImage.stbi_load_from_memory(image, width, height, channels, 4)

            if (buffer == null) {
                return false
            }

            imageCache.put(location.getResourcePath(), NVGAsset(NanoVG.nvgCreateImageRGBA(nvg, width[0], height[0], NanoVG.NVG_IMAGE_REPEATX or NanoVG.NVG_IMAGE_REPEATY or NanoVG.NVG_IMAGE_GENERATE_MIPMAPS, buffer), width[0], height[0]))

            return true
        }

        return true
    }

    fun loadImage(nvg: Long, file: File): Boolean {
        if (!imageCache.containsKey(file.getName())) {
            val width = intArrayOf(0)
            val height = intArrayOf(0)
            val channels = intArrayOf(0)

            val image = IOUtils.resourceToByteBuffer(file)

            if (image == null) {
                return false
            }

            val buffer = STBImage.stbi_load_from_memory(image, width, height, channels, 4)

            if (buffer == null) {
                return false
            }

            imageCache.put(file.getName(), NVGAsset(NanoVG.nvgCreateImageRGBA(nvg, width[0], height[0], NanoVG.NVG_IMAGE_REPEATX or NanoVG.NVG_IMAGE_REPEATY or NanoVG.NVG_IMAGE_GENERATE_MIPMAPS, buffer), width[0], height[0]))

            return true
        }

        return true
    }

    fun loadSvg(nvg: Long, location: ResourceLocation, width: Float, height: Float): Boolean {
        val name = location.getResourcePath() + "-" + width + "-" + height

        if (!svgCache.containsKey(name)) {
            try {
                val inputStream = mc.getResourceManager().getResource(location).getInputStream()

                if (inputStream == null) {
                    return false
                }

                val resultStringBuilder = StringBuilder()

                BufferedReader(InputStreamReader(inputStream)).use { br ->
                    var line: String?
                    while ((br.readLine().also { line = it }) != null) {
                        resultStringBuilder.append(line)
                    }
                }
                val s: CharSequence = resultStringBuilder.toString()
                val svg = NanoSVG.nsvgParse(s, "px", 96f)

                if (svg == null) {
                    return false
                }

                val rasterizer = NanoSVG.nsvgCreateRasterizer()

                var w = svg.width().toInt()
                var h = svg.height().toInt()

                val scale = max(width / w, height / h)
                w = (w * scale).toInt()
                h = (h * scale).toInt()

                val image = MemoryUtil.memAlloc(w * h * 4)
                NanoSVG.nsvgRasterize(rasterizer, svg, 0f, 0f, scale, image, w, h, w * 4)

                NanoSVG.nsvgDeleteRasterizer(rasterizer)
                NanoSVG.nsvgDelete(svg)

                svgCache.put(name, NVGAsset(NanoVG.nvgCreateImageRGBA(nvg, w, h, NanoVG.NVG_IMAGE_REPEATX or NanoVG.NVG_IMAGE_REPEATY or NanoVG.NVG_IMAGE_GENERATE_MIPMAPS, image), w, h))

                return true
            } catch (e: Exception) {
                ShindoLogger.error("Failed to load svg", e)

                return false
            }
        }

        return true
    }

    fun getImage(location: ResourceLocation): Int {
        return imageCache.get(location.getResourcePath())!!.getImage()
    }

    fun getImage(file: File): Int {
        return imageCache.get(file.getName())!!.getImage()
    }

    fun getImage(texture: Int): Int {
        return glTextureCache.get(texture)!!
    }

    fun removeImage(nvg: Long, location: ResourceLocation) {
        NanoVG.nvgDeleteImage(nvg, imageCache.get(location.getResourcePath())!!.getImage())
        imageCache.remove(location.getResourcePath())
    }

    fun removeImage(nvg: Long, file: File) {
        NanoVG.nvgDeleteImage(nvg, imageCache.get(file.getName())!!.getImage())
        imageCache.remove(file.getName())
    }

    fun getSvg(location: ResourceLocation, width: Float, height: Float): Int {
        val name = location.getResourcePath() + "-" + width + "-" + height

        return svgCache.get(name)!!.getImage()
    }

    fun removeSvg(nvg: Long, path: String?, width: Float, height: Float) {
        val name = path + "-" + width + "-" + height

        NanoVG.nvgDeleteImage(nvg, svgCache.get(name)!!.getImage())
        svgCache.remove(name)
    }
}
