package com.shindoclient.management.notification

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.gui.GuiGameMenu
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.MacOSUtils
import com.shindoclient.utils.transferable.FileTransferable
import com.shindoclient.utils.transferable.ImageTransferable
import net.minecraft.client.gui.GuiChat
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.inventory.GuiContainer
import net.minecraft.util.ResourceLocation
import net.minecraft.util.Util
import java.awt.Toolkit
import java.io.File
import java.util.*
import java.util.concurrent.LinkedBlockingQueue
import javax.imageio.ImageIO
import kotlin.concurrent.Volatile

class NotificationManager {
	private val SCREENSHOT_RECALL_WINDOW_MS = 60000L

	private val notifications = LinkedBlockingQueue<Notification>()
	private val handler: NotificationHandler

	@Volatile private var lastScreenshotFile: File? = null
	@Volatile private var lastScreenshotTime: Long = 0
	@Volatile private var screenshotMoveNoticeShown = false

	init {
		this.handler = NotificationHandler(notifications)
		getInstance().getEventManager().register(handler)
		this.screenshotMoveNoticeShown = getScreenshotNoticeFlagFile().exists()
	}

	fun post(title: TranslateText, message: TranslateText, type: NotificationType) {
		notifications.add(Notification(title, message, type))
	}

	fun post(title: String, message: String, type: NotificationType) {
		notifications.add(Notification(title, message, type))
	}

	fun post(title: String, message: String, type: NotificationType, buttons: MutableList<NotificationButton?>) {
		notifications.add(Notification(title, message, type, buttons))
	}

	fun post(title: String, message: String, iconImage: ResourceLocation?) {
		notifications.add(Notification(title, message, iconImage))
	}

	fun postScreenshot(screenshotFile: File?) {
		if (screenshotFile == null) {
			return
		}
		this.lastScreenshotFile = screenshotFile
		this.lastScreenshotTime = System.currentTimeMillis()
		enqueueScreenshotNotification(screenshotFile)

		if (!screenshotMoveNoticeShown) {
			screenshotMoveNoticeShown = true
			markScreenshotNoticeShown()
			post("Screenshots have moved", "Open chat to access the tools you expect", NotificationType.INFO)
		}
	}

	private fun getScreenshotNoticeFlagFile(): File {
		val fileManager = getInstance().getFileManager()
		val screenshotCacheDir = File(fileManager.getCacheDir(), "screenshot")
		return File(screenshotCacheDir, "notice_shown")
	}

	private fun markScreenshotNoticeShown() {
		try {
			val flag = getScreenshotNoticeFlagFile()
			if (flag.getParentFile() != null && !flag.getParentFile().exists()) {
				flag.getParentFile().mkdirs()
			}
			flag.createNewFile()
		} catch (e: Exception) {
			e.printStackTrace()
		}
	}

	private fun enqueueScreenshotNotification(screenshotFile: File) {
		val copyBtnHolder = arrayOfNulls<NotificationButton>(1)
		copyBtnHolder[0] = NotificationButton("Copy", Runnable {
			copyScreenshotToClipboard(screenshotFile)
			copyBtnHolder[0]!!.setLabel("Copied!")
		}, false)

		val openBtn = NotificationButton("Open", Runnable {
			getInstance().getModMenu().openScreenshot(screenshotFile)
		}, true)

		notifications.add(Notification("", "", NotificationType.INFO, screenshotFile, mutableListOf(copyBtnHolder[0], openBtn)))
	}

	fun onGuiOpen(screen: GuiScreen?) {
		if (!isClickableGui(screen)) {
			return
		}

		val file = this.lastScreenshotFile
		if (file == null || !file.exists()) {
			return
		}

		if (System.currentTimeMillis() - this.lastScreenshotTime > SCREENSHOT_RECALL_WINDOW_MS) {
			return
		}

		if (handler.hasThumbnail(file)) {
			return
		}

		for (queued in notifications) {
			if (file == queued.getThumbnail()) {
				return
			}
		}

		enqueueScreenshotNotification(file)
	}

	fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int): Boolean {
		return handler.mouseClicked(mouseX, mouseY, mouseButton)
	}

	companion object {
		fun isClickableGui(screen: GuiScreen?): Boolean {
			return screen is GuiChat || screen is GuiContainer || screen is GuiGameMenu
		}


		fun copyScreenshotToClipboard(file: File?) {
			if (file == null || !file.exists()) {
				return
			}
			val thread = Thread(Runnable {
				try {
					if (Util.getOSType() == Util.EnumOS.OSX) {
						MacOSUtils.copyPngToClipboard(file)
					} else {
						val image = ImageIO.read(file)
						if (image != null) {
							Toolkit.getDefaultToolkit().systemClipboard.setContents(ImageTransferable(image), null)
						} else {
							Toolkit.getDefaultToolkit().systemClipboard.setContents(FileTransferable(file), null)
						}
					}
				} catch (e: Exception) {
					e.printStackTrace()
				}
			}, "Shindo-Clipboard-Copy")
			thread.setDaemon(true)
			thread.start()
		}
	}

}
