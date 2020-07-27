package tech.jossecottenier.cotteniercraft.games.spongewars;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Location;

public class SpongeWarsMap {
	public final Location[] spawns;
	public final Location[] shops;
	public final Location[] ironGens;
	public final Location[] goldGens;
	public final Location[] diamondGens;
	
	public SpongeWarsMap(List<Location[]> locationList) {
		this.spawns = locationList.get(0);
		this.shops = locationList.get(1);
		this.ironGens = locationList.get(2);
		this.goldGens = locationList.get(3);
		this.diamondGens = locationList.get(4);
	}
	
	public Location getPlayerSpawn(ChatColor team) {
		ChatColor[] teamsOrder = SpongeWars.teamsOrder;
		int index = -1;
		
		for (int i = 0; i < teamsOrder.length; i++) {
			if (teamsOrder[i] == team) {
				index = i;
			}
		}
		
		return index == -1 ? null : spawns[index];
	}
}
