package com.shindoclient.injection.interfaces;

import com.shindoclient.management.mods.impl.skin3d.layers.BodyLayerFeatureRenderer;
import com.shindoclient.management.mods.impl.skin3d.layers.HeadLayerFeatureRenderer;

public interface IMixinRenderPlayer {
	public boolean hasThinArms();
	public HeadLayerFeatureRenderer getHeadLayer();
	public BodyLayerFeatureRenderer getBodyLayer();
}