package com.shindoclient.management.security

import com.shindoclient.Shindo

open class SecurityFeature {
    init {
        Shindo.Companion.getInstance().getEventManager().register(this)
    }
}
