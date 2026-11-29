package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.utils.Sound
import org.lwjgl.opengl.GL11
import net.minecraft.client.shader.ShaderGroup
import com.shindoclient.injection.interfaces.IMixinShaderGroup
import com.shindoclient.events.impl.EventShader
import net.minecraft.client.shader.Shader
import com.shindoclient.events.impl.EventUpdateDisplay
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.combo.Option
import net.minecraft.util.ResourceLocation
import java.lang.Exception
import java.util.ArrayList
import java.util.Arrays
import java.util.function.Consumer

class MotionBlurMod : Mod(Icons.IMAGE_MULTIPLE_24, TranslateText.MOTION_BLUR, TranslateText.MOTION_BLUR_DESCRIPTION, ModCategory.RENDER, "", false) {
    private var lastCheck = 0L

    private val motion_blur = ResourceLocation("minecraft:shaders/post/motion_blur.json")
    private var group: ShaderGroup? = null
    private var groupBlur = 0f
    private var loaded = false
    private var prevWidth = 0
    private var prevHeight = 0

    private val typeSetting = ComboSetting(TranslateText.TYPE, this, TranslateText.SHADER, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.ACCUM), Option(TranslateText.SHADER))))

    private val amountSetting = NumberSetting(TranslateText.AMOUNT, this, 0.5, 0.1, 0.9, false)

    override fun setup() {
        loaded = false
    }

    @EventTarget fun onShader(event: EventShader) {
        val sr = ScaledResolution(mc)

        if (typeSetting.getOption().getTranslate() == TranslateText.SHADER) {
            if (group == null || prevWidth != sr.getScaledWidth() || prevHeight != sr.getScaledHeight()) {
                prevWidth = sr.getScaledWidth()
                prevHeight = sr.getScaledHeight()

                groupBlur = amountSetting.getValueFloat()

                try {
                    group = ShaderGroup(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), motion_blur)
                    group!!.createBindFramebuffers(mc.displayWidth, mc.displayHeight)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            if (groupBlur != amountSetting.getValueFloat() || !loaded) {
                loaded = true
                (group as IMixinShaderGroup).getListShaders().forEach(Consumer { shader: Shader? ->
                    val factor = shader!!.getShaderManager().getShaderUniform("BlurFactor")
                    if (factor != null) {
                        factor.set(amountSetting.getValueFloat())
                    }
                })
                groupBlur = amountSetting.getValueFloat()
            }

            event.getGroups().add(group)
        }
    }

    @EventTarget fun onUpdateDisplay(event: EventUpdateDisplay?) {
        if (typeSetting.getOption().getTranslate() == TranslateText.ACCUM) {
            if (group != null) {
                group = null
                loaded = false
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
                            Sound.Companion.play("shindo/audio/error.wav", false)
                        } catch (ignored: Exception) {
                        }
                    }
                }
            }
        }
    }

    override fun onEnable() {
        group = null
        super.onEnable()
    }
}
