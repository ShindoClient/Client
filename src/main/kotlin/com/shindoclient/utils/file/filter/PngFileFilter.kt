package com.shindoclient.utils.file.filter

import com.shindoclient.utils.file.FileUtils
import java.io.File
import javax.swing.filechooser.FileFilter

class PngFileFilter : FileFilter() {
    override fun accept(file: File): Boolean {
        if (file.isDirectory()) {
            return true
        }

        val extension = FileUtils.getExtension(file)

        return extension != null && extension.equals("png", ignoreCase = true)
    }

    override fun getDescription(): String {
        return "Png Images (*.png)"
    }
}
