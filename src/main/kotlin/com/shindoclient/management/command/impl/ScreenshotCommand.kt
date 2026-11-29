package com.shindoclient.management.command.impl

import com.shindoclient.Shindo
import net.minecraft.util.ChatComponentText
import com.shindoclient.management.command.Command
import com.shindoclient.management.file.FileManager
import com.shindoclient.utils.transferable.FileTransferable
import java.awt.Desktop
import java.awt.Toolkit
import java.io.File
import java.io.IOException

class ScreenshotCommand : Command("screenshot") {
    override fun onCommand(message: String) {
        val fileManager: FileManager = Shindo.Companion.getInstance().getFileManager()
        val args: Array<String?> = message.split(" ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val file = File(fileManager.getScreenshotDir(), args[1])

        if (args.size < 1) {
            return
        }

        if (args[0] == "open") {
            try {
                Desktop.getDesktop().open(file)
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }

        if (args[0] == "copy") {
            val selection = FileTransferable(file)
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null)
        }

        if (args[0] == "del") {
            file.delete()
            mc.ingameGUI.getChatGUI().printChatMessage(ChatComponentText(args[1] + " has been deleted"))
        }
    }
}
