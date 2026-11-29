package com.shindoclient.gui.mainmenu

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import eu.shoroa.contrib.render.Blur
import com.shindoclient.ShindoMeta
import net.minecraft.client.gui.GuiScreen
import com.shindoclient.events.impl.EventRenderNotification
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.gui.mainmenu.impl.MainScene
import com.shindoclient.utils.Sound
import com.shindoclient.gui.mainmenu.impl.welcome.AccentColorSelectScene
import com.shindoclient.gui.mainmenu.impl.welcome.ThemeSelectScene
import com.shindoclient.gui.mainmenu.impl.welcome.LanguageSelectScene
import com.shindoclient.gui.mainmenu.impl.welcome.LastMessageScene
import com.shindoclient.gui.mainmenu.impl.UpdateScene
import org.lwjgl.nanovg.NanoVG
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground
import com.shindoclient.gui.mainmenu.widget.WidgetMenuIconButton
import com.shindoclient.gui.mainmenu.impl.BackgroundScene
import com.shindoclient.gui.mainmenu.impl.welcome.WelcomeMessageScene
import com.shindoclient.animation.normal.Direction
import com.shindoclient.types.Color
import com.shindoclient.types.Rect
import com.shindoclient.types.Size
import org.lwjgl.input.Mouse
import java.io.IOException
import java.util.ArrayList

class GuiGlideMainMenu : GuiScreen() {
    private var currentScene: MainMenuScene? = null

    private val closeFocusAnimation = SimpleAnimation()
    private val backgroundSelectFocusAnimation = SimpleAnimation()
    private val backgroundAnimations = arrayOfNulls<SimpleAnimation>(2)

    private val scenes = ArrayList<MainMenuScene>()
    var soundPlayed: Boolean = false

    private var fadeIconAnimation: Animation? = null
    private var fadeBackgroundAnimation: Animation? = null

    private val screenRect = Rect()
    private val backgroundRect = Rect()
    private val backgroundSize = Size()

    private val backgroundsButton = WidgetMenuIconButton(Fonts.LEGACYICON, LegacyIcon.IMAGE, Color(0x7837FF37), 0f, 0f, 22f, 22f, Runnable {
        if (this.getCurrentScene() != getSceneByClass(BackgroundScene::class.java)) this.setCurrentScene(this.getSceneByClass(BackgroundScene::class.java))
    })

    private val closeButton = WidgetMenuIconButton(Fonts.LEGACYICON, LegacyIcon.X, Color(0x78FF3737), 0f, 0f, 22f, 22f, Runnable {
        mc.shutdown()
    })

    init {
        val instance: Shindo = Shindo.Companion.getInstance()

        for (i in backgroundAnimations.indices) {
            backgroundAnimations[i] = SimpleAnimation()
        }

        scenes.add(MainScene(this))
        scenes.add(BackgroundScene(this))
        scenes.add(WelcomeMessageScene(this))
        scenes.add(ThemeSelectScene(this))
        scenes.add(LanguageSelectScene(this))
        scenes.add(AccentColorSelectScene(this))
        scenes.add(LastMessageScene(this))
        scenes.add(UpdateScene(this))

        if (instance.isFirstLogin()) {
            currentScene = getSceneByClass(WelcomeMessageScene::class.java)
        } else {
            if (instance.getUpdateNeeded()) {
                currentScene = getSceneByClass(UpdateScene::class.java)
            } else {
                currentScene = getSceneByClass(MainScene::class.java)
            }
        }
    }

    override fun initGui() {
        currentScene!!.initGui()
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)

        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val isFirstLogin = instance.isFirstLogin()

        backgroundAnimations[0]!!.setAnimation(Mouse.getX().toFloat(), 16.0)
        backgroundAnimations[1]!!.setAnimation(Mouse.getY().toFloat(), 16.0)

        screenRect.set(-21 + backgroundAnimations[0]!!.getValue() / 90, backgroundAnimations[1]!!.getValue() * -1 / 90, (sr.getScaledWidth() + 21).toFloat(), (sr.getScaledHeight() + 20).toFloat())

        nvg.setupAndDraw(Runnable {
            val currentBackground = instance.getProfileManager().getBackgroundManager().getCurrentBackground()
            if (currentBackground is DefaultBackground) {
                val bg = currentBackground
                if (nvg.getAssetManager().loadImage(nvg.getContext(), bg.getImage())) {
                    nvg.imageSize(nvg.getAssetManager().getImage(bg.getImage()), backgroundSize)
                    Rect.Companion.cover(backgroundSize, screenRect, backgroundRect)

                    nvg.drawImage(bg.getImage(), backgroundRect)
                }
            } else if (currentBackground is CustomBackground) {
                val bg = currentBackground
                if (nvg.getAssetManager().loadImage(nvg.getContext(), bg.getImage())) {
                    nvg.imageSize(nvg.getAssetManager().getImage(bg.getImage()), backgroundSize)
                    Rect.Companion.cover(backgroundSize, screenRect, backgroundRect)

                    nvg.drawImage(bg.getImage(), backgroundRect)
                }
            }
        })

        Blur.render(5f)

        nvg.setupAndDraw(Runnable {
            drawNanoVG(sr, instance, nvg)
            if (!isFirstLogin) {
                drawButtons(mouseX, mouseY, sr, nvg)
            }
        })

        if (currentScene != null) {
            currentScene!!.drawScreen(mouseX, mouseY, partialTicks)
        }

        if (fadeBackgroundAnimation == null || (fadeBackgroundAnimation != null && !fadeBackgroundAnimation!!.isDone(Direction.FORWARDS))) {
            nvg.setupAndDraw(Runnable { drawSplashScreen(sr, nvg) })
            if (!soundPlayed) {
                Sound.Companion.play("shindo/audio/start.wav", true)
                soundPlayed = true
            }
        }

        nvg.setupAndDraw(Runnable {
            EventRenderNotification().call()
        })

        super.drawScreen(mouseX, mouseY, partialTicks)
    }

    private fun drawNanoVG(sr: ScaledResolution, instance: Shindo, nvg: NanoVGManager) {
        val copyright = "Copyright Mojang AB. Do not distribute!"
        nvg.drawBlurredText(copyright, sr.getScaledWidth() - (nvg.getTextWidth(copyright, 9f, Fonts.REGULAR)) - 4, (sr.getScaledHeight() - 12).toFloat(), java.awt.Color.BLACK, 4f, 9f, NanoVG.NVG_ALIGN_LEFT or NanoVG.NVG_ALIGN_TOP, Fonts.REGULAR)
        nvg.drawText(copyright, sr.getScaledWidth() - (nvg.getTextWidth(copyright, 9f, Fonts.REGULAR)) - 4, (sr.getScaledHeight() - 12).toFloat(), java.awt.Color.WHITE, 9f, Fonts.REGULAR)
        nvg.drawBlurredText("GlideClient v" + ShindoMeta.VERSION_NUMBER, 4f, (sr.getScaledHeight() - 12).toFloat(), java.awt.Color.BLACK, 4f, 9f, NanoVG.NVG_ALIGN_LEFT or NanoVG.NVG_ALIGN_TOP, Fonts.REGULAR)
        nvg.drawText("GlideClient v" + ShindoMeta.VERSION_NUMBER, 4f, (sr.getScaledHeight() - 12).toFloat(), java.awt.Color.WHITE, 9f, Fonts.REGULAR)
    }

    private fun drawButtons(mouseX: Int, mouseY: Int, sr: ScaledResolution, nvg: NanoVGManager) {
        closeButton.setPosition((sr.getScaledWidth() - 28).toFloat(), 6f)
        backgroundsButton.setPosition((sr.getScaledWidth() - 28 - 28).toFloat(), 6f)

        closeButton.render(nvg, mouseX.toFloat(), mouseY.toFloat())
        backgroundsButton.render(nvg, mouseX.toFloat(), mouseY.toFloat())
    }

    private fun drawSplashScreen(sr: ScaledResolution, nvg: NanoVGManager) {
        if (fadeIconAnimation == null) {
            fadeIconAnimation = DecelerateAnimation(100, 1.0)
            fadeIconAnimation!!.setDirection(Direction.FORWARDS)
            fadeIconAnimation!!.reset()
        }

        if (fadeIconAnimation != null) {
            if (fadeIconAnimation!!.isDone(Direction.FORWARDS) && fadeBackgroundAnimation == null) {
                fadeBackgroundAnimation = DecelerateAnimation(500, 1.0)
                fadeBackgroundAnimation!!.setDirection(Direction.FORWARDS)
                fadeBackgroundAnimation!!.reset()
            }

            nvg.drawRect(0f, 0f, sr.getScaledWidth().toFloat(), sr.getScaledHeight()
                .toFloat(), java.awt.Color(0, 0, 0, if (fadeBackgroundAnimation != null) (255 - (fadeBackgroundAnimation!!.getValue() * 255)).toInt() else 255))
            nvg.drawCenteredText(LegacyIcon.SHINDO, (sr.getScaledWidth() / 2).toFloat(), (sr.getScaledHeight() / 2) - (nvg.getTextHeight(LegacyIcon.SHINDO, 130f, Fonts.LEGACYICON) / 2) - 1, java.awt.Color(255, 255, 255, (255 - (fadeIconAnimation!!.getValue() * 255)).toInt()), 130f, Fonts.LEGACYICON)
        }
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val sr = ScaledResolution(mc)

        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val isFirstLogin = instance.isFirstLogin()

        if (!isFirstLogin) {
            closeButton.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
            backgroundsButton.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
        }

        currentScene!!.mouseClicked(mouseX, mouseY, mouseButton)
        try {
            super.mouseClicked(mouseX, mouseY, mouseButton)
        } catch (e: IOException) {
        }
    }

    public override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (!Shindo.Companion.getInstance().isFirstLogin()) {
            closeButton.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
            backgroundsButton.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
        }

        currentScene!!.mouseReleased(mouseX, mouseY, mouseButton)
    }

    public override fun keyTyped(typedChar: Char, keyCode: Int) {
        currentScene!!.keyTyped(typedChar, keyCode)
    }

    @Throws(IOException::class) override fun handleInput() {
        super.handleInput()
    }

    override fun onGuiClosed() {
        currentScene!!.onGuiClosed()
    }

    fun getCurrentScene(): MainMenuScene? {
        return currentScene
    }

    fun setCurrentScene(currentScene: MainMenuScene?) {
        if (this.currentScene != null) {
            this.currentScene!!.onSceneClosed()
        }

        this.currentScene = currentScene

        if (this.currentScene != null) {
            this.currentScene!!.initScene()
        }
    }

    val isDoneBackgroundAnimation: Boolean
        get() = fadeBackgroundAnimation != null && fadeBackgroundAnimation!!.isDone(Direction.FORWARDS)

    fun getSceneByClass(clazz: Class<out MainMenuScene?>?): MainMenuScene? {
        for (s in scenes) {
            if (s.javaClass == clazz) {
                return s
            }
        }

        return null
    }

    val backgroundColor: Color
        get() = java.awt.Color(230, 230, 230, 120)
}