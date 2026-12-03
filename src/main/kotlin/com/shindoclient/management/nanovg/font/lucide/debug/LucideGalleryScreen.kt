package com.shindoclient.management.nanovg.font.lucide.debug

import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.management.nanovg.font.lucide.byName
import com.shindoclient.management.nanovg.font.lucide.names
import net.minecraft.client.gui.GuiScreen
import net.minecraft.util.ChatAllowedCharacters
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Mouse

/** Debug screen that lists every Lucide icon. Type to filter, scroll to browse, click to copy the constant. */
class LucideGalleryScreen(private val nvg: NanoVGManager) : GuiScreen() {
    private var query = ""
    private var names: List<String> = Lucide.names.sorted()
    private var scroll = 0f

    private val columns: Int get() = maxOf(1, (width - PADDING * 2) / CELL_WIDTH)
    private val maxScroll: Float
        get() = maxOf(0, (names.size + columns - 1) / columns * CELL_HEIGHT - (height - HEADER)).toFloat()

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        drawDefaultBackground()
        nvg.setupAndDraw(Runnable { render(mouseX, mouseY) })
    }

    private fun render(mouseX: Int, mouseY: Int) {
        scroll = scroll.coerceIn(0f, maxScroll)
        val title = query.ifEmpty { "Type to search" }
        nvg.drawText(title, PADDING.toFloat(), 8f, WHITE, 10f, Fonts.MEDIUM)
        nvg.drawText("${names.size} names, Lucide ${Lucide.VERSION}", PADDING.toFloat(), 22f, GRAY, 8f, Fonts.REGULAR)

        nvg.save()
        nvg.scissor(0f, HEADER.toFloat(), width.toFloat(), (height - HEADER).toFloat())
        val hovered = indexAt(mouseX, mouseY)
        val first = (scroll.toInt() / CELL_HEIGHT) * columns
        val last = minOf(names.size, first + ((height - HEADER) / CELL_HEIGHT + 2) * columns)

        for (index in first until last) {
            val name = names[index]
            val glyph = Lucide.byName(name) ?: continue
            val x = (PADDING + index % columns * CELL_WIDTH).toFloat()
            val y = HEADER + index / columns * CELL_HEIGHT - scroll

            nvg.drawRoundedRect(x + 2, y + 2, CELL_WIDTH - 4f, CELL_HEIGHT - 4f, 4f, if (index == hovered) HOVER else CELL)
            nvg.drawIcon(glyph, x + (CELL_WIDTH - ICON_SIZE) / 2, y + 7, WHITE, ICON_SIZE)
            val label = nvg.getLimitText(name, 6f, Fonts.REGULAR, CELL_WIDTH - 16f)
            nvg.drawCenteredText(label, x + CELL_WIDTH / 2f, y + CELL_HEIGHT - 9, GRAY, 6f, Fonts.REGULAR)
        }
        nvg.restore()
    }

    private fun indexAt(mouseX: Int, mouseY: Int): Int {
        if (mouseY < HEADER || mouseX < PADDING) return -1
        val column = (mouseX - PADDING) / CELL_WIDTH
        if (column >= columns) return -1
        val index = (mouseY - HEADER + scroll).toInt() / CELL_HEIGHT * columns + column
        return if (index < names.size) index else -1
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val index = indexAt(mouseX, mouseY)
        if (mouseButton == 0 && index >= 0) {
            val constant = names[index].split('-').joinToString("") { it.replaceFirstChar { c -> c.uppercaseChar() } }
            setClipboardString("Lucide.$constant")
        }
    }

    override fun handleMouseInput() {
        super.handleMouseInput()
        val wheel = Mouse.getEventDWheel()
        if (wheel != 0) {
            scroll = (scroll + if (wheel > 0) -CELL_HEIGHT.toFloat() else CELL_HEIGHT.toFloat()).coerceIn(0f, maxScroll)
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        when {
            keyCode == Keyboard.KEY_ESCAPE -> mc.displayGuiScreen(null)
            keyCode == Keyboard.KEY_BACK -> search(query.dropLast(1))
            ChatAllowedCharacters.isAllowedCharacter(typedChar) -> search(query + typedChar)
        }
    }

    private fun search(value: String) {
        query = value
        val needle = value.trim().lowercase()
        names = Lucide.names.filter { needle in it }.sorted()
        scroll = 0f
    }

    override fun doesGuiPauseGame(): Boolean = false

    private companion object {
        const val PADDING = 10
        const val HEADER = 38
        const val CELL_WIDTH = 64
        const val CELL_HEIGHT = 44
        const val ICON_SIZE = 18f
        const val WHITE = -0x1
        const val GRAY = -0x555556
        const val CELL = 0x66000000
        const val HOVER = 0x66FFFFFF
    }
}
