package com.shindoclient.injection.interfaces;

import net.minecraft.client.multiplayer.WorldClient;

public interface IMixinRenderGlobal {
	WorldClient client$getWorldClient();
}
