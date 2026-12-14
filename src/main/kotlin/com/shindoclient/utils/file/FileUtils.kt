package com.shindoclient.utils.file

import com.shindoclient.logger.ShindoLogger.error
import com.shindoclient.utils.file.filter.SoundFileFilter
import com.shindoclient.utils.network.HttpUtils
import net.minecraft.util.Util
import org.lwjgl.Sys
import org.lwjgl.system.MemoryStack
import org.lwjgl.util.tinyfd.TinyFileDialogs
import java.awt.Desktop
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import javax.swing.JFileChooser

object FileUtils {
	fun deleteDirectory(directory: File): Boolean {
		if (directory.exists()) {
			val files = directory.listFiles()

			if (files != null) {
				for (file in files) {
					if (file.isDirectory()) {
						deleteDirectory(file)
					} else {
						file.delete()
					}
				}
			}

			return directory.delete()
		}
		return false
	}

	fun getDirectorySize(directory: File): Long {
		var size: Long = 0

		if (directory.isDirectory()) {
			val files = directory.listFiles()

			if (files != null) {
				for (file in files) {
					if (file.isFile()) {
						size += file.length()
					} else if (file.isDirectory()) {
						size += getDirectorySize(file)
					}
				}
			}
		} else if (directory.isFile()) {
			size = directory.length()
		}

		return size
	}

	fun unzip(file: File, dest: File) {
		val maxEntries = 2048
		val maxTotalBytes = 256L * 1024L * 1024L
		var entryCount = 0
		var totalBytes = 0L

		try {
			ZipInputStream(FileInputStream(file)).use { zis ->
				val destPath = dest.getCanonicalFile().toPath()
				var ze: ZipEntry?
				val buffer = ByteArray(4096)
				while ((zis.getNextEntry().also { ze = it }) != null) {
					if (++entryCount > maxEntries) {
						throw IOException("Zip archive exceeds maximum entry limit")
					}
					val f = File(dest, ze!!.getName()).getCanonicalFile()
					if (!f.toPath().startsWith(destPath)) {
						throw IOException("Blocked zip slip entry: " + ze.getName())
					}
					if (ze.isDirectory) {
						f.mkdirs()
					} else {
						val parent = f.getParentFile()
						if (parent != null && !parent.exists()) {
							parent.mkdirs()
						}
						FileOutputStream(f).use { fos ->
							var len: Int
							while ((zis.read(buffer).also { len = it }) > 0) {
								totalBytes += len.toLong()
								if (totalBytes > maxTotalBytes) {
									throw IOException("Zip archive exceeds maximum uncompressed size")
								}
								fos.write(buffer, 0, len)
							}
						}
					}
				}
			}
		} catch (e: Exception) {
			e.printStackTrace()
		}
	}


	//	public static File selectImageFile() {
	//
	//        JFileChooser fileChooser = new JFileChooser();
	//
	//        fileChooser.setFileFilter(new PngFileFilter());
	//        fileChooser.setAcceptAllFileFilterUsed(false);
	//
	//        int result = fileChooser.showOpenDialog(null);
	//
	//        if(result == JFileChooser.APPROVE_OPTION) {
	//        	return fileChooser.getSelectedFile();
	//        }
	//
	//        return null;
	//	}
	fun selectImageFile(): File? {
		var path: String? = null

		try {
			MemoryStack.stackPush().use { stack ->
				val filters = stack.mallocPointer(3)
				filters.put(stack.UTF8("*.png"))
				filters.put(stack.UTF8("*.jpg"))
				filters.put(stack.UTF8("*.jpeg"))
				filters.flip()

				val title = stack.UTF8("Select Image")
				val defaultPath = stack.UTF8("")
				val description = stack.UTF8("Image Files (*.png, *.jpg, *.jpeg)")
				path = TinyFileDialogs.tinyfd_openFileDialog(title, defaultPath, filters, description, false)
			}
		} catch (e: Exception) {
			e.printStackTrace()
		}

		return if (path != null) File(path) else null
	}

	fun selectSoundFile(): File? {
		val fileChooser = JFileChooser()

		fileChooser.setFileFilter(SoundFileFilter())
		fileChooser.setAcceptAllFileFilterUsed(false)

		val result = fileChooser.showOpenDialog(null)

		if (result == JFileChooser.APPROVE_OPTION) {
			return fileChooser.selectedFile
		}

		return null
	}

	@Throws(IOException::class)
	fun copyFile(sourceFile: File, destFile: File) {
		var input: FileInputStream? = null
		var output: FileOutputStream? = null

		try {
			input = FileInputStream(sourceFile)
			output = FileOutputStream(destFile)

			val buffer = ByteArray(1024)
			var length: Int

			while ((input.read(buffer).also { length = it }) > 0) {
				output.write(buffer, 0, length)
			}
		} finally {
			input?.close()
			output?.close()
		}
	}

	fun downloadFile(url: String, output: File) {
		HttpUtils.downloadFile(url, output)
	}

	fun getBaseName(fileName: String?): String {
		if (fileName == null) {
			return "null"
		}

		val point = fileName.lastIndexOf(".")

		if (point != -1) {
			return fileName.substring(0, point)
		}

		return fileName
	}

	fun getBaseName(file: File): String {
		return getBaseName(file.getName())
	}

	fun getExtension(fileName: String?): String? {
		if (fileName == null) {
			return null
		}

		val lastIndexOf = fileName.lastIndexOf(".")

		if (lastIndexOf == -1) {
			return "null"
		}

		return fileName.substring(lastIndexOf + 1)
	}

	fun getExtension(file: File): String? {
		return getExtension(file.getName())
	}

	fun isAudioFile(fileName: String?): Boolean {
		if (fileName == null) {
			return false
		}

		val ext = getExtension(fileName)

		return ext == "mp3" || ext == "wav" || ext == "ogg"
	}

	fun isAudioFile(file: File): Boolean {
		return isAudioFile(file.getName())
	}

	fun isImageFile(fileName: String?): Boolean {
		if (fileName == null) {
			return false
		}

		val ext = getExtension(fileName)

		return ext == "jpeg" || ext == "png" || ext == "jpg"
	}

	fun isImageFile(file: File): Boolean {
		return isImageFile(file.getName())
	}

	/*
     * This is from the GuiScreenResourcePacks class
     * Copyright mojang
     *
     * This code accepts a path and tries to open it in the file browser
     */
	fun openFolderAtPath(folder: File?) {
		if (folder == null || !folder.exists() || !folder.isDirectory()) {
			return
		}

		try {
			val canonical = folder.getCanonicalFile()
			if (Util.getOSType() == Util.EnumOS.OSX) {
				ProcessBuilder("/usr/bin/open", canonical.path).start()
				return
			} else if (Util.getOSType() == Util.EnumOS.WINDOWS) {
				ProcessBuilder("explorer.exe", canonical.path).start()
				return
			}

			if (Desktop.isDesktopSupported()) {
				Desktop.getDesktop().open(canonical)
				return
			}
			Sys.openURL(canonical.toURI().toString())
		} catch (throwable: Throwable) {
			error("Failed to open folder", throwable)
		}
	}
}
