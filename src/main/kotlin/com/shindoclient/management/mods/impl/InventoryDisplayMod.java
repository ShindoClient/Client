package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventNVG;
import com.shindoclient.events.impl.EventRender2D;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.HUDMod;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.utils.GlUtils;
import com.shindoclient.utils.render.RenderUtils;
import net.minecraft.item.ItemStack;

public class InventoryDisplayMod extends HUDMod {

	public InventoryDisplayMod() {
		super(Icons.SLIDE_GRID_24, TranslateText.INVENTORY_DISPLAY, TranslateText.INVENTORY_DISPLAY_DESCRIPTION, "", false);
	}
	
	@EventTarget
	public void onRender2D(EventRender2D event) {
		int startX = this.getX() + 6;
		int startY = this.getY() + 22;
        int index = 0;
		
		GlUtils.startScale(this.getX(), this.getY(), this.getScale());
		
		for(int i = 9; i < 36; i++) {
			
            ItemStack slot = mc.thePlayer.inventory.mainInventory[i];
            
            if(slot == null) {
                startX += 20;
                index += 1;

                if(index > 8) {
                	index = 0;
                    startY += 20;
                    startX = this.getX() + 4;
                }

                continue;
            }

            RenderUtils.drawItemStack(slot, startX, startY);
            
            startX += 20;
            index += 1;
            if(index > 8) {
            	index = 0;
                startY += 20;
                startX = this.getX() + 6;
            }
		}
		
		GlUtils.stopScale();
	}

	@EventTarget
	private void drawNanoVG(EventNVG event) {
		
		this.drawBackground(188, 82);
		this.drawText("Inventory", 5.5F, 6F, 10.5F, getHudFont(1));
		this.drawRect(0, 17.5F, 188, 1);
		
		this.setWidth(188);
		this.setHeight(82);
	}
}
