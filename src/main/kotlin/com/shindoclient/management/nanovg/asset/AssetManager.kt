package com.shindoclient.management.nanovg.asset

import com.shindoclient.logger.ShindoLogger
import com.shindoclient.utils.IOUtils.resourceToByteBuffer
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import org.lwjgl.nanovg.NSVGImage
import org.lwjgl.nanovg.NanoSVG
import org.lwjgl.nanovg.NanoVG
import org.lwjgl.nanovg.NanoVGGL2
import org.lwjgl.stb.STBImage
import org.lwjgl.system.MemoryUtil
import java.awt.image.BufferedImage
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.nio.ByteBuffer
import javax.imageio.ImageIO
import kotlin.math.max

class AssetManager {
	private val mc: Minecraft = Minecraft.getMinecraft()

	private val imageCache = HashMap<String?, NVGAsset?>()
	private val glTextureCache = HashMap<Int?, Int?>()
	private val svgCache = HashMap<String?, NVGAsset?>()

	private fun createImage(nvg: Long, image: BufferedImage, flags: Int): NVGAsset? {
		val width = image.width
		val height = image.height

		if (width <= 0 || height <= 0) {
			return null
		}

		val bufferSize = width.toLong() * height * 4

		if (bufferSize > Int.MAX_VALUE) {
			return null
		}

		val buffer = MemoryUtil.memAlloc(bufferSize.toInt())

		try {
			val pixels = IntArray(width)

			for (y in 0 until height) {
				image.getRGB(0, y, width, 1, pixels, 0, width)

				for (argb in pixels) {
					buffer.put((argb shr 16).toByte())
					buffer.put((argb shr 8).toByte())
					buffer.put(argb.toByte())
					buffer.put((argb shr 24).toByte())
				}
			}

			buffer.flip()

			val imageId = NanoVG.nvgCreateImageRGBA(nvg, width, height, flags, buffer)

			if (imageId == 0) {
				return null
			}

			return NVGAsset(imageId, width, height)
		} finally {
			MemoryUtil.memFree(buffer)
		}
	}

	@JvmOverloads
	fun loadImage(nvg: Long, texture: Int, width: Float, height: Float, flags: Int = 0): Boolean {
		if (!glTextureCache.containsKey(texture)) {
			glTextureCache[texture] = NanoVGGL2.nvglCreateImageFromHandle(nvg, texture, width.toInt(), -height.toInt(), flags)

			return true
		}

		return true
	}

	fun loadImage(nvg: Long, location: ResourceLocation?): Boolean {
		return loadImage(nvg, location, NanoVG.NVG_IMAGE_REPEATX or NanoVG.NVG_IMAGE_REPEATY or NanoVG.NVG_IMAGE_GENERATE_MIPMAPS)
	}

	fun loadImage(nvg: Long, location: ResourceLocation?, flags: Int): Boolean {
		if (location == null) {
			return false
		}

		val key = location.getResourcePath()

		if (imageCache.containsKey(key)) {
			return true
		}

		if (key.endsWith(".webp", ignoreCase = true)) {
			return try {
				val image = mc.resourceManager.getResource(location).inputStream.use { ImageIO.read(it) } ?: return false

				val asset = createImage(nvg, image, flags) ?: return false

				imageCache[key] = asset
				true
			} catch (e: Exception) {
				ShindoLogger.error("Failed to load WebP image: $key", e)
				false
			}
		}

		val width = intArrayOf(0)
		val height = intArrayOf(0)
		val channels = intArrayOf(0)

		val image = resourceToByteBuffer(location) ?: return false

		val buffer = STBImage.stbi_load_from_memory(image, width, height, channels, 4) ?: return false

		try {
			val imageId = NanoVG.nvgCreateImageRGBA(nvg, width[0], height[0], flags, buffer)

			if (imageId == 0) {
				return false
			}

			imageCache[key] = NVGAsset(imageId, width[0], height[0])
		} finally {
			STBImage.stbi_image_free(buffer)
		}

		return true
	}

	fun loadImage(nvg: Long, file: File?): Boolean {
		if (file == null || !file.exists()) {
			return false
		}

		val key = file.absolutePath

		if (imageCache.containsKey(key)) {
			return true
		}

		if (file.extension.equals("webp", ignoreCase = true)) {
			return try {
				val image = ImageIO.read(file) ?: return false
				val asset = createImage(nvg, image, NanoVG.NVG_IMAGE_REPEATX or NanoVG.NVG_IMAGE_REPEATY or NanoVG.NVG_IMAGE_GENERATE_MIPMAPS) ?: return false

				imageCache[key] = asset
				true
			} catch (e: Exception) {
				ShindoLogger.error("Failed to load WebP image: $key", e)
				false
			}
		}

		val width = intArrayOf(0)
		val height = intArrayOf(0)
		val channels = intArrayOf(0)

		val image = resourceToByteBuffer(file) ?: return false

		val buffer = STBImage.stbi_load_from_memory(image, width, height, channels, 4) ?: return false

		try {
			val imageId = NanoVG.nvgCreateImageRGBA(nvg, width[0], height[0], NanoVG.NVG_IMAGE_REPEATX or NanoVG.NVG_IMAGE_REPEATY or NanoVG.NVG_IMAGE_GENERATE_MIPMAPS, buffer)

			if (imageId == 0) {
				return false
			}

			imageCache[key] = NVGAsset(imageId, width[0], height[0])
		} finally {
			STBImage.stbi_image_free(buffer)
		}

		return true
	}

	fun loadSvg(nvg: Long, location: ResourceLocation?, width: Float, height: Float): Boolean {
		if (location == null || width <= 0 || height <= 0) {
			return false
		}

		val name = location.getResourcePath() + "-" + width + "-" + height

		if (!svgCache.containsKey(name)) {
			var svg: NSVGImage? = null
			var rasterizer = 0L
			var image: ByteBuffer? = null

			try {
				val inputStream = mc.resourceManager.getResource(location).inputStream ?: return false

				val resultStringBuilder = StringBuilder()

				BufferedReader(InputStreamReader(inputStream)).use { br ->
					var line: String?
					while ((br.readLine().also { line = it }) != null) {
						resultStringBuilder.append(line)
					}
				}
				val s: CharSequence = resultStringBuilder.toString()
				svg = NanoSVG.nsvgParse(s, "px", 96f)

				if (svg == null) {
					return false
				}

				var w = svg.width().toInt()
				var h = svg.height().toInt()

				if (w <= 0 || h <= 0) {
					return false
				}

				val scale = max(width / w, height / h)
				w = (w * scale).toInt()
				h = (h * scale).toInt()

				if (w <= 0 || h <= 0) {
					return false
				}

				rasterizer = NanoSVG.nsvgCreateRasterizer()
				if (rasterizer == 0L) {
					return false
				}

				image = MemoryUtil.memAlloc(w * h * 4)
				NanoSVG.nsvgRasterize(rasterizer, svg, 0f, 0f, scale, image, w, h, w * 4)

				svgCache[name] = NVGAsset(NanoVG.nvgCreateImageRGBA(nvg, w, h, NanoVG.NVG_IMAGE_REPEATX or NanoVG.NVG_IMAGE_REPEATY or NanoVG.NVG_IMAGE_GENERATE_MIPMAPS, image), w, h)

				return true
			} catch (e: Exception) {
				ShindoLogger.error("Failed to load svg", e)

				return false
			} finally {
				if (image != null) {
					MemoryUtil.memFree(image)
				}
				if (rasterizer != 0L) {
					NanoSVG.nsvgDeleteRasterizer(rasterizer)
				}
				if (svg != null) {
					NanoSVG.nsvgDelete(svg)
				}
			}
		}

		return true
	}

	fun getImage(location: ResourceLocation?): Int {
		if (location == null) {
			return -1
		}
		val asset = imageCache[location.getResourcePath()]
		return asset?.image ?: -1
	}

	fun getImage(file: File?): Int {
		if (file == null) {
			return -1
		}
		val asset = imageCache[file.absolutePath]
		return asset?.image ?: -1
	}

	fun getImage(texture: Int): Int {
		val image = glTextureCache[texture]
		return image ?: -1
	}

	fun removeImage(nvg: Long, location: ResourceLocation?) {
		if (location == null) {
			return
		}
		val asset = imageCache.remove(location.getResourcePath())
		if (asset != null) {
			NanoVG.nvgDeleteImage(nvg, asset.image)
		}
	}

	fun removeImage(nvg: Long, file: File?) {
		if (file == null) {
			return
		}
		val asset = imageCache.remove(file.absolutePath)
		if (asset != null) {
			NanoVG.nvgDeleteImage(nvg, asset.image)
		}
	}

	fun getSvg(location: ResourceLocation?, width: Float, height: Float): Int {
		if (location == null) {
			return -1
		}
		val name = location.getResourcePath() + "-" + width + "-" + height
		val asset = svgCache[name]
		return asset?.image ?: -1
	}

	fun removeSvg(nvg: Long, path: String?, width: Float, height: Float) {
		if (path == null) {
			return
		}
		val name = "$path-$width-$height"
		val asset = svgCache.remove(name)
		if (asset != null) {
			NanoVG.nvgDeleteImage(nvg, asset.image)
		}
	}
}
