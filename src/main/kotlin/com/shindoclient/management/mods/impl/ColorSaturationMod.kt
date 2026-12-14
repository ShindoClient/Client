package com.shindoclient.management.mods.impl

import com.google.gson.JsonSyntaxException
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventShader
import com.shindoclient.injection.interfaces.IMixinShaderGroup
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.shader.Shader
import net.minecraft.client.shader.ShaderGroup
import net.minecraft.util.ResourceLocation
import java.io.IOException
import java.util.function.Consumer


class ColorSaturationMod: Mod(Lucide.Paintbrush, TranslateText.COLOR_SATURATION, TranslateText.COLOR_SATURATION_DESCRIPTION, ModCategory.RENDER, "", false) {

	private val COLOR_SATURATION = ResourceLocation("minecraft:shaders/post/colorsaturation.json")
	private var group: ShaderGroup? = null
	private var prevHue: Float = 0f
	private var prevSaturation: Float = 0f
	private var prevBrightness: Float = 0f
	private var prevContrast: Float = 0f
	private var prevWidth: Int = 0
	private var prevHeight: Int = 0
	private var uniformsApplied = false

	private val hueSetting = NumberSetting(TranslateText.HUE, this, 0.0, 0.0, 1.0, false)
	private val brightnessSetting = NumberSetting(TranslateText.BRIGHTNESS, this, 0.5, 0.0, 1.0, false)
	private val contrastSetting = NumberSetting(TranslateText.CONTRAST, this, 0.5, 0.0, 1.0, false)
	private val saturationSetting = NumberSetting(TranslateText.SATURATION, this, 0.5, 0.0, 1.0, false)

	private fun deleteGroup() {
		if (group != null) {
			group!!.deleteShaderGroup()
			group = null
		}
		uniformsApplied = false
	}

	@EventTarget
	fun onShader(event: EventShader) {
		val sr = ScaledResolution(mc)

		val hue = hueSetting.getValueFloat()
		val saturation = saturationSetting.getValueFloat()
		val brightness = brightnessSetting.getValueFloat()
		val contrast = contrastSetting.getValueFloat()

		if (group == null || prevWidth != sr.scaledWidth || prevHeight != sr.scaledHeight) {
			prevWidth = sr.scaledWidth
			prevHeight = sr.scaledHeight

			deleteGroup()

			try {
				group = ShaderGroup(mc.textureManager, mc.resourceManager, mc.framebuffer, COLOR_SATURATION)
				group!!.createBindFramebuffers(mc.displayWidth, mc.displayHeight)
			} catch (error: JsonSyntaxException) {
				error.printStackTrace()
				deleteGroup()
				return
			} catch (error: IOException) {
				error.printStackTrace()
				deleteGroup()
				return
			}
		}

		if (group == null) {
			return
		}

		if (!uniformsApplied || prevHue != hue || prevSaturation != saturation || prevBrightness != brightness || prevContrast != contrast) {
			(group as IMixinShaderGroup).getListShaders().forEach(Consumer { shader: Shader? ->
				val hueUniform = shader!!.shaderManager.getShaderUniform("hue")
				val contrastUniform = shader.shaderManager.getShaderUniform("Contrast")
				val brightnessUniform = shader.shaderManager.getShaderUniform("Brightness")
				val saturationUniform = shader.shaderManager.getShaderUniform("Saturation")

				if (hueUniform != null) {
					hueUniform.set(hue)
				}

				if (contrastUniform != null) {
					contrastUniform.set(contrast)
				}

				if (brightnessUniform != null) {
					brightnessUniform.set(brightness)
				}
				if (saturationUniform != null) {
					saturationUniform.set(saturation)
				}
			})

			prevHue = hue
			prevSaturation = saturation
			prevBrightness = brightness
			prevContrast = contrast
			uniformsApplied = true
		}

		event.groups.add(group)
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
