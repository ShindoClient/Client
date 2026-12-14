package com.shindoclient.management.profile.mainmenu.impl

import com.glideclient.render.offscreen.RenderTarget
import com.shindoclient.animation.simple.SimpleAnimation
import eu.shoroa.contrib.shader.UIShader
import eu.shoroa.contrib.shader.uniform.Uniform
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.BufferUtils
import org.lwjgl.input.Mouse
import org.lwjgl.opengl.Display
import org.lwjgl.opengl.GL11
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import java.nio.file.Files
import javax.imageio.ImageIO
import kotlin.math.max

class ShaderBackground : Background {
	private var shader: UIShader? = null
	private val trashAnimation = SimpleAnimation()
	private val image: File
	private var thumbnail: File? = null
	private val THUMBNAIL_TARGET = RenderTarget(120, 65)

	constructor(id: Int, name: String, image: File) : super(id, name) {
		this.image = image
		this.shader = UIShader("shindo/shaders/vertex.vert", "file://" + image.absolutePath)
	}

	fun getImage(): File {
		return image
	}

	fun getTrashAnimation(): SimpleAnimation {
		return trashAnimation
	}

	fun getShader(): UIShader {
		return shader!!
	}

	fun getThumbnail(): File? {
		if (thumbnail == null) {
			try {
				thumbnail = File(Files.createTempDirectory("shindo-thumbnails").toFile(), image.absolutePath.hashCode().toString() + ".png")

				if (!THUMBNAIL_TARGET.isInitialized) THUMBNAIL_TARGET.init()

				val previewShader = UIShader("shindo/shaders/vertex.vert", "file://" + image.absolutePath)
				previewShader.init()
				try {
					val w = THUMBNAIL_TARGET.width
					val h = THUMBNAIL_TARGET.height
					THUMBNAIL_TARGET.begin()
					GlStateManager.matrixMode(GL11.GL_PROJECTION)
					GlStateManager.pushMatrix()
					GlStateManager.loadIdentity()
					GL11.glOrtho(0.0, w.toDouble(), h.toDouble(), 0.0, -1.0, 1.0)
					GlStateManager.matrixMode(GL11.GL_MODELVIEW)
					GlStateManager.pushMatrix()
					GlStateManager.loadIdentity()
					GlStateManager.clearColor(0f, 0f, 0f, 1f)
					GlStateManager.clear(GL11.GL_COLOR_BUFFER_BIT)
					try {
						previewShader.attach()
						previewShader.uniform(Uniform.makeFloat("time", 0f))
						previewShader.uniform(Uniform.makeVec2("resolution", w.toFloat(), h.toFloat()))
						previewShader.uniform(Uniform.makeVec2("mouse", Mouse.getX().toFloat() / max(1, Display.getWidth()), (Display.getHeight() - Mouse.getY()).toFloat() / max(1, Display.getHeight())))
						previewShader.rect(0f, 0f, w.toFloat(), h.toFloat())
					} finally {
						previewShader.detach()
						GlStateManager.popMatrix()
						GlStateManager.matrixMode(GL11.GL_PROJECTION)
						GlStateManager.popMatrix()
						GlStateManager.matrixMode(GL11.GL_MODELVIEW)
						THUMBNAIL_TARGET.end()
					}
				} finally {
					previewShader.free()
				}

				val w = THUMBNAIL_TARGET.width
				val h = THUMBNAIL_TARGET.height

				val buf = BufferUtils.createByteBuffer(w * h * 4)
				val previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)
				GL11.glBindTexture(GL11.GL_TEXTURE_2D, THUMBNAIL_TARGET.getTextureID())
				GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf)
				GL11.glBindTexture(GL11.GL_TEXTURE_2D, previousTexture)

				val out = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
				for (y in 0..<h) for (x in 0..<w) {
					val i = ((h - 1 - y) * w + x) * 4
					out.setRGB(x, y, ((255) shl 24) or ((buf.get(i).toInt() and 255) shl 16) or ((buf.get(i + 1).toInt() and 255) shl 8) or (buf.get(i + 2).toInt() and 255))
				}

				ImageIO.write(out, "PNG", thumbnail)
			} catch (e: IOException) {
				throw RuntimeException(e)
			}
		}
		return thumbnail
	}
}