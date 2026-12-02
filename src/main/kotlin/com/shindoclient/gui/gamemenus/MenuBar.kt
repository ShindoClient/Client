package com.shindoclient.gui.gamemenus

import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.gui.gamemenus.views.SplashFade
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Font
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Shinconic
import com.shindoclient.utils.ColorUtils.applyAlpha
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.gui.ScaledResolution
import java.awt.Color


class MenuBar {
    private val ANIMATION_DURATION = 500 // ms
    private val MAX_FONT_BLUR = 12.0f
    private val BUTTON_SIZE = 20f
    private val BUTTON_SPACING = 25f
    private val TOP_BAR_Y = 10f

    private val outgoingButtons: MutableList<ViewMenuButton> = ArrayList<ViewMenuButton>()
    private var outgoingTitle: String? = null

    private var outgoingAnim: Animation? = null
    private var incomingAnim: Animation? = null

    fun onViewChange(oldView: ShindoScreen?, newView: ShindoScreen?) {
        if (oldView != null) {
            outgoingButtons.clear()
            outgoingButtons.addAll(oldView.getMenuActions())
            outgoingTitle = oldView.getMenuName()
            outgoingAnim = DecelerateAnimation(ANIMATION_DURATION, 1.0)
        }

        if (newView != null) {
            incomingAnim = DecelerateAnimation(ANIMATION_DURATION, 1.0)
        }
    }

    fun draw(sr: ScaledResolution, nvg: NanoVGManager, mouseX: Int, mouseY: Int, currentView: ShindoScreen?) {
        if (currentView == null || currentView is SplashFade) {
            return
        }

        if (InternalSettingsMod.getInstance().getBlurSetting().isToggled()) {
            Blur.render(2f)
            Blur.drawBlurRect(0f, 0f, sr.scaledWidth.toFloat(), 36f)
            nvg.drawRect(0f, 0f, sr.scaledWidth.toFloat(), 36f, 0x05000000)
        } else {
            nvg.drawRect(0f, 0f, sr.scaledWidth.toFloat(), 36f, 0x22000000)
        }

        nvg.drawTextWithShadow(Shinconic.SHINDO, 10f, TOP_BAR_Y - 2f, -0x20000001, 5f, 18f, Fonts.SHINCONIC)

        drawTitles(nvg, currentView)
        drawButtons(sr, nvg, mouseX, mouseY, currentView)
    }

    private fun drawTitles(nvg: NanoVGManager, currentView: ShindoScreen) {
        val baseTitleColor = Color(255, 255, 255, 223)

        outgoingAnim?.let { anim ->
            if (outgoingTitle != null && outgoingTitle!!.isNotEmpty()) {
                val progress = anim.valueFloat
                val alpha = 1.0f - progress
                val blur = progress * MAX_FONT_BLUR

                if (alpha > 0.01f) {
                    if (blur > 0.05f) nvg.fontBlur(blur)
                    val titleColor = applyAlpha(baseTitleColor, alpha)
                    drawText(nvg, outgoingTitle, 32f, TOP_BAR_Y + 1, titleColor.rgb, blur, 5f, 15f, Fonts.MEDIUM)
                    nvg.fontBlur(0f)
                }

                if (anim.isDone) {
                    outgoingTitle = null
                }
            }
        }

        val currentTitle = currentView.getMenuName()
        if (currentTitle != null && currentTitle.isNotEmpty()) {
            val progress = incomingAnim?.valueFloat ?: 1.0f

            val blur = (1.0f - progress) * MAX_FONT_BLUR

            val titleColor = applyAlpha(baseTitleColor, progress)
            drawText(nvg, currentTitle, 32f, TOP_BAR_Y + 1, titleColor.rgb, blur, 5f, 15f, Fonts.MEDIUM)
        }
    }

    private fun drawButtons(sr: ScaledResolution, nvg: NanoVGManager, mouseX: Int, mouseY: Int, currentView: ShindoScreen) {
        if (outgoingAnim != null && outgoingButtons.isNotEmpty()) {
            val progress = outgoingAnim!!.valueFloat
            val alpha = 1.0f - progress
            val blur = progress * MAX_FONT_BLUR

            if (alpha > 0.01f) {
                renderButtonSet(outgoingButtons, mouseX, mouseY, sr, nvg, alpha, blur, false)
            }

            if (outgoingAnim!!.isDone) {
                outgoingButtons.clear()
                outgoingAnim = null
            }
        }

        val actions = currentView.getMenuActions()
        if (actions.isNotEmpty()) {
            val progress = incomingAnim?.valueFloat ?: 1.0f
            val blur = (1.0f - progress) * MAX_FONT_BLUR

            renderButtonSet(actions, mouseX, mouseY, sr, nvg, progress, blur, true)
        }
    }

    private fun renderButtonSet(
        buttons: MutableList<ViewMenuButton>,
        mouseX: Int,
        mouseY: Int,
        sr: ScaledResolution,
        nvg: NanoVGManager,
        alpha: Float,
        blur: Float,
        allowHover: Boolean
    ) {
        var xOffset = sr.scaledWidth - BUTTON_SPACING

        for (action in buttons) { // remember to add back checks for first login && !instance.isFirstLogin() at milestone 4 for OBE
            val hovered = allowHover && action.isHovered(mouseX, mouseY, xOffset, TOP_BAR_Y, BUTTON_SIZE)
            val baseColor = if (hovered) action.getHoverColor() else action.getDefaultColor()
            val drawColor = applyAlpha(baseColor, alpha)

            drawText(nvg, action.getIcon(), xOffset, TOP_BAR_Y, drawColor.rgb, blur, 5f, 15f, Fonts.LUCIDE)

            xOffset -= BUTTON_SPACING
        }
    }

    fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int, sr: ScaledResolution, currentView: ShindoScreen?): Boolean {
        if (mouseButton != 0 || currentView == null || currentView is SplashFade) {
            return false
        }

        var xOffset = sr.scaledWidth - BUTTON_SPACING

        for (action in currentView.getMenuActions()) { // remember to add back checks for first login && !instance.isFirstLogin() at milestone 4 for OBE
            if (action.isHovered(mouseX, mouseY, xOffset, TOP_BAR_Y, BUTTON_SIZE)) {
                action.execute()
                return true
            }

            xOffset -= BUTTON_SPACING
        }
        return false
    }

    fun drawText(nvg: NanoVGManager, text: String?, x: Float, y: Float, color: Int, blurRadius: Float, shadowRadius: Float, size: Float, font: Font?) {
        val shadowColor = (((((color shr 24) and 0xFF) * 0x62) / 255) shl 24)

        nvg.fontBlur(shadowRadius)
        nvg.drawText(text!!, x, y, shadowColor, size, font!!)

        nvg.fontBlur(blurRadius)
        nvg.drawText(text, x, y, color, size, font)

        nvg.fontBlur(0f)
    }
}