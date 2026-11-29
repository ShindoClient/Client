package com.shindoclient.gui.gamemenus

import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.ColorUtils
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import com.shindoclient.management.mods.impl.InternalSettingsMod
import eu.shoroa.contrib.render.Blur
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.gui.gamemenus.views.SplashFade
import com.shindoclient.management.nanovg.font.Font
import java.awt.Color
import java.util.ArrayList

class MenuBar {
    private val outgoingButtons: MutableList<ViewMenuButton> = ArrayList<ViewMenuButton>()
    private var outgoingTitle: String? = null

    private var outgoingAnim: Animation? = null
    private var incomingAnim: Animation? = null

    fun onViewChange(oldView: GlideScreen?, newView: GlideScreen?) {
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

    fun draw(sr: ScaledResolution, nvg: NanoVGManager, mouseX: Int, mouseY: Int, currentView: GlideScreen?) {
        if (currentView == null || currentView is SplashFade) {
            return
        }

        if (InternalSettingsMod.Companion.getInstance().getBlurSetting().isToggled()) {
            Blur.render(2f)
            Blur.drawBlurRect(0f, 0f, sr.getScaledWidth().toFloat(), 36f)
            nvg.drawRect(0f, 0f, sr.getScaledWidth().toFloat(), 36f, 0x05000000)
        } else {
            nvg.drawRect(0f, 0f, sr.getScaledWidth().toFloat(), 36f, 0x22000000)
        }

        nvg.drawTextWithShadow(Icons.GLIDE, 10f, TOP_BAR_Y - 2f, -0x20000001, 5f, 18f, Fonts.ICON_FILLED)

        drawTitles(nvg, currentView)
        drawButtons(sr, nvg, mouseX, mouseY, currentView)
    }

    private fun drawTitles(nvg: NanoVGManager, currentView: GlideScreen) {
        val baseTitleColor = Color(255, 255, 255, 223)

        if (outgoingAnim != null && outgoingTitle != null && !outgoingTitle!!.isEmpty()) {
            val progress = outgoingAnim!!.getValueFloat()
            val alpha = 1.0f - progress
            val blur: Float = progress * MAX_FONT_BLUR

            if (alpha > 0.01f) {
                if (blur > 0.05f) nvg.fontBlur(blur)
                val titleColor = ColorUtils.applyAlpha(baseTitleColor, alpha)
                drawText(nvg, outgoingTitle, 32f, TOP_BAR_Y + 1, titleColor.getRGB(), blur, 5f, 15f, Fonts.MEDIUM)
                nvg.fontBlur(0f)
            }

            if (outgoingAnim!!.isDone()) {
                outgoingTitle = null
            }
        }

        val currentTitle = currentView.getMenuName()
        if (currentTitle != null && !currentTitle.isEmpty()) {
            val progress = if (incomingAnim != null) incomingAnim!!.getValueFloat() else 1.0f
            val blur: Float = (1.0f - progress) * MAX_FONT_BLUR

            val titleColor = ColorUtils.applyAlpha(baseTitleColor, progress)
            drawText(nvg, currentTitle, 32f, TOP_BAR_Y + 1, titleColor.getRGB(), blur, 5f, 15f, Fonts.MEDIUM)
        }
    }

    private fun drawButtons(sr: ScaledResolution, nvg: NanoVGManager, mouseX: Int, mouseY: Int, currentView: GlideScreen) {
        if (outgoingAnim != null && !outgoingButtons.isEmpty()) {
            val progress = outgoingAnim!!.getValueFloat()
            val alpha = 1.0f - progress
            val blur: Float = progress * MAX_FONT_BLUR

            if (alpha > 0.01f) {
                renderButtonSet(outgoingButtons, mouseX, mouseY, sr, nvg, alpha, blur, false)
            }

            if (outgoingAnim!!.isDone()) {
                outgoingButtons.clear()
                outgoingAnim = null
            }
        }

        val actions = currentView.getMenuActions()
        if (!actions.isEmpty()) {
            val progress = if (incomingAnim != null) incomingAnim!!.getValueFloat() else 1.0f
            val blur: Float = (1.0f - progress) * MAX_FONT_BLUR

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
        var xOffset: Float = sr.getScaledWidth() - BUTTON_SPACING

        for (action in buttons) { // remember to add back checks for first login && !instance.isFirstLogin() at milestone 4 for OBE
            val hovered = allowHover && action.isHovered(mouseX, mouseY, xOffset, TOP_BAR_Y, BUTTON_SIZE)
            val baseColor = if (hovered) action.getHoverColor() else action.getDefaultColor()
            val drawColor = ColorUtils.applyAlpha(baseColor, alpha)

            drawText(nvg, action.getIcon(), xOffset, TOP_BAR_Y, drawColor.getRGB(), blur, 5f, 15f, Fonts.ICON_OUTLINE)

            xOffset -= BUTTON_SPACING
        }
    }

    fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int, sr: ScaledResolution, currentView: GlideScreen?): Boolean {
        if (mouseButton != 0 || currentView == null || currentView is SplashFade) {
            return false
        }

        var xOffset: Float = sr.getScaledWidth() - BUTTON_SPACING

        for (action in currentView.getMenuActions()) { // remember to add back checks for first login && !instance.isFirstLogin() at milestone 4 for OBE
            if (action.isHovered(mouseX, mouseY, xOffset, TOP_BAR_Y, BUTTON_SIZE)) {
                action.execute()
                return true
            }

            xOffset -= BUTTON_SPACING
        }
        return false
    }

    fun drawText(nvg: NanoVGManager, text: String?, x: Float, y: Float, color: Int, blurRadius: Float, shadowRadius: Float, size: Float, font: Font) {
        val shadowColor = (((((color shr 24) and 0xFF) * 0x62) / 255) shl 24)

        nvg.fontBlur(shadowRadius)
        nvg.drawText(text, x, y, shadowColor, size, font)

        nvg.fontBlur(blurRadius)
        nvg.drawText(text, x, y, color, size, font)

        nvg.fontBlur(0f)
    }

    companion object {
        private const val ANIMATION_DURATION = 500 // ms
        private const val MAX_FONT_BLUR = 12.0f
        private const val BUTTON_SIZE = 20f
        private const val BUTTON_SPACING = 25f
        private const val TOP_BAR_Y = 10f
    }
}