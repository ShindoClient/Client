package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.other.SmoothStepAnimation
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.ext.drawText
import com.shindoclient.ext.setAnimation
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.Setting
import com.shindoclient.management.mods.settings.impl.*
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.ui.comp.Comp
import com.shindoclient.ui.comp.impl.*
import com.shindoclient.ui.comp.impl.field.CompModTextBox
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.MathUtils.isOdd
import com.shindoclient.utils.SearchUtils.isSimillar
import com.shindoclient.utils.mouse.MouseUtils.isInside
import com.shindoclient.utils.mouse.Scroll
import org.lwjgl.input.Keyboard
import java.awt.Color
import kotlin.math.max


class ModuleCategory(parent: GuiModMenu) : Category(parent, TranslateText.MODULE, Lucide.ARCHIVE, true, true) {
    private var currentCategory: ModCategory? = null

    private val settingScroll = Scroll()
    private var openSetting: Boolean = false
    private lateinit var settingAnimation: Animation
    private var currentMod: Mod? = null

    @JvmField var noColour: Color = Color(0, 0, 0, 0)

    private val comps = ArrayList<ModuleSetting>()

    override fun initGui() {
        currentCategory = ModCategory.ALL
        openSetting = false
        settingAnimation = SmoothStepAnimation(260, 1.0)
        settingAnimation.value = 1.0
    }

    override fun initCategory() {
        scroll.resetAll()
        openSetting = false
        settingAnimation = SmoothStepAnimation(260, 1.0)
        settingAnimation.value = 1.0
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()
        val modManager = instance.getModManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()
        val accentColor = colorManager.getCurrentColor()

        var offsetX = 0
        var offsetY = 13f
        var index = 1
        val scrollValue = scroll.getValue()

        settingAnimation.setDirection(if (openSetting) Direction.BACKWARDS else Direction.FORWARDS)

        if (settingAnimation.isDone(Direction.FORWARDS)) {
            this.setCanClose(true)
            currentMod = null
        }

        nvg.save()
        nvg.translate(-(600 - (settingAnimation.getValue() * 600)).toFloat(), 0f)


        //Draw mod scene
        nvg.save()
        nvg.translate(0f, scrollValue)

        ModCategory.entries.forEach { c ->
            val textWidth = nvg.getTextWidth(c.getName(), 9f, Fonts.MEDIUM)
            val isCurrentCategory = c == currentCategory

            c.getBackgroundAnimation().setAnimation(if (isCurrentCategory) 1.0f else 0.0f, 16.0)

            val defaultColor = palette.getBackgroundColor(ColorType.DARK)
            val color1 = applyAlpha(accentColor.getColor1(), (c.getBackgroundAnimation().value * 255).toInt())
            val color2 = applyAlpha(accentColor.getColor2(), (c.getBackgroundAnimation().value * 255).toInt())
            val textColor = c.getTextColorAnimation().getColor(if (isCurrentCategory) Color.WHITE else palette.getFontColor(ColorType.DARK), 20)

            nvg.drawRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, defaultColor)
            nvg.drawGradientRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, color1, color2)

            nvg.drawText(c.getName(), this.getX() + 15 + offsetX + ((textWidth + 20) - textWidth) / 2, this.getY() + offsetY + 1.5f, textColor, 9f, Fonts.MEDIUM)

            offsetX = (offsetX + (textWidth + 28)).toInt()
        }

        offsetY += 23

        for (m in modManager.getMods()) {
            if (filterMod(m)) {
                continue
            }

            if (offsetY + scrollValue + 45 > 0 && offsetY + scrollValue < this.getHeight()) {
                nvg.drawRoundedRect((this.getX() + 15).toFloat(), this.getY() + offsetY, (this.getWidth() - 30).toFloat(), 40f, 8f, palette.getBackgroundColor(ColorType.DARK))
                nvg.drawRoundedRect((this.getX() + 21).toFloat(), this.getY() + offsetY + 6, 28f, 28f, 6f, palette.getBackgroundColor(ColorType.NORMAL))
                if (m.isRestricted()) {
                    nvg.drawText(m.getName(), this.getX() + 56, this.getY() + offsetY + 9f, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM)
                    nvg.drawText(m.getDescription(), this.getX() + 56 + (nvg.getTextWidth(m.getName(), 13f, Fonts.MEDIUM)) + 5, this.getY() + offsetY + 12, palette.getFontColor(ColorType.NORMAL), 9, Fonts.REGULAR)
                    nvg.drawText(Lucide.INFO, this.getX() + 56, this.getY() + offsetY + 23, Color(255, 145, 0), 9, Fonts.LUCIDE)
                    nvg.drawText("This mod may be restricted on some servers", this.getX() + 57 + (nvg.getTextWidth(Lucide.INFO, 9f, Fonts.LUCIDE)), this.getY() + offsetY + 24, Color(255, 145, 0), 9f, Fonts.REGULAR)
                } else {
                    nvg.drawText(m.getName(), this.getX() + 56, this.getY() + offsetY + 15f, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM)
                    nvg.drawText(m.getDescription(), this.getX() + 56 + (nvg.getTextWidth(m.getName(), 13f, Fonts.MEDIUM)) + 5, this.getY() + offsetY + 17, palette.getFontColor(ColorType.NORMAL), 9, Fonts.REGULAR)
                }

                m.getAnimation().setAnimation(if (m.isToggled()) 1.0f else 0.0f, 16)

                nvg.save()
                nvg.scale((this.getX() + 21).toFloat(), this.getY() + offsetY + 6, 28f, 28f, m.getAnimation().value)

                nvg.drawGradientRoundedRect((this.getX() + 21).toFloat(), this.getY() + offsetY + 6, 28f, 28f, 6f, applyAlpha(accentColor.getColor1(), (m.getAnimation()
                    .value * 255).toInt()), applyAlpha(accentColor.getColor2(), (m.getAnimation().value * 255).toInt()))

                nvg.restore()

                if (modManager.getSettingsByMod(m) != null) {
                    nvg.drawText(Lucide.SETTINGS, this.getX() + this.getWidth() - 39, this.getY() + offsetY + 13.5f, palette.getFontColor(ColorType.NORMAL), 13, Fonts.LUCIDE)
                }
            }

            index++
            offsetY += 50f
        }

        nvg.restore()
        nvg.drawVerticalGradientRect((getX() + 15).toFloat(), this.getY()
            .toFloat(), (getWidth() - 30).toFloat(), 12f, palette.getBackgroundColor(ColorType.NORMAL), noColour) //top
        nvg.drawVerticalGradientRect((getX() + 15).toFloat(), (this.getY() + this.getHeight() - 12).toFloat(), (getWidth() - 30).toFloat(), 12f, noColour, palette.getBackgroundColor(ColorType.NORMAL)) // bottom
        nvg.restore()


        //Draw mod setting scene
        nvg.save()
        nvg.translate((settingAnimation.getValue() * 600).toFloat(), 0f)

        if (currentMod != null) {
            var setIndex = 0

            if (isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight().toDouble())) {
                settingScroll.onScroll()
                settingScroll.onAnimation()
            }

            offsetY = 15f
            offsetX = 0

            nvg.save()

            nvg.drawRoundedRect((this.getX() + 15).toFloat(), this.getY() + offsetY, (this.getWidth() - 30).toFloat(), (this.getHeight() - 30).toFloat(), 10f, palette.getBackgroundColor(ColorType.DARK))
            nvg.drawText(Lucide.CHEVRON_LEFT, this.getX() + 25, this.getY() + offsetY + 8, palette.getFontColor(ColorType.DARK), 13, Fonts.LUCIDE)
            nvg.drawText(currentMod!!.getName(), this.getX() + 42, this.getY() + offsetY + 9, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM)
            nvg.drawText(Lucide.REFRESH_CW, this.getX() + this.getWidth() - 39, this.getY() + offsetY + 7.5f, palette.getFontColor(ColorType.DARK), 13, Fonts.LUCIDE)

            offsetY = 44f

            nvg.scissor((this.getX() + 15).toFloat(), this.getY() + offsetY, (this.getWidth() - 30).toFloat(), (this.getHeight() - 59).toFloat())
            nvg.translate(0f, settingScroll.getValue())

            comps.forEach {  s ->
                s.openAnimation.setAnimation(s.openY, 16.0)

                nvg.drawText(s.setting.getName(), this.getX() + offsetX + 26, this.getY() + offsetY + 15f + s.openAnimation.value, palette.getFontColor(ColorType.DARK), 10, Fonts.MEDIUM)

                when (val c = s.comp) {
                    is CompToggleButton -> {
                        c.setX((this.getX() + offsetX + 168).toFloat())
                        c.setY(this.getY() + offsetY + 12 + s.openAnimation.value)
                        c.setScale(0.85f)
                    }

                    is CompSlider -> {
                        c.setX((this.getX() + offsetX + 122).toFloat())
                        c.setY(this.getY() + offsetY + 17 + s.openAnimation.value)
                        c.setWidth(75.0)
                    }

                    is CompComboBox -> {
                        c.setX((this.getX() + offsetX + 122).toFloat())
                        c.setY(this.getY() + offsetY + 11 + s.openAnimation.value)
                    }

                    is CompKeybind -> {
                        c.setX((this.getX() + offsetX + 122).toFloat())
                        c.setY(this.getY() + offsetY + 11 + s.openAnimation.value)
                    }

                    is CompModTextBox -> {
                        c.setX((this.getX() + offsetX + 122).toFloat())
                        c.setY(this.getY() + offsetY + 11 + s.openAnimation.value)
                        c.setWidth(75f)
                        c.setHeight(16f)
                    }

                    is CompColorPicker -> {
                        c.setX((this.getX() + offsetX + 98).toFloat())
                        c.setY(this.getY() + offsetY + 12.5f + s.openAnimation.value)
                        c.setScale(0.8f)
                    }

                    is CompImageSelect -> {
                        c.setX((this.getX() + offsetX + 181).toFloat())
                        c.setY(this.getY() + offsetY + 11 + s.openAnimation.value)
                    }

                    is CompSoundSelect -> {
                        c.setX((this.getX() + offsetX + 181).toFloat())
                        c.setY(this.getY() + offsetY + 11 + s.openAnimation.value)
                    }
                }

                s.comp.draw(mouseX, (mouseY - settingScroll.getValue()).toInt(), partialTicks)

                offsetX += 194
                setIndex++

                if (setIndex % 2 == 0) {
                    offsetY += 29f
                    offsetX = 0
                }
            }

            nvg.restore()

            settingScroll.setMaxScroll(this.getModuleSettingHeight().toFloat())
        }

        nvg.restore()

        scroll.setMaxScroll((index - (if (index > 5) 5.18f else index.toFloat())) * 50)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()
        val modManager = instance.getModManager()

        var offsetX = 0
        var offsetY = 13 + scroll.getValue()

        if (!openSetting) {
            for (c in ModCategory.entries) {
                val textWidth = nvg.getTextWidth(c.getName(), 9f, Fonts.MEDIUM)

                if (isInside(mouseX, mouseY, (this.getX() + 15 + offsetX).toDouble(), (this.getY() + offsetY - 3).toDouble(), (textWidth + 20).toDouble(), 16.0) && mouseButton == 0) {
                    currentCategory = c
                    scroll.reset()
                }

                offsetX = (offsetX + (textWidth + 28)).toInt()
            }

            offsetY += 23

            for (m in modManager.getMods()) {
                if (filterMod(m)) {
                    continue
                }

                if (isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight()
                        .toDouble()) && mouseButton == 0
                ) {
                    if (isInside(mouseX, mouseY, (this.getX() + 15).toDouble(), (this.getY() + offsetY).toDouble(), (this.getWidth() - 60).toDouble(), 40.0)) {
                        m.toggle()
                    }

                    if (isInside(mouseX, mouseY, (this.getX() + this.getWidth() - 44).toDouble(), (this.getY() + offsetY + 9).toDouble(), 22.0, 22.0) && !openSetting) {
                        val settings: ArrayList<Setting>? = modManager.getSettingsByMod(m)
                        var setIndex = 0

                        offsetX = 0
                        offsetY = 44f

                        settings?.forEach { s ->
                            comps.clear()
                                when (s) {
                                    is BooleanSetting -> {

                                        val toggleButton = CompToggleButton(s)

                                        toggleButton.setX((this.getX() + offsetX + 168).toFloat())
                                        toggleButton.setY(this.getY() + offsetY + 8)
                                        toggleButton.setScale(0.85f)

                                        comps.add(ModuleSetting(s, toggleButton))
                                    }

                                    is NumberSetting -> {
                                        val slider = CompSlider(s)

                                        slider.setX((this.getX() + offsetX + 122).toFloat())
                                        slider.setY(this.getY() + offsetY + 13)
                                        slider.setWidth(75.0)

                                        comps.add(ModuleSetting(s, slider))
                                    }

                                    is ComboSetting -> {
                                        val comboBox = CompComboBox(75f, s)

                                        comboBox.setX((this.getX() + offsetX + 122).toFloat())
                                        comboBox.setY(this.getY() + offsetY + 11)

                                        comps.add(ModuleSetting(s, comboBox))
                                    }

                                    is ImageSetting -> {
                                        val imageSelect = CompImageSelect(s)

                                        imageSelect.setX((this.getX() + offsetX + 181).toFloat())
                                        imageSelect.setY(this.getY() + offsetY + 11)

                                        comps.add(ModuleSetting(s, imageSelect))
                                    }

                                    is SoundSetting -> {
                                        val soundSelect = CompSoundSelect(s)

                                        soundSelect.setX((this.getX() + offsetX + 181).toFloat())
                                        soundSelect.setY(this.getY() + offsetY + 11)

                                        comps.add(ModuleSetting(s, soundSelect))
                                    }

                                    is KeybindSetting -> {
                                        val keybind = CompKeybind(75f, s)

                                        keybind.setX((this.getX() + offsetX + 122).toFloat())
                                        keybind.setY(this.getY() + offsetY + 7)

                                        comps.add(ModuleSetting(s, keybind))
                                    }

                                    is TextSetting -> {
                                        val textBox = CompModTextBox(s)

                                        textBox.setX((this.getX() + offsetX + 122).toFloat())
                                        textBox.setY(this.getY() + offsetY + 7)
                                        textBox.setWidth(75f)
                                        textBox.setHeight(16f)

                                        comps.add(ModuleSetting(s, textBox))
                                    }

                                    is ColorSetting -> {
                                        val picker = CompColorPicker(s)

                                        picker.setX((this.getX() + offsetX + 98).toFloat())
                                        picker.setY(this.getY() + offsetY + 8.5f)
                                        picker.setScale(0.8f)

                                        comps.add(ModuleSetting(s, picker))
                                    }
                                }

                                offsetX += 194
                                setIndex++

                                if (setIndex % 2 == 0) {
                                    offsetY += 29f
                                    offsetX = 0
                                }
                            }

                            settingScroll.resetAll()
                            currentMod = m
                            openSetting = true
                            this.setCanClose(false)
                        }
                }

                offsetY += 50f
            }
        }

        if (openSetting && settingAnimation.isDone(Direction.BACKWARDS)) {
            if (isInside(mouseX, mouseY, (this.getX() + 22).toDouble(), (this.getY() + 20).toDouble(), 18.0, 18.0) && mouseButton == 0) {
                openSetting = false
            }
            val x = getX() - 32
            val y = getY() - 31
            val width = getWidth() + 32
            val height = getHeight() + 31
            if (!isInside(mouseX, mouseY, (x - 5).toDouble(), (y - 5).toDouble(), (width + 10).toDouble(), (height + 10).toDouble()) && mouseButton == 0) {
                openSetting = false
            }

            for (s in comps) {
                if (isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight()
                        .toDouble()) && mouseButton == 0
                ) {
                    s.comp.mouseClicked(mouseX, (mouseY - settingScroll.getValue()).toInt(), mouseButton)

                    if (s.comp is CompColorPicker) {
                        val picker = s.comp
                        var openIndex = 1

                        if (!picker.isInsideOpen(mouseX, (mouseY - settingScroll.getValue()).toInt())) {
                            continue
                        }

                        for (i in comps.indices) {
                            if ((openIndex * 2) + (comps.indexOf(s)) < comps.size) {
                                val s2 = comps[(openIndex * 2) + (comps.indexOf(s))]
                                val add = if (picker.isShowAlpha()) 100 else 85

                                s2.openY += (if (picker.isOpen()) add else -add).toFloat()
                            }

                            openIndex++
                        }
                    }
                }
            }

            if (isInside(mouseX, mouseY, (this.getX() + this.getWidth() - 41).toDouble(), (this.getY() + 15 + 6f).toDouble(), 16.0, 16.0) && mouseButton == 0) {
                for (s in comps) {
                    s.setting.reset()
                }
            }
        }

        if (openSetting && mouseButton == 3 || mouseButton == 1) {
            openSetting = false
        }
    }

    override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        for (s in comps) {
            if (isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight()
                    .toDouble()) && mouseButton == 0
            ) {
                s.comp.mouseReleased(mouseX, mouseY, mouseButton)
            }
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        var binding = false

        for (s in comps) {
            if (s.comp is CompKeybind) {
                val keybind = s.comp

                if (keybind.isBinding()) {
                    binding = true
                }
            }

            s.comp.keyTyped(typedChar, keyCode)
        }

        if (binding) {
            return
        }

        if (openSetting && keyCode == Keyboard.KEY_ESCAPE) {
            openSetting = false
        }
        if (!openSetting) {
            scroll.onKey(keyCode)
            if (keyCode != 0xD0 && keyCode != 0xC8 && keyCode != Keyboard.KEY_ESCAPE) this.getSearchBox().setFocused(true)
        }
    }

    private fun filterMod(m: Mod): Boolean {
        if (m.isHide()) {
            return true
        }

        if (!m.getAllowed()) {
            return true
        }

        if (currentCategory != ModCategory.ALL && m.getCategory() != currentCategory) {
            return true
        }

        if (this.getSearchBox().getText().isNotEmpty() && !isSimillar(getInstance().getModManager().getWords(m), this.getSearchBox().getText())) {
            return true
        }

        return false
    }

    private fun getModuleSettingHeight(): Int {
        var oddOutput = 0
        var evenOutput = 0
        var oddTotal = 0
        var evenTotal = 0

        for (i in comps.indices) {
            if (isOdd(i + 1)) {
                oddOutput += 29
            } else {
                evenOutput += 29
            }

            val s = comps[i]
            if (s.comp is CompColorPicker) {
                val picker = s.comp
                if (picker.isOpen()) {
                    val add = if (picker.isShowAlpha()) 100 else 85
                    if (isOdd(i + 1)) {
                        oddTotal += add
                    } else {
                        evenTotal += add
                    }
                }
            }
        }

        val output = max(oddOutput, evenOutput) + max(oddTotal, evenTotal)

        return max(0, output - (this.getHeight() - 72))
    }

    internal class ModuleSetting {
        internal val openAnimation = SimpleAnimation()

        internal val setting: Setting
        internal val comp: Comp
        internal var openY: Float

        constructor(setting: Setting, comp: Comp) {
            this.setting = setting
            this.comp = comp
            this.openY = 0f
        }
    }
}
