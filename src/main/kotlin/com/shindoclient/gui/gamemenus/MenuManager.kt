package com.shindoclient.gui.gamemenus

import com.shindoclient.Shindo
import com.shindoclient.ShindoMeta
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.easing.EaseInOutCubic
import com.shindoclient.events.impl.EventRenderNotification
import com.shindoclient.gui.gamemenus.backgrounds.BackgroundsHandler
import com.shindoclient.gui.gamemenus.views.BackgroundSelector
import com.shindoclient.gui.gamemenus.views.MainMenuClassic
import com.shindoclient.gui.gamemenus.views.SplashFade
import com.shindoclient.gui.gamemenus.views.UpdateScreen
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.buffer.ScreenAlpha
import com.shindoclient.utils.buffer.ScreenAnimation
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.ScaledResolution
import java.awt.Color
import java.io.IOException
import kotlin.math.abs


class MenuManager : GuiScreen {

    private val MAX_ZOOM_BLUR = 8f
    private val MAX_DISSOLVE_BLUR = 5f
    private val TRANSITION_DURATION = 500
    private val LOGO_PIVOT_X = 20f
    private val LOGO_PIVOT_Y = 20f

    private enum class TransitionType {
        NONE,
        ZOOM_FROM_LOGO,
        DISSOLVE
    }

    private var currentView: ShindoScreen? = null
    private var outgoingView: ShindoScreen? = null
    private val backgroundsHandler: BackgroundsHandler
    private val menuBar: MenuBar

    private val views: MutableList<ShindoScreen> = ArrayList<ShindoScreen>()

    private var transitionType = TransitionType.NONE
    private var transitionAnimation: Animation? = null

    private val zoomTransition = ScreenAnimation()
    private val outgoingDissolve = ScreenAlpha()
    private val incomingDissolve = ScreenAlpha()

    constructor() {
        menuManager = this
        val instance: Shindo = Shindo.getInstance()
        backgroundsHandler = BackgroundsHandler()
        menuBar = MenuBar()
        addViews()
        setView(instance)
    }

    override fun initGui() {
        currentView?.initGui()
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        backgroundsHandler.update(width.toFloat(), height.toFloat())

        val sr = ScaledResolution(mc)
        val instance: Shindo = Shindo.getInstance()
        val nvg: NanoVGManager = instance.getNanoVGManager()

        backgroundsHandler.draw(sr, instance, nvg, partialTicks)
        Blur.render(5f)

        drawCurrentView(mouseX, mouseY, partialTicks)

        nvg.setupAndDraw(Runnable { drawNanoVG(sr, instance, nvg, mouseX, mouseY) })
        nvg.setupAndDraw(Runnable { EventRenderNotification().call() })
    }

    private fun drawCurrentView(mouseX: Int, mouseY: Int, partialTicks: Float) {
        if (currentView == null) return

        if (transitionAnimation == null || transitionAnimation!!.isDone) {
            currentView!!.drawScreen(mouseX, mouseY, partialTicks)
            return
        }

        val progress = transitionAnimation!!.valueFloat

        when (transitionType) {
            TransitionType.ZOOM_FROM_LOGO -> {
                val zoomBlur = (1f - progress) * MAX_ZOOM_BLUR
                zoomTransition.wrap(
                    null,
                    Runnable { currentView!!.drawScreen(mouseX, mouseY, partialTicks) },
                    LOGO_PIVOT_X, LOGO_PIVOT_Y, 0f, 0f,
                    progress, progress, false, zoomBlur
                )
            }

            TransitionType.DISSOLVE -> {
                val dissolveBlur = (1f - abs(progress - 0.5f) * 2f) * MAX_DISSOLVE_BLUR
                if (outgoingView != null) {
                    outgoingDissolve.wrap(
                        Runnable { outgoingView!!.drawScreen(mouseX, mouseY, partialTicks) },
                        1.0f - progress, dissolveBlur
                    )
                }
                incomingDissolve.wrap(
                    Runnable { currentView!!.drawScreen(mouseX, mouseY, partialTicks) },
                    progress, dissolveBlur
                )
            }

            else -> currentView!!.drawScreen(mouseX, mouseY, partialTicks)
        }

        if (transitionAnimation!!.isDone) {
            transitionType = TransitionType.NONE
            transitionAnimation = null
            outgoingView = null
        }
    }

    private fun drawNanoVG(sr: ScaledResolution, instance: Shindo, nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
        if (ShindoMeta.BUILD_TYPE === ShindoMeta.Type.DEV) {
            nvg.drawTextWithShadow("DEVELOPMENT TEST BUILD, EXPECT BROKEN STUFF", 15f, (height - 35).toFloat(), -0xdcdd, 10f, 12f, Fonts.SEMIBOLD)
            nvg.drawTextWithShadow(ShindoMeta.VERSION_NUMBER + ", " + ShindoMeta.VERSION_IDENTIFIER + ", " + ShindoMeta.BUILD_TYPE.kind + ", " + ShindoMeta.SITE, 15f, (height - 22).toFloat(), -0xdcdd, 10f, 10f, Fonts.SEMIBOLD)
        }

        menuBar.draw(sr, nvg, mouseX, mouseY, currentView)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val sr = ScaledResolution(mc)

        if (menuBar.mouseClicked(mouseX, mouseY, mouseButton, sr, currentView)) {
            return
        }

        if (currentView != null) {
            currentView!!.mouseClicked(mouseX, mouseY, mouseButton)
        }

        try {
            super.mouseClicked(mouseX, mouseY, mouseButton)
        } catch (ignored: IOException) {
        }
    }

    public override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (currentView != null) {
            currentView!!.mouseReleased(mouseX, mouseY, mouseButton)
        }
    }

    public override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (currentView != null) {
            currentView!!.keyTyped(typedChar, keyCode)
        }
    }

    override fun onGuiClosed() {
        if (currentView != null) {
            currentView!!.onGuiClosed()
        }
    }

    fun getCurrentView(): ShindoScreen? {
        return currentView
    }

    fun setCurrentView(newView: ShindoScreen?) {
        val oldView = this.currentView

        if (oldView != null) {
            oldView.onSceneClosed()
        }

        this.currentView = newView
        this.outgoingView = oldView

        menuBar.onViewChange(oldView, newView)

        if (oldView != null && newView != null) {
            transitionType = if (oldView is SplashFade && newView is MainMenuClassic)
                TransitionType.ZOOM_FROM_LOGO
            else
                TransitionType.DISSOLVE

            transitionAnimation = EaseInOutCubic(TRANSITION_DURATION, 1.0)
        } else {
            transitionType = TransitionType.NONE
            transitionAnimation = null
        }

        if (this.currentView != null) {
            this.currentView!!.initScene()
            this.currentView!!.initGui()
        }
    }

    fun addViews() {
        views.add(BackgroundSelector(this))
        views.add(MainMenuClassic(this))
        views.add(SplashFade(this))
        views.add(UpdateScreen(this))
    }

    fun setView(instance: Shindo) {
        if (!instance.started) {
            setCurrentView(getViewByClass(SplashFade::class.java))
        } else if (instance.isFirstLogin) {
            setCurrentView(getViewByClass(MainMenuClassic::class.java))
        } else {
            if (instance.isUpdateNeeded()) {
                setCurrentView(getViewByClass(UpdateScreen::class.java))
            } else {
                setCurrentView(getViewByClass(MainMenuClassic::class.java))
            }
        }
    }

    fun getViewByClass(clazz: Class<out ShindoScreen>?): ShindoScreen? {
        var clazz = clazz
        if (clazz == null) {
            clazz = MainMenuClassic::class.java
        }
        for (v in views) {
            if (v.javaClass == clazz) {
                return v
            }
        }
        return null
    }

    fun getBackgroundColor(): Color {
        return Color(230, 230, 230, 120)
    }

    companion object {
        lateinit var menuManager: MenuManager

        fun getMenuManager(): MenuManager {
            return menuManager
        }
    }

}