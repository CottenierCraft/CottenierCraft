package tech.jossecottenier.cotteniercraft.games;

import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import tech.jossecottenier.cotteniercraft.games.spongewars.MapList;

public class Game {
	
	public final Set<UUID> players;
	public final World world;
	
	public Game(Set<UUID> players, World world) {
		this.players = players;
		this.world = world;
	}
	
	public void spawnPlayers(Server server) {
		int index = 0;
		Location[] spawns = null;
		
		if (world.getName().contains("Crimson")) {
			spawns = MapList.getByWorldName("SpongeWars-Crimson").spawns;
		}
		
		for (UUID player : players) {
			Bukkit.getPlayer(player).teleport(spawns[index]);
			Bukkit.getPlayer(player).getInventory().clear();
			index++;
		}
	}
}
