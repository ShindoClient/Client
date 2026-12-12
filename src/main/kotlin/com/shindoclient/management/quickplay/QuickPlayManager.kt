package com.shindoclient.management.quickplay

import com.shindoclient.management.quickplay.impl.*


class QuickPlayManager {
	private val quickPlays = ArrayList<QuickPlay>()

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

	fun getQuickPlays(): ArrayList<QuickPlay> {
		return quickPlays
	}
}
