package com.shindoclient.gui;

import java.awt.Color;

import com.shindoclient.management.nanovg.font.Icons;
import org.lwjgl.opengl.GL11;

import com.shindoclient.Shindo;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Fonts;
import com.shindoclient.utils.GlUtils;
import com.shindoclient.animation.normal.Animation;
import com.shindoclient.animation.normal.Direction;
import com.shindoclient.animation.normal.other.DecelerateAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;

public class GuiSplashScreen {

	private Minecraft mc = Minecraft.getMinecraft();

	private Framebuffer framebuffer;
	
	private Animation fadeAnimation;
	
	public void draw() {
		
		framebuffer = GlUtils.createFrameBuffer(framebuffer);
		
		ScaledResolution sr = new ScaledResolution(mc);
		int scaleFactor = sr.getScaleFactor();
		NanoVGManager nvg = new NanoVGManager();
		
		if(fadeAnimation == null) {
			fadeAnimation = new DecelerateAnimation(1000, 1);
			fadeAnimation.setDirection(Direction.FORWARDS);
			fadeAnimation.reset();
		}
		
		mc.updateDisplay();
		
		while (!fadeAnimation.isDone(Direction.FORWARDS)) {
			
	        framebuffer.framebufferClear();
	        framebuffer.bindFramebuffer(true);
	        
	        GlStateManager.matrixMode(GL11.GL_PROJECTION);
	        GlStateManager.loadIdentity();
	        GlStateManager.ortho(0.0D, sr.getScaledWidth(), sr.getScaledHeight(), 0.0D, 1000.0D, 3000.0D);
	        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
	        GlStateManager.loadIdentity();
	        GlStateManager.translate(0.0F, 0.0F, -2000.0F);
	        GlStateManager.disableLighting();
	        GlStateManager.disableFog();
	        GlStateManager.disableDepth();
	        GlStateManager.enableTexture2D();

	        GlStateManager.color(0, 0, 0, 0);
	        GlStateManager.enableBlend();
	        GlStateManager.enableAlpha();
	        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
	        
			nvg.setupAndDraw(() -> {
				nvg.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(), Color.BLACK);
				nvg.drawCenteredTextWithShadow(Icons.GLIDE, sr.getScaledWidth() / 2f, (sr.getScaledHeight() / 2f), new Color(255, 255, 255, (int) (fadeAnimation.getValue() * 255)).getRGB(), 0, 130, Fonts.ICON_OUTLINE);
			});
			
	        framebuffer.unbindFramebuffer();
	        framebuffer.framebufferRender(sr.getScaledWidth() * scaleFactor, sr.getScaledHeight() * scaleFactor);
			
			GlUtils.setAlphaLimit(1);
    		
    		mc.updateDisplay();
		}
		
		Shindo.getInstance().setNanoVGManager(nvg);
	}
}
