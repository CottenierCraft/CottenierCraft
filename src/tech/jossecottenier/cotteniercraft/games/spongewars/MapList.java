package tech.jossecottenier.cotteniercraft.games.spongewars;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.World;

import tech.jossecottenier.cotteniercraft.Main;
import tech.jossecottenier.cotteniercraft.util.ParseCoords;

public class MapList {
	private final static String[] mapNames = {"crimson"};
	public final static Map<String, SpongeWarsMap> maps = new HashMap<String, SpongeWarsMap>();
	
	public static void getMaps() {
		for (String mapName : mapNames) {
			FileReader fr = null;
			
			try {
				fr = new FileReader(Main.instance.getDataFolder() + "/coords/SpongeWars/" + mapName + ".coords");
			} catch(FileNotFoundException exception) {
				exception.printStackTrace();
			}
			
			String mapIdentifier = "SpongeWars-" + Character.toString(mapName.charAt(0)).toUpperCase() + mapName.substring(1);
			World world = Bukkit.getWorld(mapIdentifier);
			
			maps.put(mapName, ParseCoords.parseSpongeWars(world, fr));
		}
	}
	
	public static SpongeWarsMap getMap(String name) {
		return maps.get(name);
	}
	
	public static SpongeWarsMap getByWorldName(String worldName) {
		String mapName = null;
		
		if (worldName.contains("Crimson")) mapName = "crimson";
		
		return maps.get(mapName);
	}
}
