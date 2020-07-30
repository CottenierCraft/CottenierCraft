package tech.jossecottenier.cotteniercraft.games.islandsurvival;

import java.util.ArrayList;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import net.md_5.bungee.api.ChatColor;
import tech.jossecottenier.cotteniercraft.util.TextDecoration;

public class IslandSurvival {
	private static Inventory navigationMenu;
	private static final NavigationCompassIcon[] explorationDimensions = new NavigationCompassIcon[] {
			new NavigationCompassIcon(ChatColor.GREEN, "Plains (default)", Material.GRASS_BLOCK),
			new NavigationCompassIcon(ChatColor.DARK_GREEN, "Jungle", Material.BAMBOO),
			new NavigationCompassIcon(ChatColor.WHITE, "Snowy Taiga", Material.SNOW_BLOCK),
			new NavigationCompassIcon(ChatColor.BLUE, "Flower forest", Material.CORNFLOWER)
	};
	
	public static World getDimension(Dimension dimension) {
		return Bukkit.getWorld("IslandSurvival-" + TextDecoration.displayEnumConstant(dimension.name()).replace(" ", "-"));
	}
	
	public static void createNavigationMenu() {
		navigationMenu = Bukkit.createInventory(null, 27, ChatColor.BLUE + "Dimension menu");
		
		final ItemStack explorationIcon = new ItemStack(Material.CHAINMAIL_BOOTS);
		final ItemMeta explorationIconMeta = explorationIcon.getItemMeta();
		explorationIconMeta.setDisplayName(ChatColor.YELLOW + "Exploration worlds");
		explorationIcon.setItemMeta(explorationIconMeta);
		
		final int explorationIconLocation = 2;
		navigationMenu.setItem(explorationIconLocation, explorationIcon);
		
		for (int i = 0; i < explorationDimensions.length; i++) {
			navigationMenu.setItem(explorationIconLocation + i + 1, explorationDimensions[i].getItem());
		}
	}
	
	public static ItemStack getDimensionWarper() {
		final ItemStack compass = new ItemStack(Material.COMPASS);
		final ItemMeta compassMeta = compass.getItemMeta();
		compassMeta.setDisplayName(ChatColor.BLUE + "Dimension warper");
		
		final ArrayList<String> lore = new ArrayList<>();
		lore.add(ChatColor.GRAY + "(Right click) " + ChatColor.GOLD + "Open dimension warper");
		compassMeta.setLore(lore);
		
		compass.setItemMeta(compassMeta);
		return compass;
	}
	
	public static Inventory getNavigationMenu() {
		return navigationMenu;
	}
	
	public static void onIslandSurvivalJoin(Player player) {
		player.getInventory().clear();
		player.getInventory().addItem(getDimensionWarper());
	}
}

class NavigationCompassIcon {
	private final ChatColor color;
	private final String name;
	private final Material icon;
	
	NavigationCompassIcon(ChatColor color, String name, Material icon) {
		this.color = color;
		this.name = name;
		this.icon = icon;
	}
	
	public String getName() {
		return name;
	}
	
	public ItemStack getItem() {
		final ItemStack item = new ItemStack(icon);
		final ItemMeta itemMeta = item.getItemMeta();
		itemMeta.setDisplayName(color + name);
		item.setItemMeta(itemMeta);

		return item;
	}
}