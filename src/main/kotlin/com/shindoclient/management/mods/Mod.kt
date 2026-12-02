package com.shindoclient.management.mods

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.notification.NotificationType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.FontRenderer


open class Mod {
    var mc: Minecraft = Minecraft.getMinecraft()
    var fr: FontRenderer = mc.fontRendererObj

    private var nameTranslate: TranslateText
    private var descriptionTranslate: TranslateText
    private var toggled: Boolean
    private var hide: Boolean? = null
    private var animation = SimpleAnimation()
    private var category: ModCategory

    private var alias: String = "\u200B" // zerowidth space
    private var restricted: Boolean = false
    private var allowed: Boolean = true
    private var icon: String? = ""

    constructor(icon: String, nameTranslate: TranslateText, descriptionTranslate: TranslateText, category: ModCategory, alias: String, restricted: Boolean) {
        this.nameTranslate = nameTranslate
        this.descriptionTranslate = descriptionTranslate
        this.toggled = false
        this.category = category
        this.alias = alias
        this.restricted = restricted
        this.icon = icon

        this.setup()
    }

    open fun setup() {
    }

    open fun onEnable() {
        if (getInstance().getRestrictedMod().checkAllowed(this)) {
            getInstance().getEventManager().register(this)
            ShindoLogger.info("[MODULE] " + getName() + " was enabled")
        } else {
            this.setToggled(false)
            getInstance().getNotificationManager().post(this.nameTranslate.getText(), "Disabled due to serverside blacklist", NotificationType.INFO)
        }
    }

    open fun onDisable() {
        getInstance().getEventManager().unregister(this)
        ShindoLogger.info("[MODULE] " + getName() + " was disabled")
    }

    fun toggle() {
        setToggled(!toggled, true)
    }

    fun setToggled(toggled: Boolean) {
        setToggled(toggled, false)
    }

    fun setToggled(toggled: Boolean, sound: Boolean) {
        this.toggled = toggled

        if (toggled) {
            onEnable()
            if (sound) getInstance().getModManager().playToggleSound(true)
        } else {
            onDisable()
            if (sound) getInstance().getModManager().playToggleSound(false)
        }
    }

    fun getName(): String {
        return nameTranslate.getText()
    }

    fun getDescription(): String {
        return descriptionTranslate.getText()
    }

    fun getNameKey(): String {
        return nameTranslate.getKey()
    }

    fun isHide(): Boolean? {
        return hide
    }

    fun setHide(hide: Boolean) {
        this.hide = hide
    }

    fun isToggled(): Boolean {
        return toggled
    }

    fun getCategory(): ModCategory {
        return category
    }

    fun setCategory(category: ModCategory) {
        this.category = category
    }

    fun getAnimation(): SimpleAnimation {
        return animation
    }

    fun getAlias(): String {
        return this.alias
    }

    fun isRestricted(): Boolean {
        return this.restricted
    }

    fun getAllowed(): Boolean {
        return allowed
    }

    fun setAllowed(modAllowed: Boolean) {
        this.allowed = modAllowed
    }
}
