package com.shindoclient.management.security

import com.shindoclient.management.security.impl.*


class SecurityFeatureManager {
	private val features = ArrayList<SecurityFeature>()

	init {
		features.add(DemoSecurity())
		features.add(ExplosionSecurity())
		features.add(Log4jSecurity())
		features.add(ParticleSecurity())
		features.add(ResourcePackSecurity())
		features.add(TeleportSecurity())
	}

	fun getFeatures(): ArrayList<SecurityFeature> {
		return features
	}
}
