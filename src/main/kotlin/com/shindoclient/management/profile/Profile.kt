package com.shindoclient.management.profile

import com.shindoclient.animation.simple.SimpleAnimation
import java.io.File

class Profile(val id: Int, var serverIp: String?, val jsonFile: File?, val icon: ProfileIcon?) {
    val starAnimation: SimpleAnimation = SimpleAnimation()

    private val name: String?
    var type: ProfileType?

    init {
        this.name = if (jsonFile != null) jsonFile.getName().replace(".json", "") else ""
        this.type = ProfileType.ALL
    }

    fun getName(): String {
        return name!!
    }
}
