package com.shindoclient.management.remote.update;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.shindoclient.Shindo;
import com.shindoclient.ShindoMeta;
import com.shindoclient.management.remote.changelog.Changelog;
import com.shindoclient.management.remote.changelog.ChangelogType;
import com.shindoclient.utils.JsonUtils;
import com.shindoclient.utils.Multithreading;
import com.shindoclient.utils.network.HttpUtils;

import java.util.concurrent.CopyOnWriteArrayList;

public class UpdateChangelog {

	private CopyOnWriteArrayList<Changelog> changelogs = new CopyOnWriteArrayList<Changelog>();

	public UpdateChangelog(Shindo instance) {
		Multithreading.runAsync(() -> loadChangelog(instance));
	}
	
	private void loadChangelog(Shindo instance) {

		JsonObject jsonObject = HttpUtils.readJson(ShindoMeta.API + "/changelogs/versions/" + instance.getUpdateInstance().updateBuildID + ".json", null);


		if(jsonObject != null) {
			
			JsonArray jsonArray = JsonUtils.getArrayProperty(jsonObject, "changelogs");
			
			if(jsonArray != null) {

                for (JsonElement jsonElement : jsonArray) {

                    Gson gson = new Gson();
                    JsonObject changelogJsonObject = gson.fromJson(jsonElement, JsonObject.class);

                    changelogs.add(new Changelog(JsonUtils.getStringProperty(changelogJsonObject, "text", "null"),
                            ChangelogType.getTypeById(JsonUtils.getIntProperty(changelogJsonObject, "type", 999))));
                }
			}
		}
	}

	public CopyOnWriteArrayList<Changelog> getChangelogs() {
		return changelogs;
	}
}
