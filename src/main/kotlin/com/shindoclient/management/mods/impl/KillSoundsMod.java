package com.shindoclient.management.mods.impl;

import java.io.File;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventMotionUpdate;
import com.shindoclient.events.impl.EventTick;
import com.shindoclient.events.impl.EventUpdate;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.mods.settings.impl.SoundSetting;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.utils.Sound;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class KillSoundsMod extends Mod {

	private EntityLivingBase target;
	
	private File prevCustomSound;
	
	private Sound oofSound = new Sound();
	private Sound customSound = new Sound();
	
	private NumberSetting volumeSetting = new NumberSetting(TranslateText.VOLUME, this, 0.5, 0.0, 1.0, false);
	private BooleanSetting customSoundSetting = new BooleanSetting(TranslateText.CUSTOM_SOUND, this, false);
	private SoundSetting soundSetting = new SoundSetting(TranslateText.SOUND, this);
	
	public KillSoundsMod() {
		super(Icons.HEADPHONES_SOUND_WAVE_24, TranslateText.KILL_SOUNDS, TranslateText.KILL_SOUNDS_DESCRIPTION, ModCategory.OTHER, "oof", false);
	}

	@EventTarget
	public void onTick(EventTick event) {
		
		if(customSoundSetting.isToggled()) {
			
			if(soundSetting.getSound() != null) {
				
				if(prevCustomSound != soundSetting.getSound()) {
					
					prevCustomSound = soundSetting.getSound();
					
					try {
						customSound.loadClip(soundSetting.getSound());
					} catch (Exception e) {
						e.printStackTrace();
					}
				}

				customSound.setVolume(volumeSetting.getValueFloat());
			}
		} else {
			oofSound.setVolume(volumeSetting.getValueFloat());
		}
	}
	
	@EventTarget
	public void onUpdate(EventUpdate event) {
		if(mc.objectMouseOver != null & mc.objectMouseOver.entityHit != null) {
			if(mc.objectMouseOver.entityHit instanceof EntityLivingBase) {
				target = (EntityLivingBase) mc.objectMouseOver.entityHit;
			}
		}
	}
	
	@EventTarget
	public void onPreMotionUpdate(EventMotionUpdate event) {
		
		if (target != null && !mc.theWorld.loadedEntityList.contains(target) && mc.thePlayer.getDistanceSq(target.posX, mc.thePlayer.posY, target.posZ) < 100) {
			
			if (mc.thePlayer.ticksExisted > 3) {
				
				if(customSoundSetting.isToggled()) {
					customSound.play();
				} else {
					oofSound.play();
				}
			}
			
			target = null;
		}
	}
	
	@Override
	public void onEnable() {
		super.onEnable();
		try {
			oofSound.loadClip(new ResourceLocation("shindo/audio/oof.wav"));
		} catch (Exception e) {}
	}
}
