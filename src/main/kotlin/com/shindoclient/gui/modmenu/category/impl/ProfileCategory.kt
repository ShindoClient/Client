package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.ColorUtils
import com.shindoclient.animation.normal.Animation
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.animation.normal.other.SmoothStepAnimation
import com.shindoclient.utils.SearchUtils
import com.shindoclient.management.profile.ProfileType
import com.shindoclient.management.profile.ProfileIcon
import com.shindoclient.ui.comp.impl.field.CompTextBox
import com.shindoclient.animation.normal.Direction
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.profile.Profile
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.io.File

class ProfileCategory(parent: GuiModMenu) : Category(parent, TranslateText.PROFILE, LegacyIcon.EDIT, true, true) {
    // todo: ADD SCROLL tf why isnt that here xd
    private var currentType: ProfileType? = null
    private var profileAnimation: Animation? = null
    private var openProfile = false
    private var currentIcon: ProfileIcon? = null
    private val nameBox = CompTextBox()
    private val serverIpBox = CompTextBox()

    override fun initGui() {
        currentType = ProfileType.ALL
        currentIcon = ProfileIcon.COMMAND
        openProfile = false
        profileAnimation = SmoothStepAnimation(260, 1.0)
        profileAnimation!!.setValue(1.0)
    }

    override fun initCategory() {
        scroll.resetAll()
        openProfile = false
        profileAnimation = SmoothStepAnimation(260, 1.0)
        profileAnimation!!.setValue(1.0)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val profileManager = instance.getProfileManager()
        val colorManager = instance.getColorManager()
        val accentColor = colorManager.getCurrentColor()
        val palette = colorManager.getPalette()

        var offsetX = 0
        var offsetY = 13f
        var index = 1

        profileAnimation!!.setDirection(if (openProfile) Direction.BACKWARDS else Direction.FORWARDS)

        if (profileAnimation!!.isDone(Direction.FORWARDS)) {
            nameBox.setText("")
            serverIpBox.setText("")
            this.setCanClose(true)
        }


        // Draw profile scene
        nvg.save()
        nvg.translate(-(600 - (profileAnimation!!.getValue() * 600)).toFloat(), 0f)

        for (t in ProfileType.entries) {
            val textWidth = nvg.getTextWidth(t.getName(), 9f, Fonts.MEDIUM)
            val isCurrentCategory = t == currentType

            t.getBackgroundAnimation().setAnimation(if (isCurrentCategory) 1.0f else 0.0f, 16.0)

            val defaultColor = palette.getBackgroundColor(ColorType.DARK)
            val color1 = ColorUtils.applyAlpha(accentColor.getColor1(), (t.getBackgroundAnimation().getValue() * 255).toInt())
            val color2 = ColorUtils.applyAlpha(accentColor.getColor2(), (t.getBackgroundAnimation().getValue() * 255).toInt())
            val textColor = t.getTextColorAnimation().getColor(if (isCurrentCategory) Color.WHITE else palette.getFontColor(ColorType.DARK), 20)

            nvg.drawRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, defaultColor)
            nvg.drawGradientRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, color1, color2)

            nvg.drawText(t.getName(), this.getX() + 15 + offsetX + ((textWidth + 20) - textWidth) / 2, this.getY() + offsetY + 1.5f, textColor, 9f, Fonts.MEDIUM)

            offsetX = (offsetX + (textWidth + 28)).toInt()
        }

        offsetX = 0
        offsetY = offsetY + 23

        for (p in profileManager.getProfiles()) {
            if (filter(p)) {
                continue
            }

            nvg.drawRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY, 123f, 46f, 6f, palette.getBackgroundColor(ColorType.DARK))

            if (p.getIcon() != null) {
                nvg.drawRoundedImage(p.getIcon().getIcon(), (this.getX() + 15 + offsetX + 6).toFloat(), this.getY() + offsetY + 6, 34f, 34f, 6f)
            }

            if (p.getName() !== "") {
                nvg.drawText(nvg.getLimitText(p.getName(), 10f, Fonts.MEDIUM, 68f), (this.getX() + 62 + offsetX).toFloat(), this.getY() + offsetY + 9, palette.getFontColor(ColorType.DARK), 10f, Fonts.MEDIUM)
            }

            if (p.getId() == 999) {
                nvg.drawCenteredText(LegacyIcon.PLUS, this.getX() + offsetX + 14.5f + (123 / 2), this.getY() + offsetY + 23, palette.getFontColor(ColorType.DARK), 20f, Fonts.LEGACYICON)
            } else {
                nvg.drawText(LegacyIcon.STAR, (this.getX() + 62 + offsetX).toFloat(), this.getY() + 29 + offsetY, palette.getMaterialYellow(), 11f, Fonts.LEGACYICON)

                p.getStarAnimation().setAnimation(if (p.getType() == ProfileType.FAVORITE) 1.0f else 0.0f, 16.0)

                nvg.drawText(LegacyIcon.STAR_FILL, (this.getX() + 62 + offsetX).toFloat(), this.getY() + 29 + offsetY, palette.getMaterialYellow((p.getStarAnimation()
                    .getValue() * 255).toInt()), 11f, Fonts.LEGACYICON)

                nvg.drawText(LegacyIcon.TRASH, (this.getX() + 62 + 14 + offsetX).toFloat(), this.getY() + 29 + offsetY, palette.getMaterialRed(), 11f, Fonts.LEGACYICON)
            }

            offsetX += 133

            if (index % 3 == 0) {
                offsetX = 0
                offsetY += 56f
            }

            index++
        }

        nvg.restore()


        // Draw profile add scene
        nvg.save()
        nvg.translate((profileAnimation!!.getValue() * 600).toFloat(), 0f)

        offsetY = 15f
        offsetX = 0

        nvg.drawRoundedRect((this.getX() + 15).toFloat(), this.getY() + offsetY, (this.getWidth() - 30).toFloat(), (this.getHeight() - 30).toFloat(), 10f, palette.getBackgroundColor(ColorType.DARK))
        nvg.drawRect((this.getX() + 15).toFloat(), this.getY() + offsetY + 27, (this.getWidth() - 30).toFloat(), 1f, palette.getBackgroundColor(ColorType.NORMAL))
        nvg.drawText(TranslateText.ADD_PROFILE.getText(), (this.getX() + 26).toFloat(), this.getY() + offsetY + 9, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)
        nvg.drawText(TranslateText.ICON.getText(), (this.getX() + 30).toFloat(), this.getY() + offsetY + 35, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

        for (icon in ProfileIcon.entries) {
            val alpha = (icon.getAnimation().getValue() * 255).toInt()

            icon.getAnimation().setAnimation(if (currentIcon == icon) 1.0f else 0.0f, 16.0)

            nvg.drawRoundedImage(icon.getIcon(), (this.getX() + 32 + offsetX).toFloat(), this.getY() + offsetY + 53, 32f, 32f, 6f)

            nvg.drawGradientOutlineRoundedRect((this.getX() + 32 + offsetX).toFloat(), this.getY() + offsetY + 53, 32f, 32f, 6f, 1.6f * icon.getAnimation()
                .getValue(), ColorUtils.applyAlpha(accentColor.getColor1(), alpha), ColorUtils.applyAlpha(accentColor.getColor2(), alpha))

            offsetX += 40
        }

        nvg.drawText(TranslateText.NAME.getText(), (this.getX() + 30).toFloat(), this.getY() + offsetY + 96, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

        nameBox.setPosition((this.getX() + 32).toFloat(), (this.getY() + 128).toFloat(), 130f, 18f)
        nameBox.setDefaultText(TranslateText.NAME.getText())
        nameBox.draw(mouseX, mouseY, partialTicks)

        nvg.drawText(TranslateText.AUTO_LOAD.getText(), (this.getX() + (this.getWidth() / 2)).toFloat(), this.getY() + offsetY + 95, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

        serverIpBox.setPosition((this.getX() + (this.getWidth() / 2) + 2).toFloat(), (this.getY() + 128).toFloat(), 130f, 18f)
        serverIpBox.setDefaultText(TranslateText.SERVER_IP.getText())
        serverIpBox.draw(mouseX, mouseY, partialTicks)

        nvg.drawRoundedRect((this.getX() + this.getWidth() - 124).toFloat(), (this.getY() + this.getHeight() - 44).toFloat(),
            100f, 21f, 6f, palette.getBackgroundColor(ColorType.NORMAL))
        nvg.drawCenteredText(TranslateText.CREATE.getText(), (this.getX() + this.getWidth() - 124 + 50).toFloat(), this.getY() + this.getHeight() - 37.5f + 5,
            palette.getFontColor(ColorType.DARK), 10f, Fonts.REGULAR)

        nvg.restore()
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val profileManager = instance.getProfileManager()
        val nvg = instance.getNanoVGManager()
        val modManager = instance.getModManager()
        val fileManager = instance.getFileManager()

        var offsetX = 0
        var offsetY = 13f
        var index = 1

        if (openProfile) {
            offsetY = 15f
            offsetX = 0

            for (icon in ProfileIcon.entries) {
                if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + 32 + offsetX).toDouble(), (this.getY() + offsetY + 53).toDouble(), 32.0, 32.0) && mouseButton == 0) {
                    currentIcon = icon
                }

                offsetX += 40
            }

            nameBox.mouseClicked(mouseX, mouseY, mouseButton)
            serverIpBox.mouseClicked(mouseX, mouseY, mouseButton)

            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + this.getWidth() - 124).toDouble(), (this.getY() + this.getHeight() - 44).toDouble(), 100.0, 21.0) && mouseButton == 0) {
                if (!nameBox.getText().isEmpty()) {
                    var serverIp: String? = ""

                    if (!serverIpBox.getText().isEmpty()) {
                        serverIp = serverIpBox.getText()
                    }

                    profileManager.save(File(fileManager.getProfileDir(), nameBox.getText() + ".json"), serverIp, ProfileType.ALL, currentIcon)
                    profileManager.loadProfiles(false)

                    openProfile = false
                }
            }
        } else {
            for (t in ProfileType.entries) {
                val textWidth = nvg.getTextWidth(t.getName(), 9f, Fonts.MEDIUM)

                if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight()
                        .toDouble())
                ) {
                    if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + 15 + offsetX).toDouble(), (this.getY() + offsetY - 3).toDouble(), (textWidth + 20).toDouble(), 16.0) && mouseButton == 0) {
                        currentType = t
                    }
                }

                offsetX = (offsetX + (textWidth + 28)).toInt()
            }

            offsetX = 0
            offsetY = offsetY + 23

            for (p in profileManager.getProfiles()) {
                if (filter(p)) {
                    continue
                }

                if (mouseButton == 0) {
                    val favorite = MouseUtils.isInside(mouseX, mouseY, (this.getX() + 61 + offsetX).toDouble(), (this.getY() + 28 + offsetY).toDouble(), 13.0, 13.0)
                    val delete = MouseUtils.isInside(mouseX, mouseY, (this.getX() + 62 + 13 + offsetX).toDouble(), (this.getY() + 28 + offsetY).toDouble(), 13.0, 13.0)
                    val inside = MouseUtils.isInside(mouseX, mouseY, (this.getX() + 15 + offsetX).toDouble(), (this.getY() + offsetY).toDouble(), 123.0, 46.0)

                    if (inside) {
                        if (p.getId() == 999 && inside) {
                            openProfile = true
                            this.setCanClose(false)
                        } else if (!favorite && !delete) {
                            modManager.disableAll()
                            profileManager.load(p.getJsonFile())
                        }
                    }

                    if (p.getId() != 999) {
                        if (favorite) {
                            if (p.getType() == ProfileType.FAVORITE) {
                                p.setType(ProfileType.ALL)
                            } else {
                                p.setType(ProfileType.FAVORITE)
                            }

                            profileManager.save(p.getJsonFile(), p.getServerIp(), p.getType(), p.getIcon())
                        }

                        if (delete) {
                            profileManager.delete(p)
                        }
                    }
                }

                offsetX += 133

                if (index % 3 == 0) {
                    offsetX = 0
                    offsetY += 56f
                }

                index++
            }
        }

        if (mouseButton == 3 || mouseButton == 1) {
            openProfile = false
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (openProfile) {
            nameBox.keyTyped(typedChar, keyCode)
            serverIpBox.keyTyped(typedChar, keyCode)

            if (keyCode == Keyboard.KEY_ESCAPE) {
                openProfile = false
            }
        } else {
            if (keyCode != 0xD0 && keyCode != 0xC8 && keyCode != Keyboard.KEY_ESCAPE) this.getSearchBox().setFocused(true)
        }
    }

    private fun filter(p: Profile): Boolean {
        if (currentType == ProfileType.FAVORITE && p.getType() != ProfileType.FAVORITE) {
            return true
        }

        if (!this.getSearchBox().getText().isEmpty() && !SearchUtils.isSimillar(p.getName(), this.getSearchBox().getText())) {
            return true
        }

        return false
    }
}
