package com.shindoclient

object ShindoMeta {
    const val CLIENT_NAME: String = "Shindo"
    const val VERSION_NUMBER: String = "6.1"
    const val VERSION_IDENTIFIER: Int = 6001
    const val API: String = "https://cdn.shindoclient.com"
    const val SITE: String = "https://shindoclient.com"
    const val DISCORD_SERVER_MEMBER_COUNT_API: String = ""
    val BUILD_TYPE: Type = Type.DEV


    enum class Type(val kind: String) {
        DEV("Development"), ALPHA("Alpha"), BETA("Beta"), RELEASE("Release"), SPECIAL("Special")
    }
}
