package com.shindoclient.utils.render

object GridUtils {
    fun getGridX(index: Int, columns: Int, itemWidth: Float, padding: Float): Float {
        return (index % columns) * (itemWidth + padding)
    }

    fun getGridY(index: Int, columns: Int, itemHeight: Float, padding: Float): Float {
        val row = (index / columns)
        return row * (itemHeight + padding)
    }

    fun getGridWidth(columns: Int, itemWidth: Int, padding: Int): Int {
        if (columns <= 0) return 0
        return columns * itemWidth + (columns - 1) * padding
    }

    fun getGridHeight(totalItems: Int, columns: Int, itemHeight: Int, padding: Int): Int {
        if (totalItems <= 0 || columns <= 0) return 0
        val rows = (totalItems + columns - 1) / columns // ceiling division
        return rows * itemHeight + (rows - 1) * padding
    }

    fun getPossibleColumns(availableWidth: Float, itemWidth: Float, padding: Float): Int {
        return ((availableWidth + padding) / (itemWidth + padding)).toInt()
    }

    fun getPossibleRows(availableHeight: Float, itemHeight: Float, padding: Float): Int {
        return ((availableHeight + padding) / (itemHeight + padding)).toInt()
    }
}
