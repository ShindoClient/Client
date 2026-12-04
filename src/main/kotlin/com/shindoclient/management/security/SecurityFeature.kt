package com.shindoclient.management.security

import com.shindoclient.Shindo

open class SecurityFeature {
	init {
		Shindo.getInstance().getEventManager().register(this)
	}
}
