package com.shindoclient.management.mods.impl.rearview

import com.shindoclient.injection.interfaces.IMixinMinecraft
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.OpenGlHelper
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.ARBFramebufferObject
import org.lwjgl.opengl.GL11
import java.nio.ByteBuffer
import java.nio.IntBuffer


@Suppress("JoinDeclarationAndAssignment")
class RearviewCamera {
	private val mc: Minecraft = Minecraft.getMinecraft()

	private val viewportBuffer: IntBuffer = BufferUtils.createIntBuffer(16)
	private var mirrorFBO: Int
	private var mirrorTex: Int
	private var mirrorDepth: Int
	private var mirrorRenderGlobal: RenderGlobalHelper?

	private var fov: Float
	private var lockCamera: Boolean

	private var renderEndNanoTime: Long = 0
	private var firstUpdate: Boolean = false
	private var recording: Boolean = false

	init {
		mirrorFBO = ARBFramebufferObject.glGenFramebuffers()
		mirrorTex = GL11.glGenTextures()
		mirrorDepth = GL11.glGenTextures()

		GL11.glBindTexture(GL11.GL_TEXTURE_2D, mirrorTex)
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST)
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST)
		GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB8, 800, 600, 0, GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, null as ByteBuffer?)

		GL11.glBindTexture(GL11.GL_TEXTURE_2D, mirrorDepth)
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST)
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST)
		GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_DEPTH_COMPONENT, 800, 600, 0, GL11.GL_DEPTH_COMPONENT, GL11.GL_UNSIGNED_INT, null as ByteBuffer?)

		GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0)

		mirrorRenderGlobal = RenderGlobalHelper()
		fov = 70f
		lockCamera = true
	}

	fun updateMirror() {
		val w: Int
		val h: Int
		val y: Float
		val py: Float
		val p: Float
		val pp: Float
		val hide: Boolean
		val view: Int
		val limit: Int
		var endTime: Long = 0

		val currentScreen: GuiScreen?

		val texture2DWasEnabled = GL11.glGetBoolean(GL11.GL_TEXTURE_2D)
		val blendWasEnabled = GL11.glGetBoolean(GL11.GL_BLEND)
		val depthWasEnabled = GL11.glGetBoolean(GL11.GL_DEPTH_TEST)
		val lightingWasEnabled = GL11.glGetBoolean(GL11.GL_LIGHTING)
		val prevFBO = GL11.glGetInteger(ARBFramebufferObject.GL_DRAW_FRAMEBUFFER_BINDING)
		viewportBuffer.clear()
		GL11.glGetInteger(GL11.GL_VIEWPORT, viewportBuffer)

		if (!this.firstUpdate) {
			mc.renderGlobal.loadRenderers()
			this.firstUpdate = true
		}

		w = mc.displayWidth
		h = mc.displayHeight
		y = (mc as IMixinMinecraft).`client$getRenderViewEntity`().rotationYaw
		py = (mc as IMixinMinecraft).`client$getRenderViewEntity`().prevRotationYaw
		p = (mc as IMixinMinecraft).`client$getRenderViewEntity`().rotationPitch
		pp = (mc as IMixinMinecraft).`client$getRenderViewEntity`().prevRotationPitch
		hide = mc.gameSettings.hideGUI
		view = mc.gameSettings.thirdPersonView
		limit = mc.gameSettings.limitFramerate
		val prevFov = mc.gameSettings.fovSetting
		currentScreen = mc.currentScreen
		var switchedRenderGlobal = false

		try {
			switchToFB()

			if (limit != 0) {
				endTime = renderEndNanoTime
			}

			mc.currentScreen = null
			mc.displayHeight = 600
			mc.displayWidth = 800
			mc.gameSettings.hideGUI = true
			mc.gameSettings.thirdPersonView = 0
			mc.gameSettings.limitFramerate = 0
			mc.gameSettings.fovSetting = this.fov

			(mc as IMixinMinecraft).`client$getRenderViewEntity`().rotationYaw += 180
			(mc as IMixinMinecraft).`client$getRenderViewEntity`().prevRotationYaw += 180

			if (lockCamera) {
				(mc as IMixinMinecraft).`client$getRenderViewEntity`().rotationPitch = 0f
				(mc as IMixinMinecraft).`client$getRenderViewEntity`().prevRotationPitch = 0f
			} else {
				(mc as IMixinMinecraft).`client$getRenderViewEntity`().rotationPitch = -p + 18
				(mc as IMixinMinecraft).`client$getRenderViewEntity`().prevRotationPitch = -pp + 18
			}

			recording = true
			mirrorRenderGlobal?.switchTo()
			switchedRenderGlobal = true

			mc.entityRenderer.renderWorld((mc as IMixinMinecraft).`client$getTimer`().renderPartialTicks, System.nanoTime())
			mc.entityRenderer.setupOverlayRendering()


			if (limit != 0) {
				renderEndNanoTime = endTime
			}
		} finally {
			if (switchedRenderGlobal) {
				mirrorRenderGlobal?.switchFrom()
			}
			recording = false

			mc.currentScreen = currentScreen
			(mc as IMixinMinecraft).`client$getRenderViewEntity`().rotationYaw = y
			(mc as IMixinMinecraft).`client$getRenderViewEntity`().prevRotationYaw = py
			(mc as IMixinMinecraft).`client$getRenderViewEntity`().rotationPitch = p
			(mc as IMixinMinecraft).`client$getRenderViewEntity`().prevRotationPitch = pp
			mc.gameSettings.limitFramerate = limit
			mc.gameSettings.thirdPersonView = view
			mc.gameSettings.hideGUI = hide
			mc.displayWidth = w
			mc.displayHeight = h
			mc.gameSettings.fovSetting = prevFov

			if (texture2DWasEnabled) GlStateManager.enableTexture2D() else GlStateManager.disableTexture2D()
			if (blendWasEnabled) GlStateManager.enableBlend() else GlStateManager.disableBlend()
			if (depthWasEnabled) GlStateManager.enableDepth() else GlStateManager.disableDepth()
			if (lightingWasEnabled) GlStateManager.enableLighting() else GlStateManager.disableLighting()
			GL11.glViewport(viewportBuffer.get(0), viewportBuffer.get(1), viewportBuffer.get(2), viewportBuffer.get(3))

			switchFromFB(prevFBO)
		}
	}

	private fun switchToFB() {
		GlStateManager.enableTexture2D()
		GlStateManager.disableBlend()
		GlStateManager.disableDepth()
		GlStateManager.disableLighting()

		OpenGlHelper.glBindFramebuffer(ARBFramebufferObject.GL_DRAW_FRAMEBUFFER, mirrorFBO)
		OpenGlHelper.glFramebufferTexture2D(OpenGlHelper.GL_FRAMEBUFFER, OpenGlHelper.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, mirrorTex, 0)
		OpenGlHelper.glFramebufferTexture2D(OpenGlHelper.GL_FRAMEBUFFER, OpenGlHelper.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, mirrorDepth, 0)

		val status = OpenGlHelper.glCheckFramebufferStatus(OpenGlHelper.GL_FRAMEBUFFER)
		if (status != OpenGlHelper.GL_FRAMEBUFFER_COMPLETE) {
			System.err.println("[Rearview] Framebuffer incomplete, status: 0x" + Integer.toHexString(status))
		}
	}

	private fun switchFromFB(prevFBO: Int) {
		OpenGlHelper.glBindFramebuffer(ARBFramebufferObject.GL_DRAW_FRAMEBUFFER, prevFBO)
	}

	fun getTexture(): Int {
		return mirrorTex
	}

	fun isRecording(): Boolean {
		return recording
	}

	fun setFov(fov: Float) {
		this.fov = fov
	}

	fun setLockCamera(lockCamera: Boolean) {
		this.lockCamera = lockCamera
	}

	fun dispose() {
		if (mirrorFBO != 0) {
			ARBFramebufferObject.glDeleteFramebuffers(mirrorFBO)
			mirrorFBO = 0
		}
		if (mirrorTex != 0) {
			GL11.glDeleteTextures(mirrorTex)
			mirrorTex = 0
		}
		if (mirrorDepth != 0) {
			GL11.glDeleteTextures(mirrorDepth)
			mirrorDepth = 0
		}
		mirrorRenderGlobal = null
	}
}