package tech.jossecottenier.cotteniercraft.util.inventories;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import tech.jossecottenier.cotteniercraft.Main;

public class YMLInventoryManager {
	public static void saveInventory(Player player, String filePath) {
		final File file = new File(Main.instance.getDataFolder() + filePath);
		final String playerName = player.getName();
		final PlayerInventory inventory = player.getInventory();
		final ItemStack[] inventoryItems = inventory.getContents();
		
		try {
			if (file.createNewFile()) {
				System.out.println("File " + filePath + " did not exist yet and has been created");
			}
		} catch (IOException exception) {
			exception.printStackTrace();
		}
		
		final FileConfiguration configuration = YamlConfiguration.loadConfiguration(file);
		
		// Clear YML file entry for current user
		configuration.set(playerName, "");
		
		// Add inventory items to empty entry
		for (int i = 0; i < inventoryItems.length; i++) {
			if (inventoryItems[i] != null) {
				configuration.set(playerName + "." + i, (new SavedItem(inventoryItems[i])).toString());
			}
		}
		
		try {
			configuration.save(file);
		} catch (IOException exception) {
			exception.printStackTrace();
		}
	}
	
	public static ItemStack[] loadInventoryContents(Player player, String filePath) {
		final File file = new File(Main.instance.getDataFolder() + filePath);
		final FileConfiguration configuration = YamlConfiguration.loadConfiguration(file);
		final ItemStack[] contents = new ItemStack[41];
		
		for (int i = 0; i < contents.length; i++) {
			final String retrievedString = configuration.getString(player.getName() + "." + i);
			
			if (retrievedString != null) {
				contents[i] = SavedItem.fromString(retrievedString);
			}
		}
		
		System.out.println(Arrays.toString(contents));
		
		return contents;
	}
}
