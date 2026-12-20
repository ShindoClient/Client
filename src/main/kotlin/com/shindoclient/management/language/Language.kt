package com.shindoclient.management.language

import com.shindoclient.animation.simple.SimpleAnimation
import net.minecraft.util.ResourceLocation

enum class Language: Translatable {
	JAPANESE("ja-jp", "日本語 (日本)", ResourceLocation("shindo/flag/ja.png")), CHINESE("zh-cn", "中文 (中國)", ResourceLocation("shindo/flag/cn.png")), ENGLISHGB("en-gb", "English (United Kingdom)", ResourceLocation("shindo/flag/gb.png")),
	ENGLISH("en-us", "English (United States)", ResourceLocation("shindo/flag/us.png")), FRENCH("fr-fr", "Français (France)", ResourceLocation("shindo/flag/fr.png")),
	SPANISH("es-es", "Español (España)", ResourceLocation("shindo/flag/es.png")), VIETNAMESE("vi-vn", "Tiếng Việt (Việt Nam)", ResourceLocation("shindo/flag/vn.png")),
	RUSSIAN("ru-ru", "русский (россия)", ResourceLocation("shindo/flag/ru.png")), PORTUGESE("pt-pt", "Português (Portugal)", ResourceLocation("shindo/flag/pt.png")), PERSIAN("fa-ir", "Fārsi (Irān)", ResourceLocation("shindo/flag/ir.png")),
	LOLCAT("lc-koc", "LOLCAT (Kinduim ov catos)", ResourceLocation("shindo/flag/koc.png"));

	private var animation: SimpleAnimation = SimpleAnimation()

	private val id: String
	private val tname: String
	private val flag: ResourceLocation

	constructor(id: String, name: String, flag: ResourceLocation) {
		this.id = id
		this.tname = name
		this.flag = flag
	}

	fun getId(): String {
		return id
	}

	fun getName(): String {
		return tname
	}

	// Translatable: a language is displayed by its native name and identified by its id,
	// so it can be used directly as an Option inside a ComboSetting.
	override fun getText(): String {
		return tname
	}

	override fun getKey(): String {
		return id
	}

	fun getFlag(): ResourceLocation {
		return flag
	}

	fun getAnimation(): SimpleAnimation {
		return animation
	}

	companion object {
		fun getLanguageById(id: String?): Language {
			for (lang in entries) {
				if (lang.id == id) {
					return lang
				}
			}

			return ENGLISHGB
		}
	}
}
