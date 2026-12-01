package com.shindoclient.management.color.palette

enum class ColorType {
    DARK(0), NORMAL(1);
    private var index: Int
    constructor(index: Int) {
        this.index = index
    }

    fun getIndex() = index
}
