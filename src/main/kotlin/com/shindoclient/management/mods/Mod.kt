package com.shindoclient.management.mods

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import net.minecraft.client.Minecraft
import com.shindoclient.logger.ShindoLogger
import net.minecraft.client.gui.FontRenderer
import com.shindoclient.management.notification.NotificationType

open class Mod(
    icon: String?,
    private val nameTranslate: TranslateText,
    private val descriptionTranslate: TranslateText,
    var category: ModCategory?,
    alias: String?,
    restricted: Boolean
) {
    var mc: Minecraft = Minecraft.getMinecraft()
    var fr: FontRenderer? = mc.fontRendererObj

    private var toggled = false
    var isHide: Boolean = false
    val animation: SimpleAnimation = SimpleAnimation()
    var alias: String? = "\u200B" // zerowidth space
        private set
    var isRestricted: Boolean = false
        private set
    var allowed: Boolean = true
    private var icon: String? = ""

    init {
        this.alias = alias
        this.isRestricted = restricted
        this.icon = icon

        this.setup()
    }

    open fun setup() {
    }

    open fun onEnable() {
        if (Shindo.Companion.getInstance().getRestrictedMod().checkAllowed(this)) {
            Shindo.Companion.getInstance().getEventManager().register(this)
            ShindoLogger.info("[MODULE] " + this.name + " was enabled")
        } else {
            this.setToggled(false)
            Shindo.Companion.getInstance().getNotificationManager()
                .post(this.nameTranslate.getText(), "Disabled due to serverside blacklist", NotificationType.INFO)
        }
    }

    open fun onDisable() {
        Shindo.Companion.getInstance().getEventManager().unregister(this)
        ShindoLogger.info("[MODULE] " + this.name + " was disabled")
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
            if (sound) Shindo.Companion.getInstance().getModManager().playToggleSound(true)
        } else {
            onDisable()
            if (sound) Shindo.Companion.getInstance().getModManager().playToggleSound(false)
        }
    }

    val name: String?
        get() = nameTranslate.getText()

    val description: String?
        get() = descriptionTranslate.getText()

    val nameKey: String?
        get() = nameTranslate.getKey()

    fun isToggled(): Boolean {
        return toggled
    }
}
