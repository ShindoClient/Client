package com.shindoclient.management.mods.impl

import com.shindoclient.utils.TimerUtils
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.utils.Multithreading
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.utils.ServerUtils
import com.shindoclient.management.mods.impl.hypixel.HypixelGameMode
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.events.impl.EventSendChat
import com.shindoclient.events.impl.EventReceivePacket
import net.minecraft.network.play.server.S2FPacketSetSlot
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.network.play.server.S45PacketTitle
import com.shindoclient.events.impl.EventSendPacket
import net.minecraft.network.play.client.C0EPacketClickWindow
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import net.minecraft.init.Items
import net.minecraft.item.Item
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

class HypixelMod : Mod(Icons.QUESTION_CIRCLE_24, TranslateText.HYPIXEL, TranslateText.HYPIXEL_DESCRIPTION, ModCategory.OTHER, "hytill", false) {
    private val autoggSetting = BooleanSetting(TranslateText.AUTO_GG, this, false)
    private val autoggDelaySetting = NumberSetting(TranslateText.AUTO_GG_DELAY, this, 3.0, 0.0, 5.0, true)

    private val autoglSetting = BooleanSetting(TranslateText.AUTO_GL, this, false)
    private val autoglDelaySetting = NumberSetting(TranslateText.AUTO_GL_DELAY, this, 1.0, 0.0, 5.0, true)

    private val autoPlaySetting = BooleanSetting(TranslateText.AUTO_PLAY, this, false)
    private val autoPlayDelaySetting = NumberSetting(TranslateText.AUTO_PLAY_DELAY, this, 3.0, 0.0, 5.0, true)

    private val autoTipSetting = BooleanSetting(TranslateText.AUTO_TIP, this, true)

    private val antiLSetting = BooleanSetting(TranslateText.ANTI_L, this, false)

    private val tipTimer = TimerUtils()

    private var currentMode: HypixelGameMode? = null

    init {
        instance = this
    }

    override fun setup() {
        currentMode = HypixelGameMode.SKYWARS_SOLO_NORMAL
    }

    @EventTarget fun onUpdate(event: EventUpdate?) {
        if (!ServerUtils.isHypixel()) {
            tipTimer.reset()
            return
        }

        val scoreboard = mc.theWorld.getScoreboard()

        if (scoreboard != null && scoreboard.getObjectiveInDisplaySlot(1) != null) {
            val title = ColorUtils.removeColorCode(scoreboard.getObjectiveInDisplaySlot(1).getDisplayName())

            if (title.contains("TNT RUN")) {
                currentMode = HypixelGameMode.TNT_RUN
            }

            if (title.contains("BOW SPLEEF")) {
                currentMode = HypixelGameMode.BOW_SPLEEF
            }

            if (title.contains("PVP RUN")) {
                currentMode = HypixelGameMode.PVP_RUN
            }

            if (title.contains("TNT TAG")) {
                currentMode = HypixelGameMode.TNT_TAG
            }

            if (title.contains("TNT WIZARDS")) {
                currentMode = HypixelGameMode.TNT_WIZARDS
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

    @EventTarget fun onSentChat(event: EventSendChat) {
        if (!ServerUtils.isHypixel()) {
            return
        }

        val message = event.getMessage()

        if (message.startsWith("/play")) {
            val mode: HypixelGameMode? = HypixelGameMode.Companion.getModeByCommand(message)

            if (mode != null) {
                currentMode = mode
            }
        }
    }

    @EventTarget fun onReceivePacket(event: EventReceivePacket) {
        if (!ServerUtils.isHypixel()) {
            return
        }

        if (event.getPacket() is S2FPacketSetSlot) {
            val slotPacket = event.getPacket() as S2FPacketSetSlot
            val stack = slotPacket.func_149174_e()

            if (stack != null && stack.getItem() == Items.paper &&
                (HypixelGameMode.Companion.isBedwars(currentMode) || HypixelGameMode.Companion.isTntGames(currentMode))
            ) {
                sendNextGame()
                return
            }
        }

        if (event.getPacket() is S02PacketChat) {
            val chatPacket = event.getPacket() as S02PacketChat
            val chatMessage = chatPacket.getChatComponent().getUnformattedText()

            if (antiLSetting.isToggled()) {
                val regex = Pattern.compile(".*\\b[Ll]+\\b.*")
                val matcher = regex.matcher(chatMessage)

                event.setCancelled(matcher.find())
            }

            if (autoglSetting.isToggled() && chatMessage.contains("The game starts in 5")) {
                Multithreading.schedule(Runnable {
                    mc.thePlayer.sendChatMessage("/achat gl")
                }, autoglDelaySetting.getValueInt().toLong(), TimeUnit.SECONDS)
            }
        }

        if (event.getPacket() is S45PacketTitle) {
            val titlePacket = event.getPacket() as S45PacketTitle

            if (titlePacket.getMessage() != null) {
                val title = titlePacket.getMessage().getFormattedText()

                if (autoggSetting.isToggled() && title.startsWith("\u00a76\u00a7l") && title.endsWith("\u00a7r")) {
                    Multithreading.schedule(Runnable {
                        mc.thePlayer.sendChatMessage("/achat gg")
                    }, autoggDelaySetting.getValueInt().toLong(), TimeUnit.SECONDS)
                }

                if (title.startsWith("\u00a76\u00a7l") && title.endsWith("\u00a7r") || title.startsWith("\u00a7c\u00a7lY") && title.endsWith("\u00a7r")) {
                    sendNextGame()
                }
            }
        }
    }

    @EventTarget fun onSendPacket(event: EventSendPacket) {
        if (!ServerUtils.isHypixel()) {
            return
        }

        if (event.getPacket() is C0EPacketClickWindow) {
            val packet = event.getPacket() as C0EPacketClickWindow
            val itemname: String

            if (packet.getClickedItem() == null) {
                return
            }

            itemname = packet.getClickedItem().getDisplayName()

            if (packet.getClickedItem().getDisplayName().startsWith("\u00a7a")) {
                val itemID = Item.getIdFromItem(packet.getClickedItem().getItem())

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
            Multithreading.schedule(Runnable {
                mc.thePlayer.sendChatMessage(currentMode!!.getCommand())
            }, autoPlayDelaySetting.getValueInt().toLong(), TimeUnit.SECONDS)
        }
    }

    companion object {
        val instance: HypixelMod?
    }
}