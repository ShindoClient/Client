package com.shindoclient.management.quickplay

import com.shindoclient.management.quickplay.impl.ArcadeQuickPlay
import com.shindoclient.management.quickplay.impl.BedwarsQuickPlay
import com.shindoclient.management.quickplay.impl.DuelsQuickPlay
import com.shindoclient.management.quickplay.impl.MainLobbyQuickPlay
import com.shindoclient.management.quickplay.impl.MurderMysteryQuickPlay
import com.shindoclient.management.quickplay.impl.SkywarsQuickPlay
import com.shindoclient.management.quickplay.impl.TNTQuickPlay
import com.shindoclient.management.quickplay.impl.UHCQuickPlay
import java.util.ArrayList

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
