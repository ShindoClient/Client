package com.shindoclient.utils.transferable

import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.io.File
import java.util.ArrayList

class FileTransferable(private val file: File?) : Transferable {
    override fun getTransferDataFlavors(): Array<DataFlavor?> {
        return arrayOf(DataFlavor.javaFileListFlavor)
    }

    override fun isDataFlavorSupported(flavor: DataFlavor?): Boolean {
        return DataFlavor.javaFileListFlavor.equals(flavor)
    }

    override fun getTransferData(flavor: DataFlavor?): Any {
        val files = ArrayList<File?>()
        files.add(file)
        return files
    }
}
