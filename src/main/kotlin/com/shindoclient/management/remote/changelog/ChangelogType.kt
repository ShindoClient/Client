package com.shindoclient.management.remote.changelog

import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.nanovg.font.Lucide
import java.awt.Color

enum class ChangelogType(val id: Int, val text: String, val color: Color) {
    ADDED(0, Lucide.PLUS, Color(0, 142, 65)),
    FIXED(1, Lucide.REFRESH_CW, Color(207, 112, 3)),
    REMOVED(2, Lucide.MINUS, Color(209, 34, 34)),
    ERROR(999, Lucide.BUG, Color(143, 0, 0));

    companion object {
        fun getTypeById(id: Int): ChangelogType {
            for (type in entries) {
                if (type.id == id) {
                    return type
                }
            }

            return ERROR
        }
    }
}
