package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.TextSetting
import com.shindoclient.ui.comp.Comp
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.mods.settings.impl.ImageSetting
import com.shindoclient.management.mods.settings.impl.SoundSetting
import com.shindoclient.animation.normal.Animation
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.ui.comp.impl.CompComboBox
import com.shindoclient.ui.comp.impl.CompToggleButton
import com.shindoclient.ui.comp.impl.CompSlider
import com.shindoclient.ui.comp.impl.CompKeybind
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.animation.normal.other.SmoothStepAnimation
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.ui.comp.impl.field.CompModTextBox
import com.shindoclient.ui.comp.impl.CompColorPicker
import com.shindoclient.ui.comp.impl.CompImageSelect
import com.shindoclient.ui.comp.impl.CompSoundSelect
import com.shindoclient.utils.SearchUtils
import com.shindoclient.animation.normal.Direction
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.utils.MathUtils
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.util.ArrayList
import kotlin.math.max

class ModuleCategory(parent: GuiModMenu) : Category(parent, TranslateText.MODULE, LegacyIcon.ARCHIVE, true, true) {
    private var currentCategory: ModCategory? = null

    private val settingScroll = Scroll()
    private var openSetting = false
    private var settingAnimation: Animation? = null
    private var currentMod: Mod? = null
    var noColour: Color = Color(0, 0, 0, 0)

    private val comps: ArrayList<ModuleSetting> = ArrayList<ModuleSetting>()

    override fun initGui() {
        currentCategory = ModCategory.ALL
        openSetting = false
        settingAnimation = SmoothStepAnimation(260, 1.0)
        settingAnimation!!.setValue(1.0)
    }

    override fun initCategory() {
        scroll.resetAll()
        openSetting = false
        settingAnimation = SmoothStepAnimation(260, 1.0)
        settingAnimation!!.setValue(1.0)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val modManager = instance.getModManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()
        val accentColor = colorManager.getCurrentColor()

        var offsetX = 0
        var offsetY = 13f
        var index = 1
        val scrollValue = scroll.getValue()

        settingAnimation!!.setDirection(if (openSetting) Direction.BACKWARDS else Direction.FORWARDS)

        if (settingAnimation!!.isDone(Direction.FORWARDS)) {
            this.setCanClose(true)
            currentMod = null
        }

        nvg.save()
        nvg.translate(-(600 - (settingAnimation!!.getValue() * 600)).toFloat(), 0f)


        //Draw mod scene
        nvg.save()
        nvg.translate(0f, scrollValue)

        for (c in ModCategory.entries) {
            val textWidth = nvg.getTextWidth(c.getName(), 9f, Fonts.MEDIUM)
            val isCurrentCategory = c == currentCategory

            c.getBackgroundAnimation().setAnimation(if (isCurrentCategory) 1.0f else 0.0f, 16.0)

            val defaultColor = palette.getBackgroundColor(ColorType.DARK)
            val color1 = ColorUtils.applyAlpha(accentColor.getColor1(), (c.getBackgroundAnimation().getValue() * 255).toInt())
            val color2 = ColorUtils.applyAlpha(accentColor.getColor2(), (c.getBackgroundAnimation().getValue() * 255).toInt())
            val textColor = c.getTextColorAnimation().getColor(if (isCurrentCategory) Color.WHITE else palette.getFontColor(ColorType.DARK), 20)

            nvg.drawRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, defaultColor)
            nvg.drawGradientRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, color1, color2)

            nvg.drawText(c.getName(), this.getX() + 15 + offsetX + ((textWidth + 20) - textWidth) / 2, this.getY() + offsetY + 1.5f, textColor, 9f, Fonts.MEDIUM)

            offsetX = (offsetX + (textWidth + 28)).toInt()
        }

        offsetY = offsetY + 23

        for (m in modManager.getMods()) {
            if (filterMod(m)) {
                continue
            }

            if (offsetY + scrollValue + 45 > 0 && offsetY + scrollValue < this.getHeight()) {
                nvg.drawRoundedRect((this.getX() + 15).toFloat(), this.getY() + offsetY, (this.getWidth() - 30).toFloat(), 40f, 8f, palette.getBackgroundColor(ColorType.DARK))
                nvg.drawRoundedRect((this.getX() + 21).toFloat(), this.getY() + offsetY + 6, 28f, 28f, 6f, palette.getBackgroundColor(ColorType.NORMAL))
                if (m.isRestricted()) {
                    nvg.drawText(m.getName(), (this.getX() + 56).toFloat(), this.getY() + offsetY + 9f, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)
                    nvg.drawText(m.getDescription(), this.getX() + 56 + (nvg.getTextWidth(m.getName(), 13f, Fonts.MEDIUM)) + 5, this.getY() + offsetY + 12, palette.getFontColor(ColorType.NORMAL), 9f, Fonts.REGULAR)
                    nvg.drawText(LegacyIcon.INFO, (this.getX() + 56).toFloat(), this.getY() + offsetY + 23, Color(255, 145, 0), 9f, Fonts.LEGACYICON)
                    nvg.drawText("This mod may be restricted on some servers", this.getX() + 57 + (nvg.getTextWidth(LegacyIcon.INFO, 9f, Fonts.LEGACYICON)), this.getY() + offsetY + 24, Color(255, 145, 0), 9f, Fonts.REGULAR)
                } else {
                    nvg.drawText(m.getName(), (this.getX() + 56).toFloat(), this.getY() + offsetY + 15f, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)
                    nvg.drawText(m.getDescription(), this.getX() + 56 + (nvg.getTextWidth(m.getName(), 13f, Fonts.MEDIUM)) + 5, this.getY() + offsetY + 17, palette.getFontColor(ColorType.NORMAL), 9f, Fonts.REGULAR)
                }

                m.getAnimation().setAnimation(if (m.isToggled()) 1.0f else 0.0f, 16.0)

                nvg.save()
                nvg.scale((this.getX() + 21).toFloat(), this.getY() + offsetY + 6, 28f, 28f, m.getAnimation().getValue())

                nvg.drawGradientRoundedRect((this.getX() + 21).toFloat(), this.getY() + offsetY + 6, 28f, 28f, 6f, ColorUtils.applyAlpha(accentColor.getColor1(), (m.getAnimation()
                    .getValue() * 255).toInt()), ColorUtils.applyAlpha(accentColor.getColor2(), (m.getAnimation().getValue() * 255).toInt()))

                nvg.restore()

                if (modManager.getSettingsByMod(m) != null) {
                    nvg.drawText(LegacyIcon.SETTINGS, (this.getX() + this.getWidth() - 39).toFloat(), this.getY() + offsetY + 13.5f, palette.getFontColor(ColorType.NORMAL), 13f, Fonts.LEGACYICON)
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
        nvg.translate((settingAnimation!!.getValue() * 600).toFloat(), 0f)

        if (currentMod != null) {
            var setIndex = 0

            if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight().toDouble())) {
                settingScroll.onScroll()
                settingScroll.onAnimation()
            }

            offsetY = 15f
            offsetX = 0

            nvg.save()

            nvg.drawRoundedRect((this.getX() + 15).toFloat(), this.getY() + offsetY, (this.getWidth() - 30).toFloat(), (this.getHeight() - 30).toFloat(), 10f, palette.getBackgroundColor(ColorType.DARK))
            nvg.drawText(LegacyIcon.CHEVRON_LEFT, (this.getX() + 25).toFloat(), this.getY() + offsetY + 8, palette.getFontColor(ColorType.DARK), 13f, Fonts.LEGACYICON)
            nvg.drawText(currentMod!!.getName(), (this.getX() + 42).toFloat(), this.getY() + offsetY + 9, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)
            nvg.drawText(LegacyIcon.REFRESH, (this.getX() + this.getWidth() - 39).toFloat(), this.getY() + offsetY + 7.5f, palette.getFontColor(ColorType.DARK), 13f, Fonts.LEGACYICON)

            offsetY = 44f

            nvg.scissor((this.getX() + 15).toFloat(), this.getY() + offsetY, (this.getWidth() - 30).toFloat(), (this.getHeight() - 59).toFloat())
            nvg.translate(0f, settingScroll.getValue())

            for (s in comps) {
                s.openAnimation.setAnimation(s.openY, 16.0)

                nvg.drawText(s.setting.getName(), (this.getX() + offsetX + 26).toFloat(), this.getY() + offsetY + 15f + s.openAnimation.getValue(), palette.getFontColor(ColorType.DARK), 10f, Fonts.MEDIUM)

                if (s.comp is CompToggleButton) {
                    val toggleButton = s.comp

                    toggleButton.setX((this.getX() + offsetX + 168).toFloat())
                    toggleButton.setY(this.getY() + offsetY + 12 + s.openAnimation.getValue())
                    toggleButton.setScale(0.85f)
                }

                if (s.comp is CompSlider) {
                    val slider = s.comp

                    slider.setX((this.getX() + offsetX + 122).toFloat())
                    slider.setY(this.getY() + offsetY + 17 + s.openAnimation.getValue())
                    slider.setWidth(75.0)
                }

                if (s.comp is CompComboBox) {
                    val comboBox = s.comp

                    comboBox.setX((this.getX() + offsetX + 122).toFloat())
                    comboBox.setY(this.getY() + offsetY + 11 + s.openAnimation.getValue())
                }

                if (s.comp is CompKeybind) {
                    val keybind = s.comp

                    keybind.setX((this.getX() + offsetX + 122).toFloat())
                    keybind.setY(this.getY() + offsetY + 11 + s.openAnimation.getValue())
                }

                if (s.comp is CompModTextBox) {
                    val textBox = s.comp

                    textBox.setX((this.getX() + offsetX + 122).toFloat())
                    textBox.setY(this.getY() + offsetY + 11 + s.openAnimation.getValue())
                    textBox.setWidth(75f)
                    textBox.setHeight(16f)
                }

                if (s.comp is CompColorPicker) {
                    val picker = s.comp

                    picker.setX((this.getX() + offsetX + 98).toFloat())
                    picker.setY(this.getY() + offsetY + 12.5f + s.openAnimation.getValue())
                    picker.setScale(0.8f)
                }

                if (s.comp is CompImageSelect) {
                    val imageSelect = s.comp

                    imageSelect.setX((this.getX() + offsetX + 181).toFloat())
                    imageSelect.setY(this.getY() + offsetY + 11 + s.openAnimation.getValue())
                }

                if (s.comp is CompSoundSelect) {
                    val soundSelect = s.comp

                    soundSelect.setX((this.getX() + offsetX + 181).toFloat())
                    soundSelect.setY(this.getY() + offsetY + 11 + s.openAnimation.getValue())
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

            settingScroll.setMaxScroll(this.moduleSettingHeight.toFloat())
        }

        nvg.restore()

        scroll.setMaxScroll((index - (if (index > 5) 5.18f else index.toFloat())) * 50)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val modManager = instance.getModManager()

        var offsetX = 0
        var offsetY = 13 + scroll.getValue()

        if (!openSetting) {
            for (c in ModCategory.entries) {
                val textWidth = nvg.getTextWidth(c.getName(), 9f, Fonts.MEDIUM)

                if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + 15 + offsetX).toDouble(), (this.getY() + offsetY - 3).toDouble(), (textWidth + 20).toDouble(), 16.0) && mouseButton == 0) {
                    currentCategory = c
                    scroll.reset()
                }

                offsetX = (offsetX + (textWidth + 28)).toInt()
            }

            offsetY = offsetY + 23

            for (m in modManager.getMods()) {
                if (filterMod(m)) {
                    continue
                }

                if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight()
                        .toDouble()) && mouseButton == 0
                ) {
                    if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + 15).toDouble(), (this.getY() + offsetY).toDouble(), (this.getWidth() - 60).toDouble(), 40.0)) {
                        m.toggle()
                    }

                    if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + this.getWidth() - 44).toDouble(), (this.getY() + offsetY + 9).toDouble(), 22.0, 22.0) && !openSetting) {
                        val settings = modManager.getSettingsByMod(m)
                        var setIndex = 0

                        offsetX = 0
                        offsetY = 44f

                        if (settings != null) {
                            comps.clear()

                            for (s in settings) {
                                if (s is BooleanSetting) {
                                    val bSetting = s

                                    val toggleButton = CompToggleButton(bSetting)

                                    toggleButton.setX((this.getX() + offsetX + 168).toFloat())
                                    toggleButton.setY(this.getY() + offsetY + 8)
                                    toggleButton.setScale(0.85f)

                                    comps.add(ModuleSetting(s, toggleButton))
                                }

                                if (s is NumberSetting) {
                                    val nSetting = s

                                    val slider = CompSlider(nSetting)

                                    slider.setX((this.getX() + offsetX + 122).toFloat())
                                    slider.setY(this.getY() + offsetY + 13)
                                    slider.setWidth(75.0)

                                    comps.add(ModuleSetting(s, slider))
                                }

                                if (s is ComboSetting) {
                                    val cSetting = s

                                    val comboBox = CompComboBox(75f, cSetting)

                                    comboBox.setX((this.getX() + offsetX + 122).toFloat())
                                    comboBox.setY(this.getY() + offsetY + 11)

                                    comps.add(ModuleSetting(s, comboBox))
                                }

                                if (s is ImageSetting) {
                                    val iSetting = s
                                    val imageSelect = CompImageSelect(iSetting)

                                    imageSelect.setX((this.getX() + offsetX + 181).toFloat())
                                    imageSelect.setY(this.getY() + offsetY + 11)

                                    comps.add(ModuleSetting(s, imageSelect))
                                }

                                if (s is SoundSetting) {
                                    val sSetting = s
                                    val soundSelect = CompSoundSelect(sSetting)

                                    soundSelect.setX((this.getX() + offsetX + 181).toFloat())
                                    soundSelect.setY(this.getY() + offsetY + 11)

                                    comps.add(ModuleSetting(s, soundSelect))
                                }

                                if (s is KeybindSetting) {
                                    val kSetting = s
                                    val keybind = CompKeybind(75f, kSetting)

                                    keybind.setX((this.getX() + offsetX + 122).toFloat())
                                    keybind.setY(this.getY() + offsetY + 7)

                                    comps.add(ModuleSetting(s, keybind))
                                }

                                if (s is TextSetting) {
                                    val tSetting = s

                                    val textBox = CompModTextBox(tSetting)

                                    textBox.setX((this.getX() + offsetX + 122).toFloat())
                                    textBox.setY(this.getY() + offsetY + 7)
                                    textBox.setWidth(75f)
                                    textBox.setHeight(16f)

                                    comps.add(ModuleSetting(s, textBox))
                                }

                                if (s is ColorSetting) {
                                    val cSetting = s
                                    val picker = CompColorPicker(cSetting)

                                    picker.setX((this.getX() + offsetX + 98).toFloat())
                                    picker.setY(this.getY() + offsetY + 8.5f)
                                    picker.setScale(0.8f)

                                    comps.add(ModuleSetting(s, picker))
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
                }

                offsetY += 50f
            }
        }

        if (openSetting && settingAnimation!!.isDone(Direction.BACKWARDS)) {
            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + 22).toDouble(), (this.getY() + 20).toDouble(), 18.0, 18.0) && mouseButton == 0) {
                openSetting = false
            }
            val x = getX() - 32
            val y = getY() - 31
            val width = getWidth() + 32
            val height = getHeight() + 31
            if (!MouseUtils.isInside(mouseX, mouseY, (x - 5).toDouble(), (y - 5).toDouble(), (width + 10).toDouble(), (height + 10).toDouble()) && mouseButton == 0) {
                openSetting = false
            }

            for (s in comps) {
                if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight()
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
                                val s2 = comps.get((openIndex * 2) + (comps.indexOf(s)))
                                val add = if (picker.isShowAlpha()) 100 else 85

                                s2.openY += (if (picker.isOpen()) add else -add).toFloat()
                            }

                            openIndex++
                        }
                    }
                }
            }

            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + this.getWidth() - 41).toDouble(), (this.getY() + 15 + 6f).toDouble(), 16.0, 16.0) && mouseButton == 0) {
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
            if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight()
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

        if (!this.getSearchBox().getText().isEmpty() && !SearchUtils.isSimillar(Shindo.Companion.getInstance().getModManager().getWords(m), this.getSearchBox()
                .getText())
        ) {
            return true
        }

        return false
    }

    private val moduleSettingHeight: Int
        get() {
            var oddOutput = 0
            var evenOutput = 0
            var oddTotal = 0
            var evenTotal = 0

            for (i in comps.indices) {
                if (MathUtils.isOdd(i + 1)) {
                    oddOutput += 29
                } else {
                    evenOutput += 29
                }

                val s = comps.get(i)
                if (s.comp is CompColorPicker) {
                    val picker = s.comp
                    if (picker.isOpen()) {
                        val add = if (picker.isShowAlpha()) 100 else 85
                        if (MathUtils.isOdd(i + 1)) {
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

    private inner class ModuleSetting(private val setting: Setting, private val comp: Comp) {
        private val openAnimation = SimpleAnimation()

        private var openY = 0f
    }
}
