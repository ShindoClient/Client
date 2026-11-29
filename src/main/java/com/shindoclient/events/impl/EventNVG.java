package com.shindoclient.events.impl;

import com.shindoclient.Shindo;
import com.shindoclient.events.Event;
import com.shindoclient.management.nanovg.NanoVGManager;

public class EventNVG extends Event {
    private final float partialTicks;

    public EventNVG(float partialTicks) {
        this.partialTicks = partialTicks;
    }

    public float getPartialTicks() {
        return partialTicks;
    }

    public NanoVGManager renderer() {
        return Shindo.getInstance().getNanoVGManager();
    }
}
