package com.shindoclient.management.language

import com.shindoclient.animation.simple.SimpleAnimation
import net.minecraft.util.ResourceLocation

enum class Language: Translatable {
	JAPANESE("ja-jp", "日本語 (日本)", ResourceLocation("shindo/flag/ja.webp")), CHINESE("zh-cn", "中文 (中國)", ResourceLocation("shindo/flag/cn.webp")), ENGLISHGB("en-gb", "English (United Kingdom)", ResourceLocation("shindo/flag/gb.webp")),
	ENGLISH("en-us", "English (United States)", ResourceLocation("shindo/flag/us.webp")), FRENCH("fr-fr", "Français (France)", ResourceLocation("shindo/flag/fr.webp")),
	SPANISH("es-es", "Español (España)", ResourceLocation("shindo/flag/es.webp")), VIETNAMESE("vi-vn", "Tiếng Việt (Việt Nam)", ResourceLocation("shindo/flag/vn.webp")),
	RUSSIAN("ru-ru", "русский (россия)", ResourceLocation("shindo/flag/ru.webp")), PORTUGESE("pt-pt", "Português (Portugal)", ResourceLocation("shindo/flag/pt.webp")), PERSIAN("fa-ir", "Fārsi (Irān)", ResourceLocation("shindo/flag/ir.webp")),
	LOLCAT("lc-koc", "LOLCAT (Kinduim ov catos)", ResourceLocation("shindo/flag/koc.webp"));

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
