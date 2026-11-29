package com.shindoclient.utils

import java.awt.Graphics
import java.awt.Image
import java.awt.image.BufferedImage
import kotlin.math.max

@Suppress("UNUSED")
object ImageUtils {
    fun combine(img1: BufferedImage, img2: BufferedImage): BufferedImage {
        val width = max(img1.width, img2.width)
        val height = max(img1.height, img2.height)
        val combinedImage = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)

        val g: Graphics = combinedImage.createGraphics()
        g.drawImage(img1, 0, 0, null)
        g.drawImage(img2, 0, 0, null)

        return combinedImage
    }

    fun resize(img: BufferedImage, newW: Int, newH: Int): BufferedImage {
        val tmp = img.getScaledInstance(newW, newH, Image.SCALE_SMOOTH)
        val image = BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB)

        val g2d = image.createGraphics()
        g2d.drawImage(tmp, 0, 0, null)
        g2d.dispose()

        return image
    }

    fun scissor(img: BufferedImage?, x: Int, y: Int, width: Int, height: Int): BufferedImage {
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val g2d = image.createGraphics()

        g2d.drawImage(img, 0, 0, width, height, x, y, x + width, y + height, null)
        g2d.dispose()

        return image
    }

    fun flipHorizontal(img: BufferedImage): BufferedImage {
        val width = img.width
        val height = img.height
        val flippedImage = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)

        for (y in 0..<height) {
            for (x in 0..<width) {
                val srcPixel = img.getRGB(x, y)
                val destX = width - x - 1
                flippedImage.setRGB(destX, y, srcPixel)
            }
        }

        return flippedImage
    }

    fun flipVertical(img: BufferedImage): BufferedImage {
        val width = img.width
        val height = img.height
        val flippedImage = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)

        for (y in 0..<height) {
            for (x in 0..<width) {
                val srcPixel = img.getRGB(x, y)
                val destY = height - y - 1
                flippedImage.setRGB(x, destY, srcPixel)
            }
        }

        return flippedImage
    }
}
