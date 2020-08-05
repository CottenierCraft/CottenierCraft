package tech.jossecottenier.cotteniercraft.games.islandsurvival.items;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import tech.jossecottenier.cotteniercraft.Main;

public class CustomItems {
	private static final List<CustomItem> customItems = new ArrayList<>();
	private static final List<Listener> listeners = new ArrayList<>();
	private static LaunchPad launchPad;
	
	private static final File file = new File(Main.instance.getDataFolder() + "/islandsurvival/customitems.yml");
	
	public static void onEnable() {
		// Creating customitems.yml file
		try {
			if (file.createNewFile()) {
				System.out.println("File islandsurvival/customitems.yml didn't exist yet and has been created.");
			}
		} catch (IOException exception) {
			exception.printStackTrace();
		}
		
		// Instantiating custom item classes AFTER (they require said file)
		launchPad = new LaunchPad();
		customItems.add(launchPad);
		listeners.add(launchPad);
		
		// Registering listeners
		for (Listener listener : listeners) {
			Bukkit.getServer().getPluginManager().registerEvents(listener, Main.instance);
		}
	}
	
	public static File getCustomItemsFile() {
		return file;
	}
	
	public static ItemStack getItemByName(String name) {
		ItemStack item = null;
		
		for (CustomItem customItem : customItems) {
			final ItemStack possibleItem = customItem.getItem();
			
			if (possibleItem.getItemMeta().getDisplayName().equals(name)) {
				item = possibleItem;
			}
		}
		
		return item;
	}
	
	public static LaunchPad getLaunchPad() {
		return launchPad;
	}
	
	public static boolean checkIslandSurvival(Player player) {
		return player.getWorld().getName().contains("IslandSurvival-");
	}
}
