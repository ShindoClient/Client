package com.shindoclient.management.security;

import com.shindoclient.Shindo;

public class SecurityFeature {

	public SecurityFeature() {
		Shindo.getInstance().getEventManager().register(this);
	}
}
