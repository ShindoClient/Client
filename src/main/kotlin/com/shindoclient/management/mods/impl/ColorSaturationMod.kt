package com.shindoclient.management.mods.impl

import com.google.gson.JsonSyntaxException
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.shader.ShaderGroup
import com.shindoclient.injection.interfaces.IMixinShaderGroup
import com.shindoclient.events.impl.EventShader
import net.minecraft.client.shader.Shader
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import net.minecraft.util.ResourceLocation
import java.io.IOException
import java.util.function.Consumer

class ColorSaturationMod : Mod(Icons.COLOR_BACKGROUND_24, TranslateText.COLOR_SATURATION, TranslateText.COLOR_SATURATION_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val colorsaturation = ResourceLocation("minecraft:shaders/post/colorsaturation.json")
    private var group: ShaderGroup? = null
    private var prevHue = 0f
    private var prevSaturation = 0f
    private var prevBrightness = 0f
    private var prevContrast = 0f
    private var prevWidth = 0
    private var prevHeight = 0

    private val hueSetting = NumberSetting(TranslateText.HUE, this, 0.0, 0.0, 1.0, false)
    private val brightnessSetting = NumberSetting(TranslateText.BRIGHTNESS, this, 0.5, 0.0, 1.0, false)
    private val contrastSetting = NumberSetting(TranslateText.CONTRAST, this, 0.5, 0.0, 1.0, false)
    private val saturationSetting = NumberSetting(TranslateText.SATURATION, this, 0.5, 0.0, 1.0, false)

    @EventTarget fun onShader(event: EventShader) {
        val sr = ScaledResolution(mc)

        val hue = hueSetting.getValueFloat()
        val saturation = saturationSetting.getValueFloat()
        val brightness = brightnessSetting.getValueFloat()
        val contrast = contrastSetting.getValueFloat()

        if (group == null || prevWidth != sr.getScaledWidth() || prevHeight != sr.getScaledHeight()) {
            prevWidth = sr.getScaledWidth()
            prevHeight = sr.getScaledHeight()

            prevHue = hue
            prevSaturation = saturation
            prevBrightness = brightness
            prevContrast = contrast

            try {
                group = ShaderGroup(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), colorsaturation)
                group!!.createBindFramebuffers(mc.displayWidth, mc.displayHeight)
            } catch (error: JsonSyntaxException) {
                error.printStackTrace()
            } catch (error: IOException) {
                error.printStackTrace()
            }
        }

        if (prevHue != hue || prevSaturation != saturation || prevBrightness != brightness || prevContrast != contrast) {
            (group as IMixinShaderGroup).getListShaders().forEach(Consumer { shader: Shader? ->
                val hueUniform = shader!!.getShaderManager().getShaderUniform("hue")
                val contrastUniform = shader.getShaderManager().getShaderUniform("Contrast")
                val brightnessUniform = shader.getShaderManager().getShaderUniform("Brightness")
                val saturationUniform = shader.getShaderManager().getShaderUniform("Saturation")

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
        }

        event.getGroups().add(group)
    }

    override fun onEnable() {
        super.onEnable()
        group = null
    }
}
