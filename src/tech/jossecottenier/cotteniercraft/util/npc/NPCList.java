package tech.jossecottenier.cotteniercraft.util.npc;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class NPCList {
	private static final List<NPC> npcs = new ArrayList<>();
	
	public static void saveNpcs() {
		
	}
	
	public static List<NPC> getNpcs() {
		return npcs;
	}
	
	public static void addNpc(NPC npc) {
		npcs.add(npc);
	}
	
	public static void removeNpcs() {
		for (NPC npc : npcs) {
			for (Player player : Bukkit.getOnlinePlayers()) {
				npc.remove(player);
			}
		}
		
		npcs.clear();
	}
}
