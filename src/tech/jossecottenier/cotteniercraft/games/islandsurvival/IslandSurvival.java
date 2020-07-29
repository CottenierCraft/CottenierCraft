package tech.jossecottenier.cotteniercraft.games.islandsurvival;

import org.bukkit.Bukkit;
import org.bukkit.World;

public class IslandSurvival {
	public static World getDimension(Dimension dimension) {
		return Bukkit.getWorld("IslandSurvival-" + dimension.toString().charAt(0) + dimension.toString().substring(1).toLowerCase());
	}
}
