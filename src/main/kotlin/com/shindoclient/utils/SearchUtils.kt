package com.shindoclient.utils

import org.apache.commons.lang3.StringUtils

object SearchUtils {

    @JvmStatic
    fun isSimillar(s1: String, s2: String): Boolean {
        return isSimillar(s1, s2, 1)
    }

    @JvmStatic
    fun isSimillar(s1: String, s2: String, searchDistance: Int): Boolean {
        var s1 = s1
        var s2 = s2
        s1 = s1.lowercase()
        s2 = s2.lowercase()

        if (s1.length <= searchDistance) {
            return s1.contains(s2)
        }

        var similar = false

        for (a in StringUtils.split(s1)) {
            similar = a.contains(s2) || StringUtils.getLevenshteinDistance(a, s2) <= searchDistance
            if (similar) {
                break
            }
        }

        return similar || s1.contains(s2) || StringUtils.getLevenshteinDistance(s1, s2) <= searchDistance
    }
}
