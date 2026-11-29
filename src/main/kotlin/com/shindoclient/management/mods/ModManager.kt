package com.shindoclient.management.mods

import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.utils.Sound
import com.shindoclient.management.mods.impl.ItemPhysicsMod
import com.shindoclient.management.mods.impl.Items2DMod
import com.shindoclient.management.mods.impl.UHCOverlayMod
import com.shindoclient.management.mods.impl.Skin3DMod
import com.shindoclient.management.mods.impl.WaveyCapesMod
import com.shindoclient.management.mods.impl.ChatMod
import com.shindoclient.management.mods.impl.EarsMod
import com.shindoclient.management.mods.impl.MoBendsMod
import com.shindoclient.management.mods.impl.HypixelMod
import com.shindoclient.management.mods.impl.FemaleGenderMod
import com.shindoclient.management.mods.impl.NametagMod
import com.shindoclient.management.mods.impl.AsyncScreenshotMod
import com.shindoclient.management.mods.impl.FPSBoostMod
import com.shindoclient.management.mods.impl.RawInputMod
import com.shindoclient.management.mods.impl.InventoryMod
import com.shindoclient.management.mods.impl.ShinyPotsMod
import com.shindoclient.management.mods.impl.SlowSwingMod
import com.shindoclient.management.mods.impl.TabEditorMod
import com.shindoclient.management.mods.impl.AnimationsMod
import com.shindoclient.management.mods.impl.ClearGlassMod
import com.shindoclient.management.mods.impl.DamageTiltMod
import com.shindoclient.management.mods.impl.FPSLimiterMod
import com.shindoclient.management.mods.impl.FPSSpooferMod
import com.shindoclient.management.mods.impl.GlintColorMod
import com.shindoclient.management.mods.impl.JumpCircleMod
import com.shindoclient.management.mods.impl.HitDelayFixMod
import com.shindoclient.management.mods.impl.SuperHeroFxMod
import com.shindoclient.management.mods.impl.TimeChangerMod
import com.shindoclient.management.mods.impl.ChatTranslateMod
import com.shindoclient.management.mods.impl.EntityCullingMod
import com.shindoclient.management.mods.impl.SoundSubtitlesMod
import com.shindoclient.management.mods.impl.WeatherChangerMod
import com.shindoclient.management.mods.impl.MinimalViewBobbingMod
import com.shindoclient.management.mods.impl.AppleSkinMod
import com.shindoclient.management.mods.impl.ArmorStatusMod
import com.shindoclient.management.mods.impl.ArrayListMod
import com.shindoclient.management.mods.impl.AutoTextMod
import com.shindoclient.management.mods.impl.BlockInfoMod
import com.shindoclient.management.mods.impl.BlockOverlayMod
import com.shindoclient.management.mods.impl.BloodParticlesMod
import com.shindoclient.management.mods.impl.BorderlessFullscreenMod
import com.shindoclient.management.mods.impl.BossHealthMod
import com.shindoclient.management.mods.impl.BowZoomMod
import com.shindoclient.management.mods.impl.BreadcrumbsMod
import com.shindoclient.management.mods.impl.CalendarMod
import com.shindoclient.management.mods.impl.ChunkAnimatorMod
import com.shindoclient.management.mods.impl.ChunkBordersMod
import com.shindoclient.management.mods.impl.ClearWaterMod
import com.shindoclient.management.mods.impl.ClockMod
import com.shindoclient.management.mods.impl.ColorSaturationMod
import com.shindoclient.management.mods.impl.ComboCounterMod
import com.shindoclient.management.mods.impl.CompassMod
import com.shindoclient.management.mods.impl.CoordsMod
import com.shindoclient.management.mods.impl.CPSDisplayMod
import com.shindoclient.management.mods.impl.CrosshairMod
import com.shindoclient.management.mods.impl.CustomHeldItemsMod
import com.shindoclient.management.mods.impl.DamageParticlesMod
import com.shindoclient.management.mods.impl.DamageTintMod
import com.shindoclient.management.mods.impl.DayCounterMod
import com.shindoclient.management.mods.impl.DiscordRPCMod
import com.shindoclient.management.mods.impl.FarCameraMod
import com.shindoclient.management.mods.impl.FovModifierMod
import com.shindoclient.management.mods.impl.FPSDisplayMod
import com.shindoclient.management.mods.impl.FreelookMod
import com.shindoclient.management.mods.impl.FullbrightMod
import com.shindoclient.management.mods.impl.GodbridgeAssistMod
import com.shindoclient.management.mods.impl.HealthDisplayMod
import com.shindoclient.management.mods.impl.HitBoxMod
import com.shindoclient.management.mods.impl.HitColorMod
import com.shindoclient.management.mods.impl.HorseStatsMod
import com.shindoclient.management.mods.impl.HypixelQuickPlayMod
import com.shindoclient.management.mods.impl.ImageDisplayMod
import com.shindoclient.management.mods.impl.InventoryDisplayMod
import com.shindoclient.management.mods.impl.ItemInfoMod
import com.shindoclient.management.mods.impl.KeystrokesMod
import com.shindoclient.management.mods.impl.KillEffectsMod
import com.shindoclient.management.mods.impl.KillSoundsMod
import com.shindoclient.management.mods.impl.MechvibesMod
import com.shindoclient.management.mods.impl.MemoryUsageMod
import com.shindoclient.management.mods.impl.MinemenMod
import com.shindoclient.management.mods.impl.MinimalDamageShakeMod
import com.shindoclient.management.mods.impl.MinimapMod
import com.shindoclient.management.mods.impl.ModernHotbarMod
import com.shindoclient.management.mods.impl.MotionBlurMod
import com.shindoclient.management.mods.impl.MouseStrokesMod
import com.shindoclient.management.mods.impl.NameDisplayMod
import com.shindoclient.management.mods.impl.NameProtectMod
import com.shindoclient.management.mods.impl.OverlayEditorMod
import com.shindoclient.management.mods.impl.PackDisplayMod
import com.shindoclient.management.mods.impl.ParticleCustomizerMod
import com.shindoclient.management.mods.impl.PingDisplayMod
import com.shindoclient.management.mods.impl.PlayerCounterMod
import com.shindoclient.management.mods.impl.PlayerDisplayMod
import com.shindoclient.management.mods.impl.PlayerListMod
import com.shindoclient.management.mods.impl.PlayerPredicatorMod
import com.shindoclient.management.mods.impl.PlayTimeDisplayMod
import com.shindoclient.management.mods.impl.PotionCounterMod
import com.shindoclient.management.mods.impl.PotionStatusMod
import com.shindoclient.management.mods.impl.ProjectileTrailMod
import com.shindoclient.management.mods.impl.QuickSwitchMod
import com.shindoclient.management.mods.impl.ReachCirclesMod
import com.shindoclient.management.mods.impl.ReachDisplayMod
import com.shindoclient.management.mods.impl.RearviewMod
import com.shindoclient.management.mods.impl.ScoreboardMod
import com.shindoclient.management.mods.impl.ServerIPDisplayMod
import com.shindoclient.management.mods.impl.SessionInfoMod
import com.shindoclient.management.mods.impl.SkinProtectMod
import com.shindoclient.management.mods.impl.SoundModifierMod
import com.shindoclient.management.mods.impl.SpeedometerMod
import com.shindoclient.management.mods.impl.StopwatchMod
import com.shindoclient.management.mods.impl.TaplookMod
import com.shindoclient.management.mods.impl.TargetIndicatorMod
import com.shindoclient.management.mods.impl.TargetInfoMod
import com.shindoclient.management.mods.impl.TNTTimerMod
import com.shindoclient.management.mods.impl.ToggleSneakMod
import com.shindoclient.management.mods.impl.ToggleSprintMod
import com.shindoclient.management.mods.impl.WaypointMod
import com.shindoclient.management.mods.impl.WeatherDisplayMod
import com.shindoclient.management.mods.impl.ZoomMod
import com.shindoclient.management.mods.settings.Setting
import java.util.Arrays

class ModManager {
    val mods: java.util.ArrayList<Mod> = java.util.ArrayList<Mod>()
    val settings: java.util.ArrayList<Setting> = java.util.ArrayList<Setting>()

    fun init() {
        mods.add(AnimationsMod())
        mods.add(AppleSkinMod())
        mods.add(ArmorStatusMod())
        mods.add(ArrayListMod())
        mods.add(AsyncScreenshotMod())
        mods.add(AutoTextMod())
        mods.add(BlockInfoMod())
        mods.add(BlockOverlayMod())
        mods.add(BloodParticlesMod())
        mods.add(BorderlessFullscreenMod())
        mods.add(BossHealthMod())
        mods.add(BowZoomMod())
        mods.add(BreadcrumbsMod())
        mods.add(CalendarMod())
        mods.add(ChatMod())
        mods.add(ChatTranslateMod())
        mods.add(ChunkAnimatorMod())
        mods.add(ChunkBordersMod())
        mods.add(ClearGlassMod())
        mods.add(ClearWaterMod())
        mods.add(ClockMod())
        mods.add(ColorSaturationMod())
        mods.add(ComboCounterMod())
        mods.add(CompassMod())
        mods.add(CoordsMod())
        mods.add(CPSDisplayMod())
        mods.add(CrosshairMod())
        mods.add(CustomHeldItemsMod())
        mods.add(DamageParticlesMod())
        mods.add(DamageTiltMod())
        mods.add(DamageTintMod())
        mods.add(DayCounterMod())
        mods.add(DiscordRPCMod())
        mods.add(EarsMod())
        mods.add(EntityCullingMod())
        mods.add(FarCameraMod())
        mods.add(FemaleGenderMod())
        mods.add(FovModifierMod())
        mods.add(FPSBoostMod())
        mods.add(FPSDisplayMod())
        mods.add(FPSLimiterMod())
        mods.add(FPSSpooferMod())
        mods.add(FreelookMod())
        mods.add(FullbrightMod())
        mods.add(GlintColorMod())
        mods.add(InternalSettingsMod())
        mods.add(GodbridgeAssistMod())
        mods.add(HealthDisplayMod())
        mods.add(HitBoxMod())
        mods.add(HitColorMod())
        mods.add(HitDelayFixMod())
        mods.add(HorseStatsMod())
        mods.add(HypixelMod())
        mods.add(HypixelQuickPlayMod())
        mods.add(ImageDisplayMod())
        mods.add(InventoryDisplayMod())
        mods.add(InventoryMod())
        mods.add(ItemInfoMod())
        mods.add(ItemPhysicsMod())
        mods.add(Items2DMod())
        mods.add(JumpCircleMod())
        mods.add(KeystrokesMod())
        mods.add(KillEffectsMod())
        mods.add(KillSoundsMod())
        mods.add(MechvibesMod())
        mods.add(MemoryUsageMod())
        mods.add(MinemenMod())
        mods.add(MinimalDamageShakeMod())
        mods.add(MinimalViewBobbingMod())
        mods.add(MinimapMod())
        mods.add(MoBendsMod())
        mods.add(ModernHotbarMod())
        mods.add(MotionBlurMod())
        mods.add(MouseStrokesMod())
        mods.add(NameDisplayMod())
        mods.add(NameProtectMod())
        mods.add(NametagMod())
        mods.add(OverlayEditorMod())
        mods.add(PackDisplayMod())
        mods.add(ParticleCustomizerMod())
        mods.add(PingDisplayMod())
        mods.add(PlayerCounterMod())
        mods.add(PlayerDisplayMod())
        mods.add(PlayerListMod())
        mods.add(PlayerPredicatorMod())
        mods.add(PlayTimeDisplayMod())
        mods.add(PotionCounterMod())
        mods.add(PotionStatusMod())
        mods.add(ProjectileTrailMod())
        mods.add(QuickSwitchMod())
        mods.add(RawInputMod())
        mods.add(ReachCirclesMod())
        mods.add(ReachDisplayMod())
        mods.add(RearviewMod())
        mods.add(ScoreboardMod())
        mods.add(ServerIPDisplayMod())
        mods.add(SessionInfoMod())
        mods.add(ShinyPotsMod())
        mods.add(Skin3DMod())
        mods.add(SkinProtectMod())
        mods.add(SlowSwingMod())
        mods.add(SoundModifierMod())
        mods.add(SoundSubtitlesMod())
        mods.add(SpeedometerMod())
        mods.add(StopwatchMod())
        mods.add(SuperHeroFxMod())
        mods.add(TabEditorMod())
        mods.add(TaplookMod())
        mods.add(TargetIndicatorMod())
        mods.add(TargetInfoMod())
        mods.add(TimeChangerMod())
        mods.add(TNTTimerMod())
        mods.add(ToggleSneakMod())
        mods.add(ToggleSprintMod())
        mods.add(UHCOverlayMod())
        mods.add(WaveyCapesMod())
        mods.add(WaypointMod())
        mods.add(WeatherChangerMod())
        mods.add(WeatherDisplayMod())
        mods.add(ZoomMod())
    }

    fun getModByTranslateKey(key: String?): Mod? {
        for (m in mods) {
            if (m.getNameKey() == key) {
                return m
            }
        }

        return null
    }

    val hudMods: ArrayList<HUDMod?>
        get() {
            val result = java.util.ArrayList<HUDMod?>()

            for (m in mods) {
                if (m is HUDMod && m.isDraggable()) {
                    result.add(m)
                }
            }

            return result
        }

    fun getSettingsByMod(m: Mod?): java.util.ArrayList<Setting?>? {
        val result = java.util.ArrayList<Setting?>()

        for (s in settings) {
            if (s.getParent() == m) {
                result.add(s)
            }
        }

        if (result.isEmpty()) {
            return null
        }

        return result
    }

    fun getWords(mod: Mod?): String {
        var result = ""

        for (m in mods) {
            if (m == mod) {
                result = result + m.getName() + " "
            }
        }

        for (s in settings) {
            if (s.getParent() == mod) {
                result = result + s.getName() + " "
            }
        }

        for (m in mods) {
            if (m == mod && m.getAlias() != "\u200B") {
                result = result + m.getAlias() + " "
            }
        }

        return result
    }

    fun addSettings(vararg settingsList: Setting?) {
        settings.addAll(Arrays.asList<Setting?>(*settingsList))
    }

    fun disableAll() {
        for (m in mods) {
            m.setToggled(false)
        }
        InternalSettingsMod.Companion.getInstance().setToggled(true)
    }

    fun playToggleSound(toggled: Boolean) {
        if (toggled) {
            Sound.Companion.play("shindo/audio/positive.wav", true)
        } else {
            Sound.Companion.play("shindo/audio/negative.wav", true)
        }
    }
}

