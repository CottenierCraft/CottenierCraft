package tech.jossecottenier.cotteniercraft.games.islandsurvival.items;

import org.bukkit.Bukkit;
import org.bukkit.Location;

public class SavedLocation {
	  private final Location location;
	  
	  public SavedLocation(Location location) {
		  this.location = location;
	  }
	  
	  public static Location fromString(String string) {
		  final String[] segments = string.split(",");
		  
		  return new Location(Bukkit.getWorld(segments[0]), Integer.valueOf(segments[1]), Integer.valueOf(segments[2]), Integer.valueOf(segments[3]));
	  }
	  
	  @Override
	  public String toString() {
		  return location.getWorld().getName() + "," + location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ();
	  }
}
