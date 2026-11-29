package com.shindoclient.utils.file.filter

import com.shindoclient.utils.file.FileUtils
import java.io.File
import javax.swing.filechooser.FileFilter

class SoundFileFilter : FileFilter() {
    override fun accept(file: File): Boolean {
        if (file.isDirectory()) {
            return true
        }

        val extension = FileUtils.getExtension(file)

        return extension != null && extension.equals("wav", ignoreCase = true)
    }

    override fun getDescription(): String {
        return "Sounds (*.wav)"
    }
}
