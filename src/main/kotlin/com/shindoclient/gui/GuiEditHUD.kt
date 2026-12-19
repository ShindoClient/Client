package com.shindoclient.gui

import com.shindoclient.Shindo
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.easing.EaseBackIn
import com.shindoclient.dsl.isInside
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.events.impl.EventRenderNotification
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.ui.hud.HudElement
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.MathUtils
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.mouse.MouseUtils.isInside
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.ScaledResolution
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Mouse
import org.lwjgl.nanovg.NanoVG
import java.awt.Color
import java.io.IOException
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt


class GuiEditHUD(private val fromModMenu: Boolean): GuiScreen() {
	private var introAnimation: Animation? = null
	private var snapping = false
	private var canSnap = false
	private val mods: ArrayList<HudElement>
	private var localMouseX: Int = -1
	private var localMouseY: Int = -1

	init {
		this.mods = collectHudElements()
		mods.reverse()
	}

	private fun collectHudElements(): ArrayList<HudElement> {
		val instance = Shindo.getInstance()
		val elements = ArrayList<HudElement>(instance.getModManager().getHudMods())
		elements.addAll(instance.getAddonManager().getHudElements())
		return elements
	}

	override fun initGui() {
		for (m in mods) {
			m.setDragging(false)
			m.getAnimation().value = 0.0f
		}

		introAnimation = EaseBackIn(500, 1.0, 0f)
		introAnimation!!.setDirection(Direction.FORWARDS)
	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val sr = ScaledResolution(mc)
		val instance: Shindo = Shindo.getInstance()
		val nvg = instance.getNanoVGManager()
		val palette = instance.getColorManager().getPalette()
		val shift = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)
		localMouseX = mouseX
		localMouseY = mouseY

		snapping = false

		if (introAnimation!!.isDone(Direction.BACKWARDS)) {
			mc.displayGuiScreen(null)
		}

		Blur.drawScreen(nvg, sr, introAnimation!!.valueFloat * 5)

		nvg.setupAndDraw(Runnable {
			nvg.save()
			NanoVG.nvgGlobalAlpha(nvg.getContext(), introAnimation!!.getValue().toFloat())
			if (InternalSettingsMod.getInstance().getBlurSetting().isToggled()) {
				Blur.drawBlur(Runnable { nvg.drawRect(0f, 0f, sr.scaledWidth.toFloat(), sr.scaledHeight.toFloat(), Color.WHITE) })
			}
			nvg.restore()
			nvg.drawRect(0f, 0f, sr.scaledWidth.toFloat(), sr.scaledHeight.toFloat(), Color(0, 0, 0, (introAnimation!!.getValue() * 100).toInt()))
			val halfScreenWidth = sr.scaledWidth / 2
			val halfScreenHeight = sr.scaledHeight / 2

			// guide lines
			nvg.drawRect(0f, halfScreenHeight.toFloat(), sr.scaledWidth.toFloat(), 0.5f, palette.getBackgroundColor(ColorType.DARK))
			nvg.drawRect(halfScreenWidth.toFloat(), 0f, 0.5f, sr.scaledHeight.toFloat(), palette.getBackgroundColor(ColorType.DARK)) // todo add more splashers
			nvg.drawCenteredText("You can resize elements by scrolling over them. Use shift for more control.", sr.scaledWidth / 2f, (sr.scaledHeight - 24).toFloat(), Color(255, 255, 255, 200), 8f, Fonts.REGULAR)

			mods.forEach { m ->
				if (m.isToggled() && !m.isHide()) {
					val isInside = MouseUtils.isInside(mouseX, mouseY, m.getX(), m.getY(), m.getWidth(), m.getHeight()) && mods.stream().filter { m2: HudElement? ->
						m2!!.isToggled() && isInside(mouseX, mouseY, m2.getX().toDouble(), m2.getY().toDouble(), m2.getWidth().toDouble(), m2.getHeight().toDouble())
					}.findFirst().get() == m

					if (isInside) {
						val dWheel = Mouse.getDWheel()

						if (dWheel != 0) {
							val scaleChange = if (shift) 0.02f else 0.1f

							var newScale = m.getScale()

							if (dWheel > 0) {
								newScale += scaleChange
							}

							if (dWheel < 0) {
								newScale -= scaleChange
							}

							val roundedScale = (newScale * 100.0f).roundToInt() / 100.0f

							m.setScale(roundedScale)
						}
					}
					if (shift) canSnap = false
					m.getAnimation().setAnimation(if (isInside) 1.0f else 0.0f, 14.0)

					if (m.isDragging()) {
						m.setX(mouseX + m.getDraggingX())
						m.setY(mouseY + m.getDraggingY())
					}

					val modX = m.getX()
					val modY = m.getY()
					val modWidth = m.getWidth()
					val modHeight = m.getHeight()

					val snapRange = 5

					m.setX(max(0, min(modX, sr.scaledWidth - modWidth)))
					m.setY(max(0, min(modY, sr.scaledHeight - modHeight)))

					if (canSnap) {
						if (MathUtils.isInRange(modX + (modWidth / 2f), (halfScreenWidth - snapRange).toFloat(), (halfScreenWidth + snapRange).toFloat())) {
							m.setX(halfScreenWidth - (modWidth / 2))
						}

						if (MathUtils.isInRange(modY + (modHeight / 2f), (halfScreenHeight - snapRange).toFloat(), (halfScreenHeight + snapRange).toFloat())) {
							m.setY(halfScreenHeight - (modHeight / 2))
						}
					}

					for (m2 in collectHudElements()) {
						if (m2.isToggled() && m.isDragging() && (m2 != m) && !snapping && canSnap) {
							val mod2X = m2.getX()
							val mod2Y = m2.getY()
							val mod2Width = m2.getWidth()
							val mod2Height = m2.getHeight()

							if (MathUtils.isInRange(mod2X.toFloat(), (modX - snapRange).toFloat(), (modX + snapRange).toFloat())) {
								nvg.drawRect(mod2X.toFloat(), 0f, 0.5f, sr.scaledHeight.toFloat(), Color(217, 60, 255))
								snapping = true
								m.setX(mod2X)
							}

							if (MathUtils.isInRange(mod2Y.toFloat(), (modY - snapRange).toFloat(), (modY + snapRange).toFloat())) {
								nvg.drawRect(0f, mod2Y.toFloat(), sr.scaledWidth.toFloat(), 0.5f, Color(217, 60, 255))
								snapping = true
								m.setY(mod2Y)
							}

							if (MathUtils.isInRange((mod2X + mod2Width).toFloat(), (modX - snapRange).toFloat(), (modX + snapRange).toFloat())) {
								nvg.drawRect((mod2X + mod2Width).toFloat(), 0f, 0.5f, sr.scaledHeight.toFloat(), Color(217, 60, 255))
								snapping = true
								m.setX(mod2X + mod2Width)
							}

							if (MathUtils.isInRange((mod2Y + mod2Height).toFloat(), (modY - snapRange).toFloat(), (modY + snapRange).toFloat())) {
								nvg.drawRect(0f, (mod2Y + mod2Height).toFloat(), sr.scaledWidth.toFloat(), 0.5f, Color(217, 60, 255))
								snapping = true
								m.setY(mod2Y + mod2Height)
							}

							if (MathUtils.isInRange(mod2X.toFloat(), (modX + modWidth - snapRange).toFloat(), (modX + modWidth + snapRange).toFloat())) {
								nvg.drawRect(mod2X.toFloat(), 0f, 0.5f, sr.scaledHeight.toFloat(), Color(217, 60, 255))
								snapping = true
								m.setX(mod2X - modWidth)
							}

							if (MathUtils.isInRange(mod2Y.toFloat(), (modY + modHeight - snapRange).toFloat(), (modY + modHeight + snapRange).toFloat())) {
								nvg.drawRect(0f, mod2Y.toFloat(), sr.scaledWidth.toFloat(), 0.5f, Color(217, 60, 255))
								snapping = true
								m.setY(mod2Y - modHeight)
							}

							if (MathUtils.isInRange((mod2X + mod2Width).toFloat(), (modX + modWidth - snapRange).toFloat(), (modX + modWidth + snapRange).toFloat())) {
								nvg.drawRect((mod2X + mod2Width).toFloat(), 0f, 0.5f, sr.scaledHeight.toFloat(), Color(217, 60, 255))
								snapping = true
								m.setX(mod2X + mod2Width - modWidth)
							}

							if (MathUtils.isInRange((mod2Y + mod2Height).toFloat(), (modY + modHeight - snapRange).toFloat(), (modY + modHeight + snapRange).toFloat())) {
								nvg.drawRect(0f, (mod2Y + mod2Height).toFloat(), sr.scaledWidth.toFloat(), 0.5f, Color(217, 60, 255))
								snapping = true
								m.setY(mod2Y + mod2Height - modHeight)
							}
						}
					}
				}

				nvg.drawOutlineRoundedRect((m.getX() - 2).toFloat(), (m.getY() - 2).toFloat(), (m.getWidth() + 4).toFloat(), (m.getHeight() + 4).toFloat(), 6.5f * m.getScale(), 2f, palette.getBackgroundColor(ColorType.DARK, (m.getAnimation().value * 255).toInt()))
			}
			EventNVG(partialTicks).call()
		})

		EventRender2D(partialTicks).call()
		EventRenderNotification().call()
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		for (m in mods) {
			if (m.isToggled() && !m.isHide()) {
				val isInside = isInside(mouseX, mouseY, m.getX().toDouble(), m.getY().toDouble(), m.getWidth().toDouble(), m.getHeight().toDouble()) && mods.stream().filter { m2: HudElement? ->
					m2!!.isToggled() && isInside(mouseX, mouseY, m2.getX().toDouble(), m2.getY().toDouble(), m2.getWidth().toDouble(), m2.getHeight().toDouble())
				}.findFirst().get() == m

				if (mouseButton == 0) {
					canSnap = true
				}

				// right click to remove
				if (mouseButton == 1) {
					if (isInside) {
						m.toggle()
						initGui()
						return
					}
				} // middle click resets scale
				if (mouseButton == 2 && isInside) {
					m.setScale(1.0f)
				}

				if (isInside) {
					m.setDragging(true)
					m.setDraggingX(m.getX() - mouseX)
					m.setDraggingY(m.getY() - mouseY)
				}
			}
		}

		try {
			super.mouseClicked(mouseX, mouseY, mouseButton)
		} catch (e: IOException) {
		}
	}

	public override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
		for (m in mods) {
			m.setDragging(false)
		}

		super.mouseReleased(mouseX, mouseY, mouseButton)
	}

	public override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (keyCode == Keyboard.KEY_ESCAPE) {
			if (fromModMenu) {
				mc.displayGuiScreen(Shindo.getInstance().getModMenu())
			} else {
				introAnimation!!.setDirection(Direction.BACKWARDS)
			}
		}
		for (m in mods) {
			if (m.isToggled() && !m.isHide()) {
				val isInside = isInside(localMouseX, localMouseY, m.getX().toDouble(), m.getY().toDouble(), m.getWidth().toDouble(), m.getHeight().toDouble()) && mods.stream().filter { m2: HudElement? ->
					m2!!.isToggled() && isInside(localMouseX, localMouseY, m2.getX().toDouble(), m2.getY().toDouble(), m2.getWidth().toDouble(), m2.getHeight().toDouble())
				}.findFirst().get() == m

				// backspace to remove
				if (keyCode == Keyboard.KEY_BACK || keyCode == Keyboard.KEY_DELETE) {
					if (isInside) {
						m.toggle()
						initGui()
						return
					}
				}
			}
		}
	}

	override fun doesGuiPauseGame(): Boolean {
		return false
	}
}
