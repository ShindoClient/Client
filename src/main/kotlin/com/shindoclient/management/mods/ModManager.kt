package com.shindoclient.management.mods

import com.shindoclient.management.mods.impl.*
import com.shindoclient.management.mods.settings.Setting
import com.shindoclient.utils.Sound


class ModManager {
    private val mods: ArrayList<Mod> = ArrayList()
    private val settings: ArrayList<Setting> = ArrayList()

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

    fun getMods(): ArrayList<Mod> {
        return mods
    }

    fun getModByTranslateKey(key: String?): Mod? {
        for (m in mods) {
            if (m.getNameKey() == key) {
                return m
            }
        }

        return null
    }

    fun getHudMods(): ArrayList<HUDMod?> {
        val result = ArrayList<HUDMod?>()

        for (m in mods) {
            if (m is HUDMod && m.isDraggable()) {
                result.add(m)
            }
        }

        return result
    }

    fun getSettings(): ArrayList<Setting> {
        return settings
    }

    fun getSettingsByMod(m: Mod): ArrayList<Setting>? {
        val result = ArrayList<Setting>()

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

    fun addSettings(vararg settingsList: Setting) {
        settings.addAll(listOf(*settingsList))
    }

    fun disableAll() {
        for (m in mods) {
            m.setToggled(false)
        }
        InternalSettingsMod.getInstance().setToggled(true)
    }

    fun playToggleSound(toggled: Boolean) {
        if (toggled) {
            Sound.play("shindo/audio/positive.wav", true)
        } else {
            Sound.play("shindo/audio/negative.wav", true)
        }
    }
}

