package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.utils.render.RenderUtils
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import com.shindoclient.management.waypoint.Waypoint
import com.shindoclient.events.impl.EventRender3D
import com.shindoclient.injection.interfaces.IMixinRenderManager
import com.shindoclient.events.impl.EventKey
import com.shindoclient.gui.GuiWaypoint
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import net.minecraft.entity.Entity
import org.lwjgl.input.Keyboard
import java.awt.Color
import kotlin.math.sqrt

class WaypointMod : Mod(Icons.LOCATION_LIVE_24, TranslateText.WAYPOINT, TranslateText.WAYPOINT_DESCRIPTION, ModCategory.WORLD, "", false) {
    private val keybindSetting = KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_B)

    @EventTarget fun onRender3D(event: EventRender3D?) {
        for (wy in Shindo.Companion.getInstance().getWaypointManager().getWaypoints()) {
            if (Shindo.Companion.getInstance().getWaypointManager().getWorld() == wy.getWorld()) {
                var distance = this.getDistance(wy, mc.getRenderViewEntity())
                val renderDistance = (mc.gameSettings.renderDistanceChunks * 16) * 0.75

                val tagName: String = wy.getName() + " [" + distance.toInt() + "m]"

                var x: Double = wy.getX() - (mc.getRenderManager() as IMixinRenderManager).getRenderPosX()
                var y: Double = 2.0 + wy.getY() - (mc.getRenderManager() as IMixinRenderManager).getRenderPosY()
                var z: Double = wy.getZ() - (mc.getRenderManager() as IMixinRenderManager).getRenderPosZ()

                if (distance > renderDistance) {
                    x = x / distance * renderDistance
                    y = y / distance * renderDistance
                    z = z / distance * renderDistance
                    distance = renderDistance
                }

                val scale = (0.016666668f * (1.0 + distance) * 0.15).toFloat()

                GL11.glPushMatrix()
                GlStateManager.translate(x, y, z)
                GlStateManager.disableDepth()

                GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0f, 1.0f, 0.0f)
                GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0f, 0.0f, 0.0f)
                GlStateManager.scale(-scale, -scale, scale)

                RenderUtils.drawRect((fr.getStringWidth(tagName) / 2).toFloat(), 0f, (fr.getStringWidth(tagName) + 11).toFloat(), (fr.FONT_HEIGHT + 7).toFloat(), ColorUtils.getColorByInt(Int.MIN_VALUE))
                RenderUtils.drawOutline((fr.getStringWidth(tagName) / 2).toFloat(), 0f, (fr.getStringWidth(tagName) + 11).toFloat(), (fr.FONT_HEIGHT + 7).toFloat(), 2.5f, wy.getColor())

                fr.drawString(tagName, (fr.getStringWidth(tagName) / 2) + 6, 4, Color.WHITE.getRGB())

                GlStateManager.enableDepth()
                GL11.glPopMatrix()
            }
        }
    }

    @EventTarget fun onKey(event: EventKey) {
        if (event.getKeyCode() == keybindSetting.getKeyCode()) {
            mc.displayGuiScreen(GuiWaypoint())
        }
    }

    private fun getDistance(wy: Waypoint, entity: Entity): Double {
        val x = wy.getX() - entity.posX
        val y = wy.getY() - entity.posY
        val z = wy.getZ() - entity.posZ

        return sqrt(x * x + y * y + z * z)
    }
}
