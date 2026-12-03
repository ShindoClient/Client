package com.shindoclient.gui.modmenu

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.easing.EaseBackIn
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.events.impl.EventRenderNotification
import com.shindoclient.ext.drawCenteredText
import com.shindoclient.ext.drawText
import com.shindoclient.ext.setAnimation
import com.shindoclient.gui.GuiEditHUD
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.gui.modmenu.category.impl.*
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.management.nanovg.font.Shinconic
import com.shindoclient.ui.comp.impl.field.CompSearchBox
import com.shindoclient.utils.MathUtils.isInRange
import com.shindoclient.utils.buffer.ScreenAnimation
import com.shindoclient.utils.file.FileUtils
import com.shindoclient.utils.mouse.MouseUtils.isInside
import com.shindoclient.utils.mouse.Scroll
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.ScaledResolution
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.io.IOException
import java.util.Objects
import kotlin.math.min


class GuiModMenu : GuiScreen {

    lateinit var sr: ScaledResolution
    private var introAnimation: Animation? = null
    private var x = 0
    private var y: Int = 0
    private var width: Int = 0
    private var height: Int = 0

    private val categories = ArrayList<Category>()
    private var currentCategory: Category? = null

    private val moveAnimation = SimpleAnimation()

    private val screenAnimation = ScreenAnimation()

    private val scroll = Scroll()

    private var toEditHUD: Boolean = false
    private var canClose: Boolean = false

    private val searchBox = CompSearchBox()

    constructor() {
        categories.add(HomeCategory(this))
        categories.add(ModuleCategory(this))
        categories.add(CosmeticsCategory(this))
        categories.add(GamesCategory(this))
        categories.add(ProfileCategory(this))
        categories.add(ScreenshotCategory(this))
        categories.add(SettingCategory(this))

        currentCategory = getCategoryByClass(HomeCategory::class.java)
    }

    override fun initGui() {
        sr = ScaledResolution(mc)

        val addX = 225
        val addY = 140

        x = (sr.scaledWidth / 2) - addX
        y = (sr.scaledHeight / 2) - addY
        width = addX * 2
        height = addY * 2

        introAnimation = EaseBackIn(320, 1.0, 2.0f)
        introAnimation!!.setDirection(Direction.FORWARDS)

        for (c in categories) {
            c.initGui()
        }

        scroll.resetAll()
        toEditHUD = false
        canClose = true
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()
        Blur.drawScreen(nvg, sr, introAnimation!!.valueFloat * 5)
        screenAnimation.wrap(Runnable {
            nvg.drawShadow(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 12f)
        }, 2 - introAnimation!!.valueFloat, min(introAnimation!!.valueFloat, 1f))

        screenAnimation.wrap(Runnable { drawNanoVG(mouseX, mouseY, partialTicks) }, this.getX().toFloat(), this.getY().toFloat(), this.getWidth()
            .toFloat(), this.getHeight().toFloat(), 2 - introAnimation!!.valueFloat, min(introAnimation!!.valueFloat, 1f), true)

        EventRenderNotification().call()

        super.drawScreen(mouseX, mouseY, partialTicks)
    }

    private fun drawNanoVG(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()
        val currentColor = colorManager.getCurrentColor()

        if (introAnimation!!.isDone(Direction.BACKWARDS)) {
            mc.displayGuiScreen(if (toEditHUD) GuiEditHUD(true) else null)
        }
        nvg.drawRoundedRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 12f, palette.getBackgroundColor(ColorType.NORMAL))

        if (InternalSettingsMod.getInstance().getBlurSetting().isToggled()) {
            Blur.drawBlur(Runnable { nvg.drawRoundedRectVarying(x.toFloat(), y.toFloat(), 32f, height.toFloat(), 12f, 0f, 12f, 0f, palette.getBackgroundColor(ColorType.DARK)) })
            val colsidebar = palette.getBackgroundColor(ColorType.DARK)
            nvg.drawRoundedRectVarying(x.toFloat(), y.toFloat(), 32f, height.toFloat(), 12f, 0f, 12f, 0f, Color(colsidebar.red, colsidebar.green, colsidebar.blue, 210))
        } else {
            nvg.drawRoundedRectVarying(x.toFloat(), y.toFloat(), 32f, height.toFloat(), 12f, 0f, 12f, 0f, palette.getBackgroundColor(ColorType.DARK))
        }

        nvg.drawGradientRoundedRect((x + 5).toFloat(), (y + 7).toFloat(), 22f, 22f, 11f, currentColor.getColor1(), currentColor.getColor2())
        nvg.drawText(Shinconic.SHINDO, x + 8f, y + 10f, Color.WHITE, 16f, Fonts.SHINCONIC)
        currentCategory?.let { category ->
            if (category.isShowTitle()) {
                nvg.save()
                nvg.translate(category.getTextAnimation().value * 15, 0f)
                nvg.drawText(category.getName(), x + 32, y + 10, palette.getFontColor(ColorType.DARK, (category.getTextAnimation().value * 255).toInt()), 15, Fonts.SEMIBOLD)
                nvg.restore()
            }
        }


        var offsetY = 0

        moveAnimation.setAnimation((categories.indexOf(currentCategory) * 30).toFloat(), 18.0)

        nvg.save()

        nvg.drawGradientRoundedRect(x + 5.5f, y + 38.5f + moveAnimation.value, 21f, 21f, 5f, currentColor.getColor1(), currentColor.getColor2())

        for (c in categories) {
            val textColor: Color = c.getTextColorAnimation()
                .getColor(if (isInRange(moveAnimation.value, (offsetY - 8).toFloat(), (offsetY + 8).toFloat())) Color.WHITE else palette.getFontColor(ColorType.NORMAL), 18)

            c.getTextAnimation().setAnimation(if (c == currentCategory) 1.0f else 0.0f, 14)

            nvg.drawText(c.getIcon(), x + 9f, y + 42 + offsetY, textColor, 14, Fonts.LUCIDE)

            offsetY += 30
        }

        nvg.restore()

        nvg.drawGradientRoundedRect(x + 5.5f, (y + height - 30).toFloat(), 21f, 21f, 6f, currentColor.getColor1(), currentColor.getColor2())
        nvg.drawText(Lucide.LAYOUT, x + 9, y + height - 26.5f, Color.WHITE, 14, Fonts.LUCIDE)

        for (c in categories) {
            c.getCategoryAnimation().setAnimation(if (c == currentCategory) 1.0f else 0.0f, 16)

            if (c == currentCategory) {
                nvg.save()

                if (!c.isInitialized()) {
                    c.setInitialized(true)
                    c.initCategory()
                    searchBox.setText("")
                    c.setCanClose(true)
                }

                if (c.isShowSearchBox()) {
                    searchBox.setPosition((x + width - 175).toFloat(), y + 6.5f, 160f, 18f)
                    searchBox.draw(mouseX, mouseY, partialTicks)
                }
                val yOff = if (currentCategory!!.isShowTitle()) 31 else 0
                if (Objects.equals(currentCategory!!.getNameKey(), TranslateText.COSMETICS.getKey())) {
                    val folderButtonX = (x + width - 198).toFloat()
                    val folderButtonY = y + 6.5f
                    nvg.drawRoundedRect(folderButtonX, folderButtonY, 18f, 18f, 6f, palette.getBackgroundColor(ColorType.DARK))
                    nvg.drawCenteredText(Lucide.FOLDER, folderButtonX + 9f, folderButtonY + 13.5f - (nvg.getTextHeight(Lucide.FOLDER, 9f, Fonts.LUCIDE) / 2), palette.getFontColor(ColorType.NORMAL), 9, Fonts.LUCIDE)
                }
                nvg.scissor((x + 32).toFloat(), (y + yOff).toFloat(), (width - 32).toFloat(), (height - yOff).toFloat())
                nvg.translate(0f, 50 - (c.getCategoryAnimation().value * 50))

                c.drawScreen(mouseX, mouseY, partialTicks)

                nvg.restore()
            } else if (c.isInitialized()) {
                c.setInitialized(false)
            }
        }

        if (isInside(mouseX, mouseY, (x + 32).toDouble(), (y + 31).toDouble(), (width - 32).toDouble(), (height - 31).toDouble())) {
            scroll.onScroll()
        }

        scroll.onAnimation()

        if (currentCategory!!.isShowSearchBox() && Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) && Keyboard.isKeyDown(Keyboard.KEY_F)) {
            currentCategory!!.getSearchBox().setFocused(true)
        }
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        var offsetY = 0

        // exit gui if not clicked in the gui area
        if (!isInside(mouseX, mouseY, (x - 5).toDouble(), (y - 5).toDouble(), (width + 10).toDouble(), (height + 10).toDouble()) && mouseButton == 0 && canClose) {
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }

        for (c in categories) {
            if (isInside(mouseX, mouseY, (x + 5.5f).toDouble(), (y + 38.5f + offsetY).toDouble(), 21.0, 21.0) && mouseButton == 0) {
                currentCategory = c
            }

            offsetY += 30
        }

        if (isInside(mouseX, mouseY, (x + 5.5f).toDouble(), (y + height - 30).toDouble(), 21.0, 21.0) && mouseButton == 0) {
            toEditHUD = true
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }

        currentCategory!!.mouseClicked(mouseX, mouseY, mouseButton)
        searchBox.mouseClicked(mouseX, mouseY, mouseButton)

        if (Objects.equals(currentCategory!!.getNameKey(), TranslateText.COSMETICS.getKey())) {
            val folderButtonX = (x + width - 198).toFloat()
            val folderButtonY = y + 6.5f
            if (isInside(mouseX, mouseY, folderButtonX.toDouble(), folderButtonY.toDouble(), 18.0, 18.0)) {
                FileUtils.openFolderAtPath(getInstance().getFileManager().getCustomCapeDir())
            }
        }

        try {
            super.mouseClicked(mouseX, mouseY, mouseButton)
        } catch (e: IOException) {
        }
    }

    public override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        currentCategory!!.mouseReleased(mouseX, mouseY, mouseButton)
    }

    public override fun keyTyped(typedChar: Char, keyCode: Int) {
        currentCategory!!.keyTyped(typedChar, keyCode)
        searchBox.keyTyped(typedChar, keyCode)

        if (currentCategory!!.isShowSearchBox() && canClose) {
            if (Keyboard.isKeyDown(Keyboard.KEY_ESCAPE)) {
                if (searchBox.getText().isNotEmpty()) {
                    searchBox.setText("")
                    searchBox.setFocused(false)
                    return
                }

                if (searchBox.isFocused()) {
                    searchBox.setFocused(false)
                    return
                }
            }
        }

        if (keyCode == Keyboard.KEY_ESCAPE && canClose) {
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }
    }

    override fun doesGuiPauseGame(): Boolean {
        return false
    }

    override fun onGuiClosed() {
        getInstance().getProfileManager().save()
    }

    fun getX(): Int {
        return x
    }

    fun getY(): Int {
        return y
    }

    fun getWidth(): Int {
        return width
    }

    fun getHeight(): Int {
        return height
    }

    fun getCategories(): ArrayList<Category> {
        return categories
    }

    fun getCategoryByClass(clazz: Class<*>?): Category? {
        for (c in categories) {
            if (c.javaClass == clazz) {
                return c
            }
        }

        return null
    }

    fun getScroll(): Scroll {
        return scroll
    }

    fun getSearchBox(): CompSearchBox {
        return searchBox
    }

    fun isCanClose(): Boolean {
        return canClose
    }

    fun setCanClose(canClose: Boolean) {
        this.canClose = canClose
    }
}
