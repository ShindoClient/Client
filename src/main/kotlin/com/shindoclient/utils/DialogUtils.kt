package com.shindoclient.utils

import java.lang.Exception
import javax.swing.JOptionPane

@Suppress("UNUSED")
object DialogUtils {
    fun info(title: String?, message: String?) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.INFORMATION_MESSAGE)
    }

    fun warn(title: String?, message: String?) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.WARNING_MESSAGE)
    }

    fun error(title: String?, message: String?) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE)
    }

    fun error(e: Exception) {
        error("Error occurred", e.toString())
    }
}
