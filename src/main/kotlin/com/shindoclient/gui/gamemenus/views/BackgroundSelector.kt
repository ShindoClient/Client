package com.shindoclient.gui.gamemenus.views

import com.shindoclient.Shindo
import com.shindoclient.gui.gamemenus.MenuManager
import com.shindoclient.gui.gamemenus.ShindoScreen
import com.shindoclient.gui.gamemenus.ViewMenuButton
import com.shindoclient.management.profile.mainmenu.impl.ShaderBackground
import com.shindoclient.gui.gamemenus.elements.ElementBackgroundCard
import com.shindoclient.management.file.FileManager
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.management.profile.mainmenu.BackgroundManager
import com.shindoclient.management.profile.mainmenu.impl.Background
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground
import com.shindoclient.management.profile.mainmenu.impl.PanoramaBackground
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.file.FileUtils.copyFile
import com.shindoclient.utils.file.FileUtils.getExtension
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.utils.render.GridUtils.getGridHeight
import com.shindoclient.utils.render.GridUtils.getGridX
import com.shindoclient.utils.render.GridUtils.getGridY
import com.shindoclient.utils.render.GridUtils.getPossibleColumns
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import org.lwjgl.system.MemoryStack
import org.lwjgl.util.tinyfd.TinyFileDialogs
import java.awt.Color
import java.io.File
import java.io.IOException
import java.util.Locale.getDefault
import java.util.function.Consumer
import kotlin.math.max
import kotlin.math.min


class BackgroundSelector: ShindoScreen {

	private val scroll = Scroll()

	var bm: BackgroundManager
	var instance: Shindo
	var fm: FileManager
	lateinit var sr: ScaledResolution

	var cardWidthDefault: Int = 120
	var cardheightdefault: Int = 65

	var cardWidth: Int = 120
	var cardHeight: Int = 65

	var startX: Int = 20
	var startY: Int = 45
	var padding: Int = 15

	private var columns = 5


	var cardDefault: ArrayList<ElementBackgroundCard> = ArrayList()
	var cardCustom: ArrayList<ElementBackgroundCard> = ArrayList()
	val cardShaders: ArrayList<ElementBackgroundCard> = ArrayList()
	var cardPanorama: ArrayList<ElementBackgroundCard> = ArrayList()

	constructor(parent: MenuManager): super(parent, TranslateText.SELECT_BACKGROUND.getText()) {

		addMenuAction(ViewMenuButton(Lucide.Power, Color.RED, Runnable { mc.shutdown() }))
		addMenuAction(ViewMenuButton(Lucide.SquareArrowRightExit, Color.ORANGE, Runnable { setCurrentView(getViewByClass(null)) }))


		instance = Shindo.getInstance()
		bm = instance.getProfileManager().getBackgroundManager()
		fm = instance.getFileManager()
		for (bg in bm.getBackgrounds()) {
			if (bg is DefaultBackground) {
				if (bg.getId() == 999) {
					cardCustom.add(ElementBackgroundCard(bg, bm, 0f, 0f, cardWidthDefault.toFloat(), cardheightdefault.toFloat(), Lucide.ImagePlus, Runnable { handleCustomClick(fm, bm) }))
				} else {
					cardDefault.add(ElementBackgroundCard(bg, bm, 0f, 0f, cardWidthDefault.toFloat(), cardheightdefault.toFloat(), Runnable { bm.setCurrentBackground(bg) }))
				}
			} else if (bg is PanoramaBackground) {
				cardPanorama.add(ElementBackgroundCard(bg, bm, 0f, 0f, cardWidthDefault.toFloat(), cardheightdefault.toFloat(), Runnable { bm.setCurrentBackground(bg) }))
			} else if (bg is ShaderBackground) {
				cardShaders.add(ElementBackgroundCard(bg, bm, 0f, 0f, cardWidthDefault.toFloat(), cardheightdefault.toFloat(), Runnable { bm.setCurrentBackground(bg) }))
			} else if (bg is CustomBackground) {
				cardCustom.add(ElementBackgroundCard(bg, bm, 0f, 0f, cardWidthDefault.toFloat(), cardheightdefault.toFloat(), Runnable { bm.setCurrentBackground(bg) }, Lucide.Delete, Runnable { deleteCustomBackground(bg) }))
			}
		}
	}


	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance: Shindo = Shindo.getInstance()
		val nvg: NanoVGManager = instance.getNanoVGManager()
		nvg.setupAndDraw(Runnable { drawNanoVG(mouseX, mouseY, sr, instance, nvg) }) // nanovg frame
	}

	private fun drawNanoVG(mouseX: Int, mouseY: Int, sr: ScaledResolution, instance: Shindo, nvg: NanoVGManager) {
		scroll.onScroll()
		scroll.onAnimation()

		cardWidth = (sr.scaledWidth - ((padding * (columns - 1)) + (startX * 2))) / columns
		cardHeight = (cardWidth * cardheightdefault) / cardWidthDefault

		var offY = startY + scroll.getValue()


		nvg.drawTextWithShadow("Wallpaper", startX.toFloat(), offY, -0x1, 5f, 14f, Fonts.MEDIUM)
		offY += 20f
		var index: Int = 0
		for (ec in cardDefault) {
			ec.setPosition(startX + getGridX(index, columns, cardWidth.toFloat(), padding.toFloat()), offY + getGridY(index, columns, cardHeight.toFloat(), padding.toFloat()))
			ec.setSize(cardWidth.toFloat(), cardHeight.toFloat())
			ec.render(nvg, mouseX.toFloat(), mouseY.toFloat())
			index++
		}
		offY += (getGridHeight(cardDefault.size, columns, cardHeight, padding) + padding).toFloat()

		nvg.drawTextWithShadow("Panorama", startX.toFloat(), offY, -0x1, 5f, 14f, Fonts.MEDIUM)
		offY += 20f
		index = 0
		for (ec in cardPanorama) {
			ec.setPosition(startX + getGridX(index, columns, cardWidth.toFloat(), padding.toFloat()), offY + getGridY(index, columns, cardHeight.toFloat(), padding.toFloat()))
			ec.setSize(cardWidth.toFloat(), cardHeight.toFloat())
			ec.render(nvg, mouseX.toFloat(), mouseY.toFloat())
			index++
		}
		offY += (getGridHeight(cardPanorama.size, columns, cardHeight, padding) + padding).toFloat()

		nvg.drawTextWithShadow("GLSL Shaders", startX.toFloat(), offY, -0x1, 5f, 14f, Fonts.MEDIUM)
		offY += 20f
		index = 0
		for (ec in cardShaders) {
			ec.setPosition(startX + getGridX(index, columns, cardWidth.toFloat(), padding.toFloat()), offY + getGridY(index, columns, cardHeight.toFloat(), padding.toFloat()))
			ec.setSize(cardWidth.toFloat(), cardHeight.toFloat())
			ec.render(nvg, mouseX.toFloat(), mouseY.toFloat())
			index++
		}
		offY += (getGridHeight(cardShaders.size, columns, cardHeight, padding) + padding).toFloat()

		nvg.drawTextWithShadow("Custom", startX.toFloat(), offY, -0x1, 5f, 14f, Fonts.MEDIUM)
		offY += 20f
		index = 0
		for (ec in cardCustom) {
			ec.setPosition(startX + getGridX(index, columns, cardWidth.toFloat(), padding.toFloat()), offY + getGridY(index, columns, cardHeight.toFloat(), padding.toFloat()))
			ec.setSize(cardWidth.toFloat(), cardHeight.toFloat())
			ec.render(nvg, mouseX.toFloat(), mouseY.toFloat())
			index++
		}

		offY += getGridHeight(cardCustom.size, columns, cardHeight, padding).toFloat()

		scroll.setMaxScroll(max(0f, ((offY - scroll.getValue()) + startY) - sr.scaledHeight))
	}
	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		ArrayList<ElementBackgroundCard?>(cardDefault).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
		ArrayList<ElementBackgroundCard?>(cardPanorama).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
		ArrayList<ElementBackgroundCard?>(cardShaders).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
		ArrayList<ElementBackgroundCard?>(cardCustom).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
	}

	override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
		ArrayList<ElementBackgroundCard?>(cardDefault).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
		ArrayList<ElementBackgroundCard?>(cardPanorama).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
		ArrayList<ElementBackgroundCard?>(cardShaders).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
		ArrayList<ElementBackgroundCard?>(cardCustom).forEach(Consumer { ec: ElementBackgroundCard? -> ec!!.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton) })
	}

	fun handleCustomClick(fm: FileManager, bm: BackgroundManager) {
		runAsync {
			val file = selectImageFile()
			if (file == null || !file.exists()) return@runAsync

			val bgCacheDir = File(fm.getCacheDir(), "background")
			if (!bgCacheDir.exists()) bgCacheDir.mkdirs()

			val ext = getExtension(file)!!.lowercase(getDefault())
			if (ext == "png" || ext == "jpg" || ext == "jpeg") {
				val destFile = File(bgCacheDir, file.getName())

				try {
					copyFile(file, destFile)
					mc.addScheduledTask({
						bm.addCustomBackground(destFile)
						var addedBG: CustomBackground? = null
						for (backs in bm.getBackgrounds()) {
							if (backs is CustomBackground) {
								if (backs.getImage() == destFile) {
									addedBG = backs
								}
							}
						}
						if (addedBG == null) return@addScheduledTask
						val theAddedBG = addedBG

						val newCard = ElementBackgroundCard(addedBG, bm, 0f, 0f, cardWidthDefault.toFloat(), cardheightdefault.toFloat(), { bm.setCurrentBackground(theAddedBG) }, Lucide.Delete, { deleteCustomBackground(theAddedBG) })
						if (cardCustom.isNotEmpty()) {
							cardCustom.add(cardCustom.size - 1, newCard)
						} else {
							cardCustom.add(newCard)
						}
					})
				} catch (e: IOException) {
					e.printStackTrace()
				}
			} else if (ext == "glsl") {
				try {
					val destFile = File(bgCacheDir, file.getName()).getCanonicalFile()
					if (file.getCanonicalFile() != destFile) {
						copyFile(file, destFile)
					}

					Minecraft.getMinecraft().addScheduledTask {
						for (background in bm.getBackgrounds()) {
							if (false && (background as ShaderBackground).getImage().getAbsoluteFile().equals(destFile.getAbsoluteFile())) {
								return@addScheduledTask
							}
						}
						bm.addShaderBackground(destFile)
						var addedBackground: ShaderBackground? = null
						for (background in bm.getBackgrounds()) {
							if (background is ShaderBackground && (background as ShaderBackground).getImage().getAbsoluteFile().equals(destFile.getAbsoluteFile())) {
								addedBackground = background as ShaderBackground
								break
							}
						}
						if (addedBackground == null) return@addScheduledTask

						val selectedBackground = addedBackground
						val newCard = ElementBackgroundCard(selectedBackground, bm, 0f, 0f, cardWidthDefault.toFloat(), cardheightdefault.toFloat(), Runnable { bm.setCurrentBackground(selectedBackground) })
						cardShaders.add(newCard)
					}
				} catch (e: IOException) {
					e.printStackTrace()
				}
			}
		}
	}

	fun deleteCustomBackground(bg: Background?) {
		if (bm.getCurrentBackground() == bg) {
			bm.setCurrentBackground(bm.getBackgroundById(0))
		}

		cardCustom.removeIf { ec: ElementBackgroundCard? -> ec!!.getBg() === bg }

		bm.removeCustomBackground((bg as CustomBackground?)!!)
	}

	override fun initGui() {
		sr = ScaledResolution(mc)
		columns = min(max(getPossibleColumns(sr.scaledWidth.toFloat(), cardWidthDefault.toFloat(), padding.toFloat()), 1), 5)
		super.initGui()
	}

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
				val filters = stack.mallocPointer(4)
				filters.put(stack.UTF8("*.png"))
				filters.put(stack.UTF8("*.jpg"))
				filters.put(stack.UTF8("*.jpeg"))
				filters.put(stack.UTF8("*.glsl"))
				filters.flip()

				val title = stack.UTF8("Select Background")
				val defaultPath = stack.UTF8("")
				val description = stack.UTF8("Background Files (*.png, *.jpg, *.jpeg, *.glsl)")
				path = TinyFileDialogs.tinyfd_openFileDialog(title, defaultPath, filters, description, false)
			}
		} catch (e: Exception) {
			e.printStackTrace()
		}

		return if (path != null) File(path) else null
	}
}
