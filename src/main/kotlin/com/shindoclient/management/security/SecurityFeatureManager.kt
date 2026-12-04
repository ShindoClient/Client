package com.shindoclient.management.security

import com.shindoclient.management.security.impl.*

class SecurityFeatureManager {
	val features: ArrayList<SecurityFeature?> = ArrayList<SecurityFeature?>()

	init {
		features.add(DemoSecurity())
		features.add(ExplosionSecurity())
		features.add(Log4jSecurity())
		features.add(ParticleSecurity())
		features.add(ResourcePackSecurity())
		features.add(TeleportSecurity())
	}
}
