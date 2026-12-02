package com.shindoclient.gui.gamemenus.backgrounds

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground
import com.shindoclient.management.profile.mainmenu.impl.PanoramaBackground
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground
import com.shindoclient.management.profile.mainmenu.impl.Background
import com.shindoclient.gui.gamemenus.backgrounds.impl.AbstractBackground
import com.shindoclient.gui.gamemenus.backgrounds.impl.PanoramaBackgroundRenderer
import com.shindoclient.gui.gamemenus.backgrounds.impl.DefaultBackgroundRenderer
import com.shindoclient.gui.gamemenus.backgrounds.impl.CustomBackgroundRenderer

class BackgroundsHandler {
    private var currentBackground: AbstractBackground? = null
    private var lastBackground: Background? = null

    init {
        selectBackground(Shindo.Companion.getInstance())
    }

    private fun selectBackground(instance: Shindo) {
        val background = instance.getProfileManager().getBackgroundManager().getCurrentBackground()

        when (background) {
            is DefaultBackground -> {
                currentBackground = DefaultBackgroundRenderer()
            }

            is CustomBackground -> {
                currentBackground = CustomBackgroundRenderer()
            }

            is PanoramaBackground -> {
                currentBackground = PanoramaBackgroundRenderer()
            }
        }

        currentBackground!!.init()

        this.lastBackground = background
    }

    fun update(width: Float, height: Float) {
        currentBackground!!.update(width, height)
    }

    fun draw(sr: ScaledResolution?, instance: Shindo, nvg: NanoVGManager?, partialTicks: Float) {
        val currentBg = instance.getProfileManager().getBackgroundManager().getCurrentBackground()

        if (currentBg !== lastBackground) {
            selectBackground(instance)
        }

        currentBackground!!.draw(sr, instance, nvg, partialTicks)
    }
}