package com.shindoclient.injection.interfaces;

import net.minecraft.client.network.NetworkPlayerInfo;

public interface IMixinChatLine {
    NetworkPlayerInfo getPlayerInfo();
}
