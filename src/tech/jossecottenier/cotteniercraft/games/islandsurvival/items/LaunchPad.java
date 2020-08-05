package tech.jossecottenier.cotteniercraft.games.islandsurvival.items;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;

import net.md_5.bungee.api.ChatColor;
import tech.jossecottenier.cotteniercraft.Main;

public class LaunchPad implements CustomItem,Listener {
	private final List<Location> launchPads = new ArrayList<Location>();
	private final ItemStack item;
	
	private final FileConfiguration customItemsFileConfiguration;
	
	public LaunchPad() {
		// Creating item
		item = new ItemStack(Material.STONE_PRESSURE_PLATE);
		final ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "Launch Pad");
		
		final List<String> lore = new ArrayList<>();
		lore.add(ChatColor.GOLD + "Launches you to the next");
		lore.add(ChatColor.GOLD + "island when placed near an edge");
		meta.setLore(lore);
		
		item.setItemMeta(meta);
		
		// Crafting recipe
		final ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(Main.instance, "launchpad"), item);
		recipe.shape("111", "232");
		recipe.setIngredient('1', Material.STONE_SLAB);
		recipe.setIngredient('2', Material.STICK);
		recipe.setIngredient('3', Material.FIREWORK_ROCKET);
		
		Bukkit.getServer().addRecipe(recipe);
		
		// Loading launch pad locations from file
		customItemsFileConfiguration = YamlConfiguration.loadConfiguration(CustomItems.getCustomItemsFile());
		
		final List<String> loadedLocationStrings = customItemsFileConfiguration.getStringList("launchpads");
		loadedLocationStrings.forEach((String locationString)->{
			launchPads.add(SavedLocation.fromString(locationString));
		});
	}
	
	public ItemStack getItem() {
		return item;
	}
	
	private void saveLaunchPads() {
		final List<String> launchPadLocationStrings = new ArrayList<>();
		
		for (final Location launchPadLocation : launchPads) {
			launchPadLocationStrings.add(new SavedLocation(launchPadLocation).toString());
		}
		
		customItemsFileConfiguration.set("launchpads", launchPadLocationStrings);
		
		try {
			customItemsFileConfiguration.save(CustomItems.getCustomItemsFile());
		} catch (IOException exception) {
			exception.printStackTrace();
		}
	}
	
	@EventHandler
	public void onLaunchPadPlace(BlockPlaceEvent event) {
		if (!CustomItems.checkIslandSurvival(event.getPlayer())) return;
		
		final ItemMeta placedItemMeta = event.getItemInHand().getItemMeta();
		
		if (!placedItemMeta.getDisplayName().contains("Launch Pad")) return;
		if (!placedItemMeta.hasLore()) return;
		// Cannot place launch pads in protected areas
		if (event.isCancelled()) return;
		
		final Location location = event.getBlock().getLocation();
		
		launchPads.add(location);
		saveLaunchPads();
	}
	
	@EventHandler
	public void onLaunchPadUse(PlayerInteractEvent event) {
		final Player player = event.getPlayer();
		
		if (!CustomItems.checkIslandSurvival(player)) return;
		
		final Location blockLocation = player.getLocation().getBlock().getLocation();
		boolean isLaunchPad = false;
		
		for (final Location launchPad : launchPads) {
			if (launchPad.distanceSquared(blockLocation) <= 1) {
				isLaunchPad = true;
			}
		}
		
		if (event.getAction() != Action.PHYSICAL) return;
		if (!isLaunchPad) return;
		
		player.sendMessage(ChatColor.DARK_GREEN + "You triggered a Launch Pad, woooooosh!");
		player.setVelocity(player.getLocation().getDirection().multiply(6).setY(2));
	}
	
	@EventHandler
	public void onLaunchPadRemove(BlockBreakEvent event) {
		if (!CustomItems.checkIslandSurvival(event.getPlayer())) return;
		
		final Location location = event.getBlock().getLocation();
		
		if (!launchPads.contains(location)) return;
		// Cannot remove protected launchpads
		if (event.isCancelled()) return;
		
		launchPads.remove(location);
		saveLaunchPads();
	}
}
