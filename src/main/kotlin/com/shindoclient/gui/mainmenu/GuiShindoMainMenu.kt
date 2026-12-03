package com.shindoclient.gui.mainmenu

import com.shindoclient.Shindo
import com.shindoclient.ShindoMeta
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.events.impl.EventRenderNotification
import com.shindoclient.gui.mainmenu.impl.BackgroundScene
import com.shindoclient.gui.mainmenu.impl.MainScene
import com.shindoclient.gui.mainmenu.impl.UpdateScene
import com.shindoclient.gui.mainmenu.impl.welcome.*
import com.shindoclient.gui.mainmenu.widget.WidgetMenuIconButton
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.management.nanovg.font.Shinconic
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground
import com.shindoclient.types.Color
import com.shindoclient.types.Rect
import com.shindoclient.types.Size
import com.shindoclient.utils.Sound
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.ScaledResolution
import org.lwjgl.input.Mouse
import org.lwjgl.nanovg.NanoVG
import java.io.IOException

class GuiShindoMainMenu : GuiScreen() {
    private var currentScene: MainMenuScene?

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

    private val backgroundsButton = WidgetMenuIconButton(Fonts.LUCIDE, Lucide.IMAGE, Color(0x7837FF37), 0f, 0f, 22f, 22f, Runnable {
        if (this.getCurrentScene() != getSceneByClass(BackgroundScene::class.java)) this.setCurrentScene(this.getSceneByClass(BackgroundScene::class.java))
    })

    private val closeButton = WidgetMenuIconButton(Fonts.LUCIDE, Lucide.X, Color(0x78FF3737), 0f, 0f, 22f, 22f, Runnable {
        mc.shutdown()
    })

    init {
        val instance: Shindo = Shindo.getInstance()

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

        currentScene = if (instance.isFirstLogin) {
            getSceneByClass(WelcomeMessageScene::class.java)
        } else {
            if (instance.isUpdateNeeded()) {
                getSceneByClass(UpdateScene::class.java)
            } else {
                getSceneByClass(MainScene::class.java)
            }
        }
    }

    override fun initGui() {
        currentScene!!.initGui()
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)

        val instance: Shindo = Shindo.getInstance()
        val nvg = instance.getNanoVGManager()
        val isFirstLogin = instance.isFirstLogin

        backgroundAnimations[0]!!.setAnimation(Mouse.getX().toFloat(), 16.0)
        backgroundAnimations[1]!!.setAnimation(Mouse.getY().toFloat(), 16.0)

        screenRect[-21 + backgroundAnimations[0]!!.value / 90, backgroundAnimations[1]!!.value * -1 / 90, (sr.scaledWidth + 21).toFloat()] = (sr.scaledHeight + 20).toFloat()

        nvg.setupAndDraw(Runnable {
            val currentBackground = instance.getProfileManager().getBackgroundManager().getCurrentBackground()
            if (currentBackground is DefaultBackground) {
                val bg = currentBackground
                if (nvg.getAssetManager().loadImage(nvg.getContext(), bg.getImage())) {
                    nvg.imageSize(nvg.getAssetManager().getImage(bg.getImage()), backgroundSize)
                    Rect.cover(backgroundSize, screenRect, backgroundRect)

                    nvg.drawImage(bg.getImage(), backgroundRect)
                }
            } else if (currentBackground is CustomBackground) {
                val bg = currentBackground
                if (nvg.getAssetManager().loadImage(nvg.getContext(), bg.getImage())) {
                    nvg.imageSize(nvg.getAssetManager().getImage(bg.getImage()), backgroundSize)
                    Rect.cover(backgroundSize, screenRect, backgroundRect)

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
                Sound.play("shindo/audio/start.wav", true)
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
        nvg.drawBlurredText(copyright, sr.scaledWidth - (nvg.getTextWidth(copyright, 9f, Fonts.REGULAR)) - 4, (sr.scaledHeight - 12).toFloat(), java.awt.Color.BLACK, 4f, 9f, NanoVG.NVG_ALIGN_LEFT or NanoVG.NVG_ALIGN_TOP, Fonts.REGULAR)
        nvg.drawText(copyright, sr.scaledWidth - (nvg.getTextWidth(copyright, 9f, Fonts.REGULAR)) - 4, (sr.scaledHeight - 12).toFloat(), java.awt.Color.WHITE, 9f, Fonts.REGULAR)
        nvg.drawBlurredText("GlideClient v" + ShindoMeta.VERSION_NUMBER, 4f, (sr.scaledHeight - 12).toFloat(), java.awt.Color.BLACK, 4f, 9f, NanoVG.NVG_ALIGN_LEFT or NanoVG.NVG_ALIGN_TOP, Fonts.REGULAR)
        nvg.drawText("GlideClient v" + ShindoMeta.VERSION_NUMBER, 4f, (sr.scaledHeight - 12).toFloat(), java.awt.Color.WHITE, 9f, Fonts.REGULAR)
    }

    private fun drawButtons(mouseX: Int, mouseY: Int, sr: ScaledResolution, nvg: NanoVGManager) {
        closeButton.setPosition((sr.scaledWidth - 28).toFloat(), 6f)
        backgroundsButton.setPosition((sr.scaledWidth - 28 - 28).toFloat(), 6f)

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

            nvg.drawRect(0f, 0f, sr.scaledWidth.toFloat(), sr.scaledHeight
                .toFloat(), java.awt.Color(0, 0, 0, if (fadeBackgroundAnimation != null) (255 - (fadeBackgroundAnimation!!.getValue() * 255)).toInt() else 255))
            nvg.drawCenteredText(Shinconic.SHINDO, (sr.scaledWidth / 2).toFloat(), (sr.scaledHeight / 2) - (nvg.getTextHeight(Shinconic.SHINDO, 130f, Fonts.SHINCONIC) / 2) - 1, java.awt.Color(255, 255, 255, (255 - (fadeIconAnimation!!.getValue() * 255)).toInt()), 130f, Fonts.SHINCONIC)
        }
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val sr = ScaledResolution(mc)

        val instance: Shindo = Shindo.getInstance()
        val nvg = instance.getNanoVGManager()
        val isFirstLogin = instance.isFirstLogin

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
        if (!Shindo.getInstance().isFirstLogin) {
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

        this.currentScene?.onSceneClosed()

        this.currentScene = currentScene

        this.currentScene?.initScene()

    }

    fun isDoneBackgroundAnimation(): Boolean {
        return fadeBackgroundAnimation != null && fadeBackgroundAnimation!!.isDone(Direction.FORWARDS)
    }

    fun getSceneByClass(clazz: Class<out MainMenuScene>?): MainMenuScene? {
        for (s in scenes) {
            if (s.javaClass == clazz) {
                return s
            }
        }

        return null
    }

    fun getBackgroundColor(): java.awt.Color {
        return java.awt.Color(230, 230, 230, 120)
    }
}