package com.shindoclient.management.security;

import java.util.ArrayList;

import com.shindoclient.management.security.impl.DemoSecurity;
import com.shindoclient.management.security.impl.ExplosionSecurity;
import com.shindoclient.management.security.impl.Log4jSecurity;
import com.shindoclient.management.security.impl.ParticleSecurity;
import com.shindoclient.management.security.impl.ResourcePackSecurity;
import com.shindoclient.management.security.impl.TeleportSecurity;

public class SecurityFeatureManager {

	private ArrayList<SecurityFeature> features = new ArrayList<SecurityFeature>();
	
	public SecurityFeatureManager() {
		features.add(new DemoSecurity());
		features.add(new ExplosionSecurity());
		features.add(new Log4jSecurity());
		features.add(new ParticleSecurity());
		features.add(new ResourcePackSecurity());
		features.add(new TeleportSecurity());
	}

	public ArrayList<SecurityFeature> getFeatures() {
		return features;
	}
}
