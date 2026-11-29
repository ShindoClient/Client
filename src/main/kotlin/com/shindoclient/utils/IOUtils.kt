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

        return try {
            getToolkit().systemClipboard.getContents(null).getTransferData(DataFlavor.stringFlavor).toString()
        } catch (e: Exception) {
            null
        }
    }

    @JvmStatic
    fun copyImageToClipboard(image: Image?) {
        val imageSelection = ImageTransferable(image!!)
        getToolkit().systemClipboard.setContents(imageSelection, null)
    }

    @JvmStatic
     fun  getImageFromClipboard(): Image? {
         return try {
             getToolkit().systemClipboard.getContents(null).getTransferData(DataFlavor.imageFlavor) as Image
         } catch (e: Exception) {
             null
         }
        }

    private fun getToolkit(): Toolkit {
        return Toolkit.getDefaultToolkit()
    }

    @JvmStatic
    fun resourceToByteBuffer(location: ResourceLocation?): ByteBuffer? {
        try {
            val bytes = IOUtils.toByteArray(mc.resourceManager.getResource(location).inputStream)

            val data = ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).put(bytes)
            (data as Buffer).flip()

            return data
        } catch (e: Exception) {
            ShindoLogger.error("Failed to load resource", e)
        }

        return null
    }

    @JvmStatic
    fun resourceToByteBuffer(file: File): ByteBuffer? {
        try {
            val bytes = IOUtils.toByteArray(FileInputStream(file))

            val data = ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).put(bytes)
            (data as Buffer).flip()

            return data
        } catch (e: Exception) {
            ShindoLogger.error("Failed to load resource", e)
        }

        return null
    }
}
