package com.shindoclient.management.mods.impl

import com.google.common.base.Predicate
import com.google.common.collect.Iterables
import com.google.common.collect.Lists
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.render.RenderUtils
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.utils.GlUtils
import net.minecraft.util.EnumChatFormatting
import net.minecraft.scoreboard.ScoreObjective
import net.minecraft.scoreboard.Score
import net.minecraft.scoreboard.ScorePlayerTeam
import com.shindoclient.events.impl.EventRenderScoreboard
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import java.awt.Color
import java.util.Collections
import kotlin.math.max

class ScoreboardMod : HUDMod(Icons.TEXT_WORD_COUNT_24, TranslateText.SCOREBOARD, TranslateText.SCOREBOARD_DESCRIPTION, "", false) {
    private var objective: ScoreObjective? = null
    private var isFirstLoad = false

    private val backgroundSetting = BooleanSetting(TranslateText.BACKGROUND, this, true)
    private val numberSetting = BooleanSetting(TranslateText.NUMBER, this, true)
    private val shadowSetting = BooleanSetting(TranslateText.SHADOW, this, false)

    @EventTarget fun onRender2D(event: EventRender2D?) {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        if (isFirstLoad) {
            isFirstLoad = false
        }

        if (mc.isSingleplayer()) {
            objective = null
        }

        if (objective != null) {
            val scoreboard = objective!!.getScoreboard()
            var scores = scoreboard.getSortedScores(objective)
            val filteredScores: MutableList<Score> = Lists.newArrayList<Score>(Iterables.filter<Score>(scores, Predicate { p_apply_1_: Score ->
                p_apply_1_.getPlayerName() != null && !p_apply_1_.getPlayerName().startsWith("#")
            }))
            Collections.reverse(filteredScores)

            nvg.setupAndDraw(Runnable {
                if (shadowSetting.isToggled()) {
                    this.drawShadow(0f, 0f, this.getWidth() / this.getScale(), this.getHeight() / this.getScale(), 0f)
                }
            })

            if (filteredScores.size > 15) {
                scores = Lists.newArrayList<Score?>(Iterables.skip<Score?>(filteredScores, scores.size - 15))
            } else {
                scores = filteredScores
            }

            var maxWidth = fr.getStringWidth(objective!!.getDisplayName())

            for (score in scores) {
                val scoreplayerteam = scoreboard.getPlayersTeam(score.getPlayerName())
                var s = ScorePlayerTeam.formatPlayerName(scoreplayerteam, score.getPlayerName())

                if (numberSetting.isToggled()) {
                    s += ": " + EnumChatFormatting.RED + score.getScorePoints()
                }

                maxWidth = max(maxWidth, mc.fontRendererObj.getStringWidth(s))
            }

            var index = 0

            GlUtils.startScale(this.getX().toFloat(), this.getY().toFloat(), this.getScale())

            for (score in scores) {
                index++

                val scoreplayerteam = scoreboard.getPlayersTeam(score.getPlayerName())
                val playerName = ScorePlayerTeam.formatPlayerName(scoreplayerteam, score.getPlayerName())
                val scorePoints = EnumChatFormatting.RED.toString() + "" + score.getScorePoints()

                RenderUtils.drawRect(this.getX()
                    .toFloat(), (this.getY() + (index * fr.FONT_HEIGHT) + 1).toFloat(), (maxWidth + 4).toFloat(), fr.FONT_HEIGHT.toFloat(), if (backgroundSetting.isToggled()) ColorUtils.getColorByInt(1342177280) else Color(0, 0, 0, 0))

                fr.drawString(playerName, this.getX() + 2, this.getY() + (index * fr.FONT_HEIGHT) + 1, 553648127)

                if (numberSetting.isToggled()) {
                    fr.drawString(scorePoints, (this.getX() + 2 + maxWidth + 2) - fr.getStringWidth(scorePoints), this.getY() + (index * fr.FONT_HEIGHT) + 1, 553648127)
                }

                if (index == scores.size) {
                    val displayName = objective!!.getDisplayName()

                    RenderUtils.drawRect(this.getX().toFloat(), this.getY()
                        .toFloat(), (2 + maxWidth + 2).toFloat(), fr.FONT_HEIGHT.toFloat(), if (backgroundSetting.isToggled()) ColorUtils.getColorByInt(1610612736) else Color(0, 0, 0, 0))
                    RenderUtils.drawRect(this.getX()
                        .toFloat(), (this.getY() + fr.FONT_HEIGHT).toFloat(), (2 + maxWidth + 2).toFloat(), 1f, if (backgroundSetting.isToggled()) ColorUtils.getColorByInt(1610612736) else Color(0, 0, 0, 0))

                    fr.drawString(displayName, this.getX() + 2 + maxWidth / 2 - fr.getStringWidth(displayName) / 2, this.getY() + 1, 553648127)
                }
            }

            GlUtils.stopScale()

            val lastMaxWidth = maxWidth + 4
            val lastMaxHeight = (index * fr.FONT_HEIGHT) + 10

            this.setWidth(lastMaxWidth)
            this.setHeight(lastMaxHeight)
        }
    }

    @EventTarget fun onRenderScoreboard(event: EventRenderScoreboard) {
        event.setCancelled(true)
        objective = event.getObjective()
    }
}
