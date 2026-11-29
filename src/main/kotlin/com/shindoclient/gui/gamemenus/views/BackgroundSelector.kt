package com.shindoclient.gui.gamemenus.views

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.Multithreading
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.management.profile.mainmenu.BackgroundManager
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground
import com.shindoclient.management.profile.mainmenu.impl.PanoramaBackground
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground
import com.shindoclient.management.profile.mainmenu.impl.Background
import com.shindoclient.gui.gamemenus.MenuManager
import com.shindoclient.gui.gamemenus.GlideScreen
import com.shindoclient.gui.gamemenus.ViewMenuButton
import com.shindoclient.gui.gamemenus.elements.ElementBackgroundCard
import com.shindoclient.utils.render.GridUtils
import org.lwjgl.system.MemoryStack
import org.lwjgl.util.tinyfd.TinyFileDialogs
import com.shindoclient.management.file.FileManager
import com.shindoclient.utils.file.FileUtils
import java.awt.Color
import java.io.File
import java.io.IOException
import java.lang.Exception
import java.util.ArrayList
import java.util.Locale
import java.util.function.Consumer
import kotlin.math.max
import kotlin.math.min

class BackgroundSelector(parent: MenuManager?) : GlideScreen(parent, TranslateText.SELECT_BACKGROUND.getText()) {
    private val scroll = Scroll()

    var bm: BackgroundManager
    var instance: Shindo
    var fm: FileManager
    var sr: ScaledResolution? = null

    var cardWidthDefault: Int = 120
    var cardheightdefault: Int = 65

    var cardWidth: Int = 120
    var cardHeight: Int = 65

    var startX: Int = 20
    var startY: Int = 45
    var padding: Int = 15

    private var columns = 5


    var cardDefault: ArrayList<ElementBackgroundCard> = ArrayList<ElementBackgroundCard>()
    var cardCustom: ArrayList<ElementBackgroundCard> = ArrayList<ElementBackgroundCard>()
    var cardPanorama: ArrayList<ElementBackgroundCard> = ArrayList<ElementBackgroundCard>()

    init {
        addMenuAction(ViewMenuButton(Icons.POWER_24, Color.RED, Runnable { System.exit(0) }))
        addMenuAction(ViewMenuButton(Icons.ARROW_EXIT_20, Color.ORANGE, Runnable { setCurrentView(getViewByClass(null)) }))


        instance = Shindo.Companion.getInstance()
        bm = instance.getProfileManager().getBackgroundManager()
        fm = instance.getFileManager()
        for (bg in bm.getBackgrounds()) {
            if (bg is DefaultBackground) {
                if (bg.getId() == 999) {
                    cardCustom.add(
                        ElementBackgroundCard(
                            bg, bm,
                            0f, 0f,
                            cardWidthDefault.toFloat(), cardheightdefault.toFloat(),
                            Icons.IMAGE_ADD_20,
                            Runnable { handleCustomClick(fm, bm) }
                        )
                    )
                } else {
                    cardDefault.add(
                        ElementBackgroundCard(
                            bg, bm,
                            0f, 0f,
                            cardWidthDefault.toFloat(), cardheightdefault.toFloat(),
                            Runnable { bm.setCurrentBackground(bg) }
                        )
                    )
                }
            } else if (bg is PanoramaBackground) {
                cardPanorama.add(
                    ElementBackgroundCard(
                        bg, bm,
                        0f, 0f,
                        cardWidthDefault.toFloat(), cardheightdefault.toFloat(),
                        Runnable { bm.setCurrentBackground(bg) }
                    )
                )
            } else if (bg is CustomBackground) {
                cardCustom.add(
                    ElementBackgroundCard(
                        bg, bm,
                        0f, 0f,
                        cardWidthDefault.toFloat(), cardheightdefault.toFloat(),
                        Runnable { bm.setCurrentBackground(bg) },
                        Icons.DELETE_20,
                        Runnable { deleteCustomBackground(bg) }
                    )
                )
            }
        }
    }


    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        nvg.setupAndDraw(Runnable { drawNanoVG(mouseX, mouseY, sr!!, instance, nvg) }) // nanovg frame
    }

    private fun drawNanoVG(mouseX: Int, mouseY: Int, sr: ScaledResolution, instance: Shindo, nvg: NanoVGManager) {
        scroll.onScroll()
        scroll.onAnimation()

        cardWidth = (sr.getScaledWidth() - ((padding * (columns - 1)) + (startX * 2))) / columns
        cardHeight = (cardWidth * cardheightdefault) / cardWidthDefault

        var offY = startY + scroll.getValue()
        var index: Int


        nvg.drawTextWithShadow("Wallpaper", startX.toFloat(), offY, -0x1, 5f, 14f, Fonts.MEDIUM)
        offY += 20f
        index = 0
        for (ec in cardDefault) {
            ec.setPosition(startX + GridUtils.getGridX(index, columns, cardWidth.toFloat(), padding.toFloat()), offY + GridUtils.getGridY(index, columns, cardHeight.toFloat(), padding.toFloat()))
            ec.setSize(cardWidth.toFloat(), cardHeight.toFloat())
            ec.render(nvg, mouseX.toFloat(), mouseY.toFloat())
            index++
        }
        offY += (GridUtils.getGridHeight(cardDefault.size, columns, cardHeight, padding) + padding).toFloat()

        nvg.drawTextWithShadow("Panorama", startX.toFloat(), offY, -0x1, 5f, 14f, Fonts.MEDIUM)
        offY += 20f
        index = 0
        for (ec in cardPanorama) {
            ec.setPosition(startX + GridUtils.getGridX(index, columns, cardWidth.toFloat(), padding.toFloat()), offY + GridUtils.getGridY(index, columns, cardHeight.toFloat(), padding.toFloat()))
            ec.setSize(cardWidth.toFloat(), cardHeight.toFloat())
            ec.render(nvg, mouseX.toFloat(), mouseY.toFloat())
            index++
        }
        offY += (GridUtils.getGridHeight(cardPanorama.size, columns, cardHeight, padding) + padding).toFloat()

        nvg.drawTextWithShadow("Custom", startX.toFloat(), offY, -0x1, 5f, 14f, Fonts.MEDIUM)
        offY += 20f
        index = 0
        for (ec in cardCustom) {
            ec.setPosition(startX + GridUtils.getGridX(index, columns, cardWidth.toFloat(), padding.toFloat()), offY + GridUtils.getGridY(index, columns, cardHeight.toFloat(), padding.toFloat()))
            ec.setSize(cardWidth.toFloat(), cardHeight.toFloat())
            ec.render(nvg, mouseX.toFloat(), mouseY.toFloat())
            index++
        }

        offY += GridUtils.getGridHeight(cardCustom.size, columns, cardHeight, padding).toFloat()

        scroll.setMaxScroll(max(0f, ((offY - scroll.getValue()) + startY) - sr.getScaledHeight()))
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        ArrayList<ElementBackgroundCard?>(cardDefault).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
        ArrayList<ElementBackgroundCard?>(cardPanorama).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
        ArrayList<ElementBackgroundCard?>(cardCustom).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
    }

    override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        ArrayList<ElementBackgroundCard?>(cardDefault).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
        ArrayList<ElementBackgroundCard?>(cardPanorama).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
        ArrayList<ElementBackgroundCard?>(cardCustom).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
    }

    fun handleCustomClick(fm: FileManager, bm: BackgroundManager) {
        Multithreading.runAsync(Runnable {
            val file: File? = selectImageFile()
            if (file == null || !file.exists()) return@runAsync

            val bgCacheDir = File(fm.getCacheDir(), "background")
            if (!bgCacheDir.exists()) bgCacheDir.mkdirs()

            val ext = FileUtils.getExtension(file).lowercase(Locale.getDefault())
            if (ext == "png" || ext == "jpg" || ext == "jpeg") {
                val destFile = File(bgCacheDir, file.getName())

                try {
                    FileUtils.copyFile(file, destFile)
                    bm.addCustomBackground(destFile)

                    var addedBG: CustomBackground? = null
                    for (backs in bm.getBackgrounds()) {
                        if (backs is CustomBackground) {
                            if (backs.getImage() == destFile) {
                                addedBG = backs
                            }
                        }
                    }

                    if (addedBG == null) return@runAsync
                    val theAddedBG = addedBG

                    val newCard = ElementBackgroundCard(
                        addedBG, bm,
                        0f, 0f,
                        cardWidthDefault.toFloat(), cardheightdefault.toFloat(),
                        Runnable { bm.setCurrentBackground(theAddedBG) },
                        Icons.DELETE_20,
                        Runnable { deleteCustomBackground(theAddedBG) }
                    )

                    if (!cardCustom.isEmpty()) {
                        cardCustom.add(cardCustom.size - 1, newCard)
                    } else {
                        cardCustom.add(newCard)
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        })
    }

    fun deleteCustomBackground(bg: Background?) {
        if (bm.getCurrentBackground() == bg) {
            bm.setCurrentBackground(bm.getBackgroundById(0))
        }

        cardCustom.removeIf { ec: ElementBackgroundCard? -> ec!!.getBg() === bg }

        bm.removeCustomBackground(bg as CustomBackground?)
    }

    override fun initGui() {
        sr = ScaledResolution(mc)
        columns = min(max(GridUtils.getPossibleColumns(sr!!.getScaledWidth().toFloat(), cardWidthDefault.toFloat(), padding.toFloat()), 1), 5)
        super.initGui()
    }

    companion object {
        /*
     * if given the option to do this all again
     * i think id just kill myself instead
     * imagine having to manually patch tinyfd
     * and then face your own stupidity of having a folder inside the zip instead of the stuff at root :)
     * i guess this is a criticism of mac os too
     */
        fun selectImageFile(): File? {
            var path: String? = null

            try {
                MemoryStack.stackPush().use { stack ->
                    val filters = stack.mallocPointer(3)
                    filters.put(stack.UTF8("*.png"))
                    filters.put(stack.UTF8("*.jpg"))
                    filters.put(stack.UTF8("*.jpeg"))
                    filters.flip()

                    val title = stack.UTF8("Select Wallpaper Image")
                    val defaultPath = stack.UTF8("")
                    val description = stack.UTF8("Image Files (*.png, *.jpg, *.jpeg)")
                    path = TinyFileDialogs.tinyfd_openFileDialog(
                        title,
                        defaultPath,
                        filters,
                        description,
                        false
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return if (path != null) File(path) else null
        }
    }
}
