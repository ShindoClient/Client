package com.shindoclient.management.profile

import com.shindoclient.animation.simple.SimpleAnimation
import java.io.File

class Profile {

    private var starAnimation = SimpleAnimation()

    private var jsonFile: File?
    private var id: Int
    private var name: String
    private var serverIp: String?
    private var type: ProfileType
    private var icon: ProfileIcon?

    constructor(id: Int, serverIp: String?, jsonFile: File?, icon: ProfileIcon?) {
        this.id = id
        this.jsonFile = jsonFile
        this.name = if (jsonFile != null) jsonFile.getName().replace(".json", "") else ""
        this.serverIp = serverIp
        this.icon = icon
        this.type = ProfileType.ALL
    }

    fun getId(): Int {
        return id
    }

    fun getJsonFile(): File? {
        return jsonFile
    }

    fun getIcon(): ProfileIcon? {
        return icon
    }

    fun getName(): String {
        return name
    }

    fun getType(): ProfileType {
        return type
    }

    fun setType(type: ProfileType) {
        this.type = type
    }

    fun getStarAnimation(): SimpleAnimation {
        return starAnimation
    }

    fun getServerIp(): String? {
        return serverIp
    }

    fun setServerIp(serverIp: String) {
        this.serverIp = serverIp
    }
}
