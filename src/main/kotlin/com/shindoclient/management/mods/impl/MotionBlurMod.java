package com.shindoclient.management.mods.impl;

import java.util.ArrayList;
import java.util.Arrays;

import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.utils.Sound;
import org.lwjgl.opengl.GL11;

import com.shindoclient.injection.interfaces.IMixinShaderGroup;
import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventShader;
import com.shindoclient.events.impl.EventUpdateDisplay;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.ComboSetting;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.mods.settings.impl.combo.Option;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderUniform;
import net.minecraft.util.ResourceLocation;

public class MotionBlurMod extends Mod {

    private long lastCheck = 0L;
    
	private ResourceLocation motion_blur = new ResourceLocation("minecraft:shaders/post/motion_blur.json");
	private ShaderGroup group;
	private float groupBlur;
	private boolean loaded;
	private int prevWidth, prevHeight;
	
	private ComboSetting typeSetting = new ComboSetting(TranslateText.TYPE, this, TranslateText.SHADER, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.ACCUM), new Option(TranslateText.SHADER))));

	private NumberSetting amountSetting = new NumberSetting(TranslateText.AMOUNT, this, 0.5, 0.1, 0.9, false);
	
	public MotionBlurMod() {
		super(Icons.IMAGE_MULTIPLE_24, TranslateText.MOTION_BLUR, TranslateText.MOTION_BLUR_DESCRIPTION, ModCategory.RENDER, "", false);
	}
	
	@Override
	public void setup() {
		loaded = false;
	}

	@EventTarget
	public void onShader(EventShader event) {
		
		ScaledResolution sr = new ScaledResolution(mc);
		
		if(typeSetting.getOption().getTranslate().equals(TranslateText.SHADER)) {
			
			if(group == null || prevWidth != sr.getScaledWidth() || prevHeight != sr.getScaledHeight()) {
				
				prevWidth = sr.getScaledWidth();
				prevHeight = sr.getScaledHeight();
				
				groupBlur = amountSetting.getValueFloat();
				
				try {
					group = new ShaderGroup(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), motion_blur);
					group.createBindFramebuffers(mc.displayWidth, mc.displayHeight);
				} catch(Exception e) {
					e.printStackTrace();
				}
			}
			
			if(groupBlur != amountSetting.getValueFloat() || !loaded) {
				loaded = true;
				((IMixinShaderGroup) group).getListShaders().forEach((shader) -> {
					ShaderUniform factor = shader.getShaderManager().getShaderUniform("BlurFactor");
					if(factor != null) {
						factor.set(amountSetting.getValueFloat());
					}
				});
				groupBlur = amountSetting.getValueFloat();
			}
			
			event.getGroups().add(group);
		}
	}
	
	@EventTarget
	public void onUpdateDisplay(EventUpdateDisplay event) {
		
		if(typeSetting.getOption().getTranslate().equals(TranslateText.ACCUM)) {
			
			if(group != null) {
				group = null;
				loaded = false;
			}
			
			if(mc.thePlayer != null) {
				
		        GL11.glAccum(259, amountSetting.getValueFloat());
		        GL11.glAccum(256, 1.0f - amountSetting.getValueFloat());
		        GL11.glAccum(258, 1.0f);
		        
		        if (lastCheck + 1000L < System.currentTimeMillis()) {
		        	lastCheck = System.currentTimeMillis();
		        	
		            int error = GL11.glGetError();
		            
		            if (error == 1282) {
		            	this.setToggled(false);
						try{
							Sound.play("shindo/audio/error.wav", false);
						} catch (Exception ignored) {}
		            }
		        }
			}
		}
	}
	
	@Override
	public void onEnable() {
		group = null;
		super.onEnable();
	}
}
