package com.shindoclient.management.command.impl;

import com.shindoclient.logger.GlideLogger;
import com.shindoclient.management.command.Command;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.impl.ChatTranslateMod;
import com.shindoclient.management.mods.settings.impl.ComboSetting;
import com.shindoclient.management.mods.settings.impl.combo.Option;
import com.shindoclient.utils.Multithreading;
import com.shindoclient.utils.translate.Translator;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class TranslateCommand extends Command {

	private String to = Translator.JAPANESE;
	
	public TranslateCommand() {
		super("translate");
	}

	@Override
	public void onCommand(String message) {
		
		ComboSetting setting = ChatTranslateMod.getInstance().getLanguageSetting();
		Option option = setting.getOption();
		
		if(option.getTranslate().equals(TranslateText.JAPANESE)) {
			to = Translator.JAPANESE;
		} else if(option.getTranslate().equals(TranslateText.ENGLISH)) {
			to = Translator.ENGLISH;
		} else if(option.getTranslate().equals(TranslateText.CHINESE)) {
			to = Translator.CHINESE_SIMPLIFIED;
		} else if(option.getTranslate().equals(TranslateText.POLISH)) {
			to = Translator.POLISH;
		}
		
		String text = message;
		
		Multithreading.runAsync(()-> {
			try {
				mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(EnumChatFormatting.GREEN + "[Translate] " + EnumChatFormatting.WHITE + Translator.translate(text, Translator.AUTO_DETECT, to)));
			} catch (Exception e) {
				GlideLogger.error("Failed translate", e);
			}
		});
	}
}
