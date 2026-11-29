package com.shindoclient.management.quickplay;

import java.util.ArrayList;

import com.shindoclient.management.quickplay.impl.ArcadeQuickPlay;
import com.shindoclient.management.quickplay.impl.BedwarsQuickPlay;
import com.shindoclient.management.quickplay.impl.DuelsQuickPlay;
import com.shindoclient.management.quickplay.impl.MainLobbyQuickPlay;
import com.shindoclient.management.quickplay.impl.MurderMysteryQuickPlay;
import com.shindoclient.management.quickplay.impl.SkywarsQuickPlay;
import com.shindoclient.management.quickplay.impl.TNTQuickPlay;
import com.shindoclient.management.quickplay.impl.UHCQuickPlay;

public class QuickPlayManager {

	private ArrayList<QuickPlay> quickPlays = new ArrayList<QuickPlay>();
	
	public QuickPlayManager() {
		quickPlays.add(new ArcadeQuickPlay());
		quickPlays.add(new BedwarsQuickPlay());
		quickPlays.add(new DuelsQuickPlay());
		quickPlays.add(new MainLobbyQuickPlay());
		quickPlays.add(new MurderMysteryQuickPlay());
		quickPlays.add(new SkywarsQuickPlay());
		quickPlays.add(new TNTQuickPlay());
		quickPlays.add(new UHCQuickPlay());
	}

	public ArrayList<QuickPlay> getQuickPlays() {
		return quickPlays;
	}
}
