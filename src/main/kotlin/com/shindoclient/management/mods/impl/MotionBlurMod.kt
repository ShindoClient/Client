package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventShader
import com.shindoclient.events.impl.EventUpdateDisplay
import com.shindoclient.injection.interfaces.IMixinShaderGroup
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.Sound
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.shader.Shader
import net.minecraft.client.shader.ShaderGroup
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11
import java.util.*
import java.util.function.Consumer

class MotionBlurMod: Mod(Lucide.CircleSpeedLines, TranslateText.MOTION_BLUR, TranslateText.MOTION_BLUR_DESCRIPTION, ModCategory.RENDER, "", false) {
	private var lastCheck = 0L

	private val MOTION_BLUR = ResourceLocation("minecraft:shaders/post/motion_blur.json")
	private var group: ShaderGroup? = null
	private var groupBlur = 0f
	private var loaded = false
	private var prevWidth = 0
	private var prevHeight = 0

	private val typeSetting = ComboSetting(TranslateText.TYPE, this, TranslateText.SHADER, arrayListOf(Option(TranslateText.ACCUM), Option(TranslateText.SHADER)))

	private val amountSetting = NumberSetting(TranslateText.AMOUNT, this, 0.5, 0.1, 0.9, false)

	private fun deleteGroup() {
		if (group != null) {
			group!!.deleteShaderGroup()
			group = null
		}
		loaded = false
	}

	override fun setup() {
		loaded = false
	}

	@EventTarget
	fun onShader(event: EventShader) {
		val sr = ScaledResolution(mc)

		if (typeSetting.getOption().getTranslate() == TranslateText.SHADER) {
			if (group == null || prevWidth != sr.scaledWidth || prevHeight != sr.scaledHeight) {
				prevWidth = sr.scaledWidth
				prevHeight = sr.scaledHeight

				deleteGroup()

				try {
					group = ShaderGroup(mc.textureManager, mc.resourceManager, mc.framebuffer, MOTION_BLUR)
					group!!.createBindFramebuffers(mc.displayWidth, mc.displayHeight)
				} catch (e: Exception) {
					e.printStackTrace()
					deleteGroup()
					return
				}
			}

			if (group == null) {
				return
			}

			if (groupBlur != amountSetting.getValueFloat() || !loaded) {
				loaded = true
				(group as IMixinShaderGroup).getListShaders().forEach(Consumer { shader: Shader? ->
					val factor = shader!!.shaderManager.getShaderUniform("BlurFactor")
					if (factor != null) {
						factor.set(amountSetting.getValueFloat())
					}
				})
				groupBlur = amountSetting.getValueFloat()
			}

			event.groups.add(group)
		}
	}

	@EventTarget
	fun onUpdateDisplay(event: EventUpdateDisplay?) {
		if (typeSetting.getOption().getTranslate() == TranslateText.ACCUM) {
			if (group != null) {
				deleteGroup()
			}

			if (mc.thePlayer != null) {
				GL11.glAccum(259, amountSetting.getValueFloat())
				GL11.glAccum(256, 1.0f - amountSetting.getValueFloat())
				GL11.glAccum(258, 1.0f)

				if (lastCheck + 1000L < System.currentTimeMillis()) {
					lastCheck = System.currentTimeMillis()

					val error = GL11.glGetError()

					if (error == 1282) {
						this.setToggled(false)
						try {
							Sound.play("shindo/audio/error.wav", false)
						} catch (ignored: Exception) {
						}
					}
				}
			}
		}
	}

	override fun onEnable() {
		super.onEnable()
		mc.addScheduledTask(Runnable { this.deleteGroup() })
	}

	override fun onDisable() {
		super.onDisable()
		mc.addScheduledTask(Runnable { this.deleteGroup() })
	}
}
