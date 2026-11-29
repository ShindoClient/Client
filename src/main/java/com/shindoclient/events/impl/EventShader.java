package com.shindoclient.events.impl;

import java.util.ArrayList;
import java.util.List;

import com.shindoclient.events.Event;
import net.minecraft.client.shader.ShaderGroup;

public class EventShader extends Event {
	
	private List<ShaderGroup> groups = new ArrayList<ShaderGroup>();

	public List<ShaderGroup> getGroups() {
		return groups;
	}
}
