package com.shindoclient.gui.gamemenus.backgrounds.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground
import com.shindoclient.types.Rect
import com.shindoclient.types.Size
import org.lwjgl.input.Mouse

class CustomBackgroundRenderer : AbstractBackground() {
    private val backgroundParallaxAnimations = arrayOfNulls<SimpleAnimation>(2)

    private val screenRect = Rect()
    private val backgroundRect = Rect()
    private val backgroundSize = Size()

    override fun draw(sr: ScaledResolution, instance: Shindo, nvg: NanoVGManager, partialTicks: Float) {
        val currentBackground = instance.getProfileManager().getBackgroundManager().getCurrentBackground()

        //      nvg.setupAndDraw(() -> nvg.drawImage(bg.getImage(), -21 + backgroundParallaxAnimations[0].getValue() / 90, backgroundParallaxAnimations[1].getValue() * -1 / 90, sr.getScaledWidth() + 21, sr.getScaledHeight() + 20));
        val bg = currentBackground as CustomBackground

        nvg.setupAndDraw(Runnable {
            screenRect.set(-21 + backgroundParallaxAnimations[0]!!.getValue() / 90, backgroundParallaxAnimations[1]!!.getValue() * -1 / 90, (sr.getScaledWidth() + 21).toFloat(), (sr.getScaledHeight() + 20).toFloat())
            if (nvg.getAssetManager().loadImage(nvg.getContext(), bg.getImage())) {
                nvg.imageSize(nvg.getAssetManager().getImage(bg.getImage()), backgroundSize)
                Rect.Companion.cover(backgroundSize, screenRect, backgroundRect)
                nvg.drawImage(bg.getImage(), backgroundRect)
            }
        })
    }

    override fun init() {
        for (i in backgroundParallaxAnimations.indices) {
            backgroundParallaxAnimations[i] = SimpleAnimation()
        }
    }

    override fun update(width: Float, height: Float) {
        backgroundParallaxAnimations[0]!!.setAnimation(Mouse.getX().toFloat(), 16.0)
        backgroundParallaxAnimations[1]!!.setAnimation(Mouse.getY().toFloat(), 16.0)
    }
}
