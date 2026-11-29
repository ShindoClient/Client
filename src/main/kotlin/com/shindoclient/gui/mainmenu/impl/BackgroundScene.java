package com.shindoclient.gui.mainmenu.impl;

import java.awt.Color;
import java.io.File;
import java.io.IOException;

import eu.shoroa.contrib.render.Blur;
import com.shindoclient.management.profile.mainmenu.impl.PanoramaBackground;
import com.shindoclient.utils.Sound;
import com.shindoclient.animation.normal.Animation;
import com.shindoclient.animation.normal.Direction;
import com.shindoclient.animation.normal.easing.EaseInOutCirc;
import com.shindoclient.utils.buffer.ScreenAnimation;
import org.lwjgl.input.Keyboard;

import com.shindoclient.Shindo;
import com.shindoclient.gui.mainmenu.GuiGlideMainMenu;
import com.shindoclient.gui.mainmenu.MainMenuScene;
import com.shindoclient.management.color.palette.ColorPalette;
import com.shindoclient.management.file.FileManager;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Fonts;
import com.shindoclient.management.nanovg.font.LegacyIcon;
import com.shindoclient.management.profile.mainmenu.BackgroundManager;
import com.shindoclient.management.profile.mainmenu.impl.Background;
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground;
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground;
import com.shindoclient.utils.Multithreading;
import com.shindoclient.utils.file.FileUtils;
import com.shindoclient.utils.mouse.MouseUtils;
import com.shindoclient.utils.mouse.Scroll;
import net.minecraft.client.gui.ScaledResolution;

public class BackgroundScene extends MainMenuScene {

	private Animation introAnimation;
	private final ScreenAnimation screenAnimation = new ScreenAnimation();
	private Scroll scroll = new Scroll();

	public BackgroundScene(GuiGlideMainMenu parent) {super(parent);}

	@Override
	public void initScene() {
		introAnimation = new EaseInOutCirc(250, 1.0F);
		introAnimation.setDirection(Direction.FORWARDS);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		ScaledResolution sr = new ScaledResolution(mc);
		Shindo instance = Shindo.getInstance();
		NanoVGManager nvg = instance.getNanoVGManager();
		screenAnimation.wrap(() -> drawNanoVG(mouseX, mouseY, sr, instance, nvg), 0, 0, sr.getScaledWidth(), sr.getScaledHeight(), 2 - introAnimation.getValueFloat(), Math.min(introAnimation.getValueFloat(), 1), false);
		if(introAnimation.isDone(Direction.BACKWARDS)) {
			this.setCurrentScene(this.getSceneByClass(MainScene.class));
		}
	}

	private void drawNanoVG(int mouseX, int mouseY, ScaledResolution sr, Shindo instance, NanoVGManager nvg) {
		BackgroundManager backgroundManager = instance.getProfileManager().getBackgroundManager();
		ColorPalette palette = instance.getColorManager().getPalette();

		int acWidth = 240;
		int acHeight = 148;
		int acX = sr.getScaledWidth() / 2 - (acWidth / 2);
		int acY = sr.getScaledHeight() / 2 - (acHeight / 2);
		int offsetX = 0;
		int offsetY = 0;
		int index = 1;
		int prevIndex = 1;

		scroll.onScroll();
		scroll.onAnimation();

		Blur.drawBlurMod(acX, acY, acWidth, acHeight, 8f);
		nvg.drawRoundedRect(acX, acY, acWidth, acHeight, 8, this.getBackgroundColor());
		nvg.drawCenteredText(TranslateText.SELECT_BACKGROUND.getText(), acX + (acWidth / 2), acY + 15, Color.WHITE, 14, Fonts.SEMIBOLD);

		nvg.save();
		nvg.scissor(acX, acY + 25, acWidth, acHeight - 25);
		nvg.translate(0, scroll.getValue());

		for(Background bg : backgroundManager.getBackgrounds()) {
			boolean isSelected = backgroundManager.getCurrentBackground().equals(bg);
			float itemX = acX + 11 + offsetX;
			float itemY = acY + 35 + offsetY;
			float itemWidth = 102.5F;
			float itemHeight = 57.5F;

			// Draw selection highlight and glow effect
			if(isSelected) {
				// Outer glow
				nvg.drawGradientShadow(itemX - 1, itemY - 1, itemWidth + 2, itemHeight + 2, 7, new Color(255, 255, 255, 180),new Color(255, 255, 255, 180));
				// Inner highlight
				nvg.drawRoundedRect(itemX - 1, itemY - 1, itemWidth + 2, itemHeight + 2, 7, new Color(255, 255, 255, 180));
			}

			// Hover effect
			if(MouseUtils.isInside(mouseX, mouseY, itemX, itemY + scroll.getValue(), itemWidth, itemHeight)) {
				nvg.drawRoundedRect(itemX - 1, itemY - 1, itemWidth + 2, itemHeight + 2, 7, new Color(255, 255, 255, 100));
			}

			if(bg instanceof DefaultBackground) {
				DefaultBackground defBackground = (DefaultBackground) bg;

				if(bg.getId() == 999) {
					nvg.drawRoundedRect(acX + 11 + offsetX, acY + 35 + offsetY, 102.5F, 57.5F, 6, Color.BLACK);
					nvg.drawCenteredText(LegacyIcon.PLUS, acX + 10 + offsetX + (102.5F / 2), acY + 42.5F + offsetY + 13, Color.WHITE, 26, Fonts.LEGACYICON);
				} else {
					nvg.drawRoundedImage(defBackground.getImage(), acX + 11 + offsetX, acY + 35 + offsetY, 102.5F, 57.5F, 6);
				}
			}

            if(bg instanceof PanoramaBackground) {
                PanoramaBackground defBackground = (PanoramaBackground) bg;
                nvg.drawRoundedImage(defBackground.getImage(), acX + 11 + offsetX, acY + 35 + offsetY, 102.5F, 57.5F, 6);

            }

			if(bg instanceof CustomBackground) {
				CustomBackground cusBackground = (CustomBackground) bg;

				cusBackground.getTrashAnimation().setAnimation(MouseUtils.isInside(mouseX, mouseY, acX + 11 + offsetX, acY + 35 + offsetY + scroll.getValue(), 102.5F, 57.5F) ? 1.0F : 0.0F, 16);

				nvg.drawRoundedImage(cusBackground.getImage(), acX + 11 + offsetX, acY + 35 + offsetY, 102.5F, 57.5F, 6);
				nvg.drawText(LegacyIcon.TRASH, acX + offsetX + 100, acY + 38 + offsetY, palette.getMaterialRed((int) (cusBackground.getTrashAnimation().getValue() * 255)), 10, Fonts.LEGACYICON);
			}

			nvg.drawRoundedRectVarying(acX + offsetX + 11, acY + offsetY + 76.5F, 102.5F, 16, 0, 0, 6, 6, this.getBackgroundColor());
			nvg.drawCenteredText(bg.getName(), acX + offsetX + 11 + (102.5F / 2), acY + offsetY + 85, Color.WHITE, 10, Fonts.REGULAR);

			offsetX+=115;

			if(index % 2 == 0) {
				offsetY+=70;
				offsetX = 0;
				prevIndex++;
			}

			index++;
		}

		nvg.restore();

		scroll.setMaxScroll(prevIndex == 1 ? 0 : offsetY - (70 / 1.56F) - (index % 2 == 1 ? 70 : 0));
	}

	@Override
	public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		ScaledResolution sr = new ScaledResolution(mc);

		Shindo instance = Shindo.getInstance();
		FileManager fileManager = instance.getFileManager();
		BackgroundManager backgroundManager = instance.getProfileManager().getBackgroundManager();

		int acWidth = 240;
		int acHeight = 148;
		int acX = sr.getScaledWidth() / 2 - (acWidth / 2);
		int acY = sr.getScaledHeight() / 2 - (acHeight / 2);
		int offsetX = 0;
		int offsetY = (int) (0 + scroll.getValue());
		int index = 1;

		if(!MouseUtils.isInside(mouseX, mouseY, acX, acY, acWidth, acHeight) && !MouseUtils.isInside(mouseX, mouseY, sr.getScaledWidth() - 28 - 28, 6, 22, 22)){
			introAnimation.setDirection(Direction.BACKWARDS);
		}

		for(Background bg : backgroundManager.getBackgrounds()) {

			if(mouseButton == 0) {
				if(MouseUtils.isInside(mouseX, mouseY, acX + 11 + offsetX, acY + 35 + offsetY, 102.5F, 57.5F)) {

					if(bg.getId() == 999) {
						Multithreading.runAsync(() -> {
							File file = FileUtils.selectImageFile();
							File bgCacheDir = new File(fileManager.getCacheDir(), "background");

							if (file != null && bgCacheDir.exists() && file.exists() && FileUtils.getExtension(file).equals("png")) {
								File destFile = new File(bgCacheDir, file.getName());

								try {
									FileUtils.copyFile(file, destFile);
									backgroundManager.addCustomBackground(destFile);
								} catch (IOException ignored) {
								}
							}
						});
					} else {
                        if (bg instanceof PanoramaBackground) {
                            try{
                                Sound.play("shindo/audio/error.wav", false);
                            } catch (Exception ignored) {}
                        } else {
                            backgroundManager.setCurrentBackground(bg);
                        }

					}
				}

				if(bg instanceof CustomBackground && MouseUtils.isInside(mouseX, mouseY, acX + offsetX + 98, acY + 35.5F + offsetY, 14, 14)) {
					CustomBackground cusBackground = (CustomBackground) bg;

					if(backgroundManager.getCurrentBackground().equals(cusBackground)) {
						backgroundManager.setCurrentBackground(backgroundManager.getBackgroundById(0));
					}

					backgroundManager.removeCustomBackground(cusBackground);
				}
			}

			offsetX+=115;

			if(index % 2 == 0) {
				offsetY+=70;
				offsetX = 0;
			}

			index++;
		}
	}

	@Override
	public void keyTyped(char typedChar, int keyCode) {
		if(keyCode == Keyboard.KEY_ESCAPE) {
			introAnimation.setDirection(Direction.BACKWARDS);
		}
	}
}