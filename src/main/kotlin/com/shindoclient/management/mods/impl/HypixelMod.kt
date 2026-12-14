package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.events.impl.EventSendChat
import com.shindoclient.events.impl.EventSendPacket
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.impl.hypixel.HypixelGameMode
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.Multithreading.schedule
import com.shindoclient.utils.ServerUtils.isHypixel
import com.shindoclient.utils.TimerUtils
import net.minecraft.init.Items
import net.minecraft.item.Item
import net.minecraft.network.play.client.C0EPacketClickWindow
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.network.play.server.S2FPacketSetSlot
import net.minecraft.network.play.server.S45PacketTitle
import java.util.*
import java.util.concurrent.TimeUnit
import java.util.regex.Matcher
import java.util.regex.Pattern
import kotlin.concurrent.Volatile

class HypixelMod: Mod(Lucide.CircleQuestionMark, TranslateText.HYPIXEL, TranslateText.HYPIXEL_DESCRIPTION, ModCategory.OTHER, "hytill", false) {
	private val autoggSetting = BooleanSetting(TranslateText.AUTO_GG, this, false)
	private val autoggDelaySetting = NumberSetting(TranslateText.AUTO_GG_DELAY, this, 3.0, 0.0, 5.0, true)

	private val autoglSetting = BooleanSetting(TranslateText.AUTO_GL, this, false)
	private val autoglDelaySetting = NumberSetting(TranslateText.AUTO_GL_DELAY, this, 1.0, 0.0, 5.0, true)

	private val autoPlaySetting = BooleanSetting(TranslateText.AUTO_PLAY, this, false)
	private val autoPlayDelaySetting = NumberSetting(TranslateText.AUTO_PLAY_DELAY, this, 3.0, 0.0, 5.0, true)

	private val autoTipSetting = BooleanSetting(TranslateText.AUTO_TIP, this, true)

	private val antiLSetting = BooleanSetting(TranslateText.ANTI_L, this, false)

	private val tipTimer = TimerUtils()

	@Volatile private var currentMode: HypixelGameMode? = null

	init {
		instance = this
	}

	override fun setup() {
		currentMode = HypixelGameMode.SKYWARS_SOLO_NORMAL
	}

	@EventTarget
	fun onUpdate(event: EventUpdate?) {
		if (!isHypixel()) {
			tipTimer.reset()
			return
		}

		val scoreboard = mc.theWorld.scoreboard

		if (scoreboard?.getObjectiveInDisplaySlot(1) != null) {
			val title = ColorUtils.removeColorCode(scoreboard.getObjectiveInDisplaySlot(1).displayName)

			when {
				"TNT RUN"     in title -> currentMode = HypixelGameMode.TNT_RUN
				"BOW SPLEEF"  in title -> currentMode = HypixelGameMode.BOW_SPLEEF
				"PVP RUN"     in title -> currentMode = HypixelGameMode.PVP_RUN
				"TNT TAG"     in title -> currentMode = HypixelGameMode.TNT_TAG
				"TNT WIZARDS" in title -> currentMode = HypixelGameMode.TNT_WIZARDS
			}
		}

		if (autoTipSetting.isToggled()) {
			if (tipTimer.delay(1200000)) {
				mc.thePlayer.sendChatMessage("/tip all")
				tipTimer.reset()
			}
		} else {
			tipTimer.reset()
		}
	}

	@EventTarget
	fun EventSendChat.onSentChat() {
		if (!isHypixel()) {
			return
		}

		val message = this.message

		if (message.startsWith("/play")) {
			val mode: HypixelGameMode? = HypixelGameMode.getModeByCommand(message)

			if (mode != null) {
				currentMode = mode
			}
		}
	}

	private val ANTI_L_PATTERN: Pattern = Pattern.compile(".*\\b[Ll]+\\b.*")


	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (!isHypixel()) {
			return
		}

		if (event.packet is S2FPacketSetSlot) {
			val slotPacket = event.packet as S2FPacketSetSlot
			val stack = slotPacket.func_149174_e()

			if (stack != null && stack.item == Items.paper && stack.hasDisplayName() && stack.getDisplayName()
					.lowercase(Locale.getDefault())
					.contains("play again") && (HypixelGameMode.isBedwars(currentMode!!) || HypixelGameMode.isTntGames(currentMode!!))) {
				sendNextGame()
				return
			}
		}

		if (event.packet is S02PacketChat) {
			val chatPacket = event.packet as S02PacketChat
			if (chatPacket.chatComponent == null) {
				return
			}
			val chatMessage = chatPacket.chatComponent.unformattedText

			if (antiLSetting.isToggled()) {
				val matcher: Matcher = ANTI_L_PATTERN.matcher(chatMessage)
				if (matcher.find()) {
					event.isCancelled = true
				}
			}

			if (autoglSetting.isToggled() && chatMessage.contains("The game starts in 5")) {
				schedule(Runnable {
					mc.addScheduledTask(Runnable {
						if (mc.thePlayer != null) {
							mc.thePlayer.sendChatMessage("/achat gl")
						}
					})
				}, autoglDelaySetting.getValueInt().toLong(), TimeUnit.SECONDS)
			}
		}

		if (event.packet is S45PacketTitle) {
			val titlePacket = event.packet as S45PacketTitle

			if (titlePacket.message != null) {
				val title = titlePacket.message.formattedText

				if (autoggSetting.isToggled() && title.startsWith("\u00a76\u00a7l") && title.endsWith("\u00a7r")) {
					schedule(Runnable {
						mc.addScheduledTask(Runnable {
							if (mc.thePlayer != null) {
								mc.thePlayer.sendChatMessage("/achat gg")
							}
						})
					}, autoggDelaySetting.getValueInt().toLong(), TimeUnit.SECONDS)
				}

				if (title.startsWith("\u00a76\u00a7l") && title.endsWith("\u00a7r") || title.startsWith("\u00a7c\u00a7lY") && title.endsWith("\u00a7r")) {
					sendNextGame()
				}
			}
		}
	}

	@EventTarget
	fun EventSendPacket.onSendPacket() {
		if (!isHypixel()) {
			return
		}

		if (this.packet is C0EPacketClickWindow) {
			val packet = this.packet as C0EPacketClickWindow
			val itemname: String

			if (packet.clickedItem == null) {
				return
			}

			itemname = packet.clickedItem.getDisplayName()

			if (packet.clickedItem.getDisplayName().startsWith("\u00a7a")) {
				val itemID = Item.getIdFromItem(packet.clickedItem.item)

				if (itemID == 381 || itemID == 368) {
					if (itemname.contains("SkyWars")) {
						if (itemname.contains("Doubles")) {
							if (itemname.contains("Normal")) {
								currentMode = HypixelGameMode.SKYWARS_DOUBLES_NORMAL
							} else if (itemname.contains("Insane")) {
								currentMode = HypixelGameMode.SKYWARS_DOUBLES_INSANE
							}
						} else if (itemname.contains("Solo")) {
							if (itemname.contains("Normal")) {
								currentMode = HypixelGameMode.SKYWARS_SOLO_NORMAL
							} else if (itemname.contains("Insane")) {
								currentMode = HypixelGameMode.SKYWARS_SOLO_INSANE
							}
						}
					}
				} else if (itemID == 355) {
					if (itemname.contains("Bed Wars")) {
						if (itemname.contains("4v4")) {
							currentMode = HypixelGameMode.BEDWARS_4V4
						} else if (itemname.contains("3v3")) {
							currentMode = HypixelGameMode.BEDWARS_3V3
						} else if (itemname.contains("Doubles")) {
							currentMode = HypixelGameMode.BEDWARS_DOUBLES
						} else if (itemname.contains("Solo")) {
							currentMode = HypixelGameMode.BEDWARS_SOLO
						}
					}
				} else if (itemID == 397) {
					if (itemname.contains("UHC Duel")) {
						if (itemname.contains("1v1")) {
							currentMode = HypixelGameMode.UHC_DUEL_1V1
						} else if (itemname.contains("2v2")) {
							currentMode = HypixelGameMode.UHC_DUEL_2V2
						} else if (itemname.contains("4v4")) {
							currentMode = HypixelGameMode.UHC_DUEL_4V4
						} else if (itemname.contains("Player FFA")) {
							currentMode = HypixelGameMode.UHC_DUEL_MEETUP
						}
					}
				}
			}
		}
	}

	private fun sendNextGame() {
		if (autoPlaySetting.isToggled()) {
			val mode = currentMode ?: return
			schedule(Runnable {
				mc.addScheduledTask(Runnable {
					if (mc.thePlayer != null) {
						mc.thePlayer.sendChatMessage(mode.getCommand())
					}
				})
			}, autoPlayDelaySetting.getValueInt().toLong(), TimeUnit.SECONDS)
		}
	}

	companion object {
		private lateinit var instance: HypixelMod

		@JvmStatic
		fun getInstance(): HypixelMod {
			return instance
		}
	}
}