package com.shindoclient.injection.interfaces;

import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Timer;

public interface IMixinMinecraft {
	boolean isRunning();
	Timer client$getTimer();
	void client$callClickMouse();
	void client$callRightClickMouse();
	DefaultResourcePack client$getMcDefaultResourcePack();
    void client$resizeWindow(int width, int height);
    Entity client$getRenderViewEntity();
}
