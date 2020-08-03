package tech.jossecottenier.cotteniercraft.util.npc;

import java.util.List;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class NPCEvents implements Listener {
	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent event) {
		final List<NPC> npcList = NPCList.getNpcs();
		
		if (npcList.isEmpty()) return;
		
		for (NPC npc : npcList) {
			npc.sendPacketsOnJoin(event.getPlayer());
		}
	}
}
