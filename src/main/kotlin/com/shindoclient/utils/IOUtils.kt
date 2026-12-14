package com.shindoclient.utils

import com.shindoclient.logger.ShindoLogger
import com.shindoclient.utils.transferable.ImageTransferable
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import org.apache.commons.io.IOUtils
import java.awt.Image
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.io.File
import java.io.FileInputStream
import java.nio.Buffer
import java.nio.ByteBuffer
import java.nio.ByteOrder

object IOUtils {
	private val mc: Minecraft = Minecraft.getMinecraft()

	@JvmStatic
	fun copyStringToClipboard(s: String?) {
		val stringSelection = StringSelection(s)
		getToolkit().systemClipboard.setContents(stringSelection, null)
	}

	@JvmStatic
	fun getStringFromClipboard(): String? {

		try {
			return getToolkit().systemClipboard.getContents(null).getTransferData(DataFlavor.stringFlavor).toString()
		} catch (e: Exception) {
			ShindoLogger.error("Failed to get string from clipboard", e)
			return null
		}
	}

	@JvmStatic
	fun copyImageToClipboard(image: Image?) {
		val imageSelection = ImageTransferable(image!!)
		getToolkit().systemClipboard.setContents(imageSelection, null)
	}

	@JvmStatic
	fun getImageFromClipboard(): Image? {
		 try {
			return getToolkit().systemClipboard.getContents(null).getTransferData(DataFlavor.imageFlavor) as Image
		} catch (e: Exception) {
			ShindoLogger.error("Failed to get image from clipboard", e)
			return null
		}
	}

	private fun getToolkit(): Toolkit {
		return Toolkit.getDefaultToolkit()
	}

	@JvmStatic
	fun resourceToByteBuffer(location: ResourceLocation?): ByteBuffer? {
		try {
			mc.resourceManager.getResource(location).inputStream.use { `in` ->
				val bytes = IOUtils.toByteArray(`in`)
				val data = ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).put(bytes)
				(data as Buffer).flip()
				return data
			}
		} catch (e: java.lang.Exception) {
			ShindoLogger.error("Failed to load resource", e)
		}

		return null
	}

	@JvmStatic
	fun resourceToByteBuffer(file: File): ByteBuffer? {
		try {
			FileInputStream(file).use { `in` ->
				val bytes = IOUtils.toByteArray(`in`)
				val data = ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).put(bytes)
				(data as Buffer).flip()
				return data
			}
		} catch (e: java.lang.Exception) {
			ShindoLogger.error("Failed to load resource", e)
		}

		return null
	}
}
