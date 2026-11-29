package com.shindoclient.management.security

import com.shindoclient.management.security.impl.DemoSecurity
import com.shindoclient.management.security.impl.ExplosionSecurity
import com.shindoclient.management.security.impl.Log4jSecurity
import com.shindoclient.management.security.impl.ParticleSecurity
import com.shindoclient.management.security.impl.ResourcePackSecurity
import com.shindoclient.management.security.impl.TeleportSecurity
import java.util.ArrayList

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
