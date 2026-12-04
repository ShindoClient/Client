package com.shindoclient.management.quickplay

import com.shindoclient.management.quickplay.impl.*

class QuickPlayManager {
	val quickPlays: ArrayList<QuickPlay?> = ArrayList<QuickPlay?>()

	init {
		quickPlays.add(ArcadeQuickPlay())
		quickPlays.add(BedwarsQuickPlay())
		quickPlays.add(DuelsQuickPlay())
		quickPlays.add(MainLobbyQuickPlay())
		quickPlays.add(MurderMysteryQuickPlay())
		quickPlays.add(SkywarsQuickPlay())
		quickPlays.add(TNTQuickPlay())
		quickPlays.add(UHCQuickPlay())
	}
}
