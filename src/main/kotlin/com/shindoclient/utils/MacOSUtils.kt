package com.shindoclient.utils

import net.minecraft.util.Util
import org.lwjgl.system.JNI
import org.lwjgl.system.MemoryUtil
import org.lwjgl.system.macosx.ObjCRuntime
import java.awt.Image
import java.io.File
import java.nio.ByteBuffer
import java.nio.file.Files
import javax.imageio.ImageIO

object MacOSUtils {

	@JvmStatic
	fun setDockIcon(path: String) {
		if (Util.getOSType() != Util.EnumOS.OSX) return  // Redundant check

		try {
			MacOSUtils::class.java.getResourceAsStream(path).use { icon ->  // you could probably use resource location but users can then change it with a TexturePack
				if (icon != null) {
					val appClass = Class.forName("com.apple.eawt.Application")
					appClass.getMethod("setDockIconImage", Image::class.java).invoke(appClass.getMethod("getApplication").invoke(null), ImageIO.read(icon))
				} else {
					System.err.println("[ MacOS Utils ] Icon file could not be found")
				}
			}
		} catch (e: Exception) {
			System.err.println("[ MacOS Utils ] Error setting dock icon: " + e.message)
		}
	}

	@JvmStatic
	fun copyPngToClipboard(file: File?): Boolean {
		if (Util.getOSType() != Util.EnumOS.OSX || file == null || !file.exists()) {
			return false
		}

		var dataBuf: ByteBuffer? = null
		var typeBuf: ByteBuffer? = null
		var pool = 0L
		var objcMsgSend = 0L

		try {
			val pngBytes = Files.readAllBytes(file.toPath())
			if (pngBytes.size == 0) {
				return false
			}

			objcMsgSend = ObjCRuntime.getLibrary().getFunctionAddress("objc_msgSend")
			val nsAutoreleasePool = ObjCRuntime.objc_getClass("NSAutoreleasePool")
			val nsDataClass = ObjCRuntime.objc_getClass("NSData")
			val nsStringClass = ObjCRuntime.objc_getClass("NSString")
			val nsPasteboardClass = ObjCRuntime.objc_getClass("NSPasteboard")

			if (objcMsgSend == 0L || nsAutoreleasePool == 0L || nsDataClass == 0L || nsStringClass == 0L || nsPasteboardClass == 0L) {
				return false
			}

			pool = JNI.invokePPP(nsAutoreleasePool, ObjCRuntime.sel_getUid("new"), objcMsgSend)

			dataBuf = MemoryUtil.memAlloc(pngBytes.size)
			dataBuf.put(pngBytes).flip()
			val nsData = JNI.invokePPPPP(nsDataClass, ObjCRuntime.sel_getUid("dataWithBytes:length:"), MemoryUtil.memAddress(dataBuf), pngBytes.size.toLong(), objcMsgSend)

			typeBuf = MemoryUtil.memUTF8("public.png", true)
			val pngType = JNI.invokePPPP(nsStringClass, ObjCRuntime.sel_getUid("stringWithUTF8String:"), MemoryUtil.memAddress(typeBuf), objcMsgSend)

			val pasteboard = JNI.invokePPP(nsPasteboardClass, ObjCRuntime.sel_getUid("generalPasteboard"), objcMsgSend)

			if (nsData == 0L || pngType == 0L || pasteboard == 0L) {
				return false
			}

			JNI.invokePPP(pasteboard, ObjCRuntime.sel_getUid("clearContents"), objcMsgSend)
			return JNI.invokePPPPZ(pasteboard, ObjCRuntime.sel_getUid("setData:forType:"), nsData, pngType, objcMsgSend)
		} catch (t: Throwable) {
			System.err.println("[ MacOS Utils ] Error copying PNG to clipboard: " + t.message)
			return false
		} finally {
			if (typeBuf != null) {
				MemoryUtil.memFree(typeBuf)
			}
			if (dataBuf != null) {
				MemoryUtil.memFree(dataBuf)
			}
			if (pool != 0L && objcMsgSend != 0L) {
				JNI.invokePPV(pool, ObjCRuntime.sel_getUid("drain"), objcMsgSend)
			}
		}
	}

}