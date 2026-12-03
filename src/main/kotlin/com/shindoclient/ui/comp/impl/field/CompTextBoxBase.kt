package com.shindoclient.ui.comp.impl.field

import com.shindoclient.ui.comp.Comp
import com.shindoclient.utils.IOUtils
import com.shindoclient.utils.mouse.MouseUtils.isInside
import net.minecraft.util.ChatAllowedCharacters
import net.minecraft.util.MathHelper
import org.lwjgl.input.Keyboard
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min


open class CompTextBoxBase : Comp {
    private var width: Float
    private var height: Float

    private var text: String
    private var focused: Boolean
    private var maxStringLength: Int

    private var cursorPosition = 0
    private var selectionEnd = 0

    constructor(x: Float, y: Float, width: Float, height: Float) : super(x, y) {

        this.width = width
        this.height = height
        this.focused = false
        this.text = ""
        this.maxStringLength = 256
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val flag = isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight().toDouble())

        this.setFocused(flag)
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (!focused) {
            return
        } else if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) && keyCode == Keyboard.KEY_C) {
            IOUtils.copyStringToClipboard(this.getSelectedText())
            return
        } else if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) && keyCode == Keyboard.KEY_V) {
            writeText(IOUtils.getStringFromClipboard()!!)
            return
        } else if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) && keyCode == Keyboard.KEY_X) {
            IOUtils.copyStringToClipboard(this.getSelectedText())
            this.writeText("")
            return
        } else if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) && keyCode == Keyboard.KEY_A) {
            this.setCursorPosition(this.text.length)
            this.setSelectionPos(0)
            return
        } else {
            when (keyCode) {
                Keyboard.KEY_BACK -> {
                    if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
                        this.deleteWords(-1)
                    } else {
                        this.deleteFromCursor(-1)
                    }
                    return
                }

                Keyboard.KEY_HOME -> {
                    if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
                        this.setSelectionPos(0)
                    } else {
                        this.setCursorPosition(0)
                    }
                    return
                }

                Keyboard.KEY_LEFT -> {
                    if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
                        if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
                            this.setSelectionPos(this.getNthWordFromPos(-1, this.selectionEnd))
                        } else {
                            this.setSelectionPos(this.selectionEnd - 1)
                        }
                    } else if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
                        this.setCursorPosition(this.getNthWordFromCursor(-1))
                    } else {
                        this.moveCursorBy(-1)
                    }
                    return
                }

                Keyboard.KEY_RIGHT -> {
                    if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
                        if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
                            this.setSelectionPos(this.getNthWordFromPos(1, this.selectionEnd))
                        } else {
                            this.setSelectionPos(this.selectionEnd + 1)
                        }
                    } else if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
                        this.setCursorPosition(this.getNthWordFromCursor(1))
                    } else {
                        this.moveCursorBy(1)
                    }
                    return
                }

                Keyboard.KEY_END -> {
                    if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
                        this.setSelectionPos(this.text.length)
                    } else {
                        this.setCursorPosition(this.text.length)
                    }
                    return
                }

                Keyboard.KEY_DELETE -> {
                    if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
                        this.deleteWords(1)
                    } else {
                        this.deleteFromCursor(1)
                    }
                    return
                }

                else -> {
                    if (ChatAllowedCharacters.isAllowedCharacter(typedChar)) {
                        this.writeText(typedChar.toString())
                    }
                    return
                }
            }
        }
    }

    private fun writeText(text: String) {
        var s = ""
        val s1 = ChatAllowedCharacters.filterAllowedCharacters(text)
        val min = min(this.cursorPosition, this.selectionEnd)
        val max = max(this.cursorPosition, this.selectionEnd)
        val len = this.maxStringLength - this.text.length - (min - max)
        val l: Int

        if (this.text.isNotEmpty()) {
            s += this.text.substring(0, min)
        }

        if (len < s1.length) {
            s += s1.substring(0, len)
            l = len
        } else {
            s += s1
            l = s1.length
        }

        if (this.text.isNotEmpty() && max < this.text.length) {
            s += this.text.substring(max)
        }

        this.text = s
        this.moveCursorBy(min - this.selectionEnd + l)
    }

    private fun deleteWords(num: Int) {
        if (this.text.isNotEmpty()) {
            if (this.selectionEnd != this.cursorPosition) {
                this.writeText("")
            } else {
                this.deleteFromCursor(this.getNthWordFromCursor(num) - this.cursorPosition)
            }
        }
    }

    private fun getSelectedText(): String {
        val min = min(this.cursorPosition, this.selectionEnd)
        val max = max(this.cursorPosition, this.selectionEnd)

        return this.text.substring(min, max)
    }

    private fun deleteFromCursor(num: Int) {
        if (this.text.isNotEmpty()) {
            if (this.selectionEnd != this.cursorPosition) {
                this.writeText("")
            } else {
                val negative = num < 0
                val i = if (negative) this.cursorPosition + num else this.cursorPosition
                val j = if (negative) this.cursorPosition else this.cursorPosition + num
                var s = ""

                if (i > 0) {
                    s = this.text.substring(0, i)
                }

                if (j < this.text.length) {
                    s += this.text.substring(j)
                }

                this.text = s

                if (negative) {
                    this.moveCursorBy(num)
                }
            }
        }
    }

    private fun getNthWordFromCursor(num: Int): Int {
        return getNthWordFromPos(num, this.cursorPosition)
    }

    private fun getNthWordFromPos(num: Int, pos: Int): Int {
        var i = pos
        val negative = num < 0
        val j = abs(num)

        for (k in 0..<j) {
            if (!negative) {
                val l = this.text.length
                i = this.text.indexOf(32.toChar(), i)

                if (i == -1) {
                    i = l
                } else {
                    while (i < l && this.text[i].code == 32) {
                        ++i
                    }
                }
            } else {
                while (i > 0 && this.text[i - 1].code == 32) {
                    --i
                }

                while (i > 0 && this.text[i - 1].code != 32) {
                    --i
                }
            }
        }

        return i
    }

    private fun moveCursorBy(i: Int) {
        this.setCursorPosition(this.selectionEnd + i)
    }

    private fun setCursorPosition(i: Int) {
        this.cursorPosition = i

        val len = this.text.length

        this.cursorPosition = MathHelper.clamp_int(this.cursorPosition, 0, len)
        this.setSelectionPos(this.cursorPosition)
    }

    private fun setSelectionPos(selectionPos: Int) {
        var selectionPos = selectionPos
        val len = this.text.length

        if (selectionPos > len) {
            selectionPos = len
        }

        if (selectionPos < 0) {
            selectionPos = 0
        }

        this.selectionEnd = selectionPos
    }

    fun setPosition(x: Float, y: Float, width: Float, height: Float) {
        this.setX(x)
        this.setY(y)
        this.width = width
        this.height = height
    }

    fun getWidth(): Float {
        return width
    }

    fun setWidth(width: Float) {
        this.width = width
    }

    fun getHeight(): Float {
        return height
    }

    fun setHeight(height: Float) {
        this.height = height
    }

    fun getText(): String {
        return text
    }

    fun setText(text: String) {
        this.text = text
        this.setCursorPosition(this.getText().length)
    }

    fun isFocused(): Boolean {
        return focused
    }

    fun setFocused(focused: Boolean) {
        this.focused = focused
    }

    fun getSelectionEnd(): Int {
        return selectionEnd
    }

    fun setSelectionEnd(selectionEnd: Int) {
        this.selectionEnd = selectionEnd
    }

    fun getMaxStringLength(): Int {
        return maxStringLength
    }

    fun setMaxStringLength(maxStringLength: Int) {
        this.maxStringLength = maxStringLength
    }

    fun getCursorPosition(): Int {
        return cursorPosition
    }
}
