package com.shindoclient.utils.file

import com.shindoclient.logger.ShindoLogger
import com.shindoclient.utils.file.filter.SoundFileFilter
import net.minecraft.util.Util
import org.apache.http.client.methods.HttpGet
import org.apache.http.impl.client.HttpClients
import org.lwjgl.Sys
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.lang.Exception
import java.net.URI
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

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

    fun unzip(file: File, dest: File?) {
        try {
            val zis = ZipInputStream(FileInputStream(file))
            var ze: ZipEntry?
            while ((zis.getNextEntry().also { ze = it }) != null) {
                val f = File(dest, ze!!.getName())
                if (ze.isDirectory) {
                    f.mkdirs()
                } else {
                    val fos = FileOutputStream(f)
                    val buffer = ByteArray(1024)
                    var len: Int
                    while ((zis.read(buffer).also { len = it }) > 0) {
                        fos.write(buffer, 0, len)
                    }
                    fos.close()
                }
            }
            zis.close()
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
        val fileChooser = JFileChooser()

        val filter = FileNameExtensionFilter(
            "Image Files (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg")

        fileChooser.setFileFilter(filter)
        fileChooser.setAcceptAllFileFilterUsed(false)

        val result = fileChooser.showOpenDialog(null)

        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.selectedFile
        }

        return null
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

    @Throws(IOException::class) fun copyFile(sourceFile: File, destFile: File) {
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

    fun downloadFile(url: String?, output: File) {
        try {
            val httpClient = HttpClients.createDefault()
            val httpGet = HttpGet(url)

            httpClient.execute(httpGet).use { response ->
                val entity = response.entity
                if (entity != null) {
                    entity.content.use { inputStream ->
                        FileOutputStream(output).use { outputStream ->
                            val buffer = ByteArray(1024)
                            var bytesRead: Int
                            while ((inputStream.read(buffer).also { bytesRead = it }) != -1) {
                                outputStream.write(buffer, 0, bytesRead)
                            }
                        }
                    }
                }
            }
            httpClient.close()
        } catch (e: Exception) {
            ShindoLogger.error("Failed to download file: $url", e)
        }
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
    fun openFolderAtPath(folder: File) {
        val absolutePath = folder.absolutePath

        if (Util.getOSType() == Util.EnumOS.OSX) {
            try {
                Runtime.getRuntime().exec(arrayOf<String>("/usr/bin/open", absolutePath))
                return
            } catch (ignored: IOException) {
            }
        } else if (Util.getOSType() == Util.EnumOS.WINDOWS) {
            try {
                Runtime.getRuntime().exec(String.format("cmd.exe /C start \"Open file\" \"%s\"", absolutePath))
                return
            } catch (ignored: IOException) {
            }
        }

        try {
            val oclass = Class.forName("java.awt.Desktop")
            val `object` = oclass.getMethod("getDesktop", *arrayOfNulls<Class<*>>(0)).invoke(null)
            oclass.getMethod("browse", *arrayOf<Class<*>>(URI::class.java)).invoke(`object`, folder.toURI())
        } catch (throwable: Throwable) {
            Sys.openURL("file://$absolutePath")
        }
    }
}
