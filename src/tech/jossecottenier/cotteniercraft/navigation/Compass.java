package tech.jossecottenier.cotteniercraft.navigation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

class NavigationMenuItem {
	Material icon;
	String displayName;
	
	NavigationMenuItem(Material icon, String displayName) {
		this.icon = icon;
		this.displayName = displayName;
	}
	
}

public class Compass {
	public Inventory navigationMenu;
	public Map<Integer, ItemStack> navigationMenuContents = new HashMap<Integer, ItemStack>();
	private List<NavigationMenuItem> navigationMenuItems = new ArrayList<NavigationMenuItem>();
	
	public ItemStack getCompass() {
		ItemStack compass = new ItemStack(Material.COMPASS);
		ItemMeta meta = compass.getItemMeta();
		meta.setDisplayName(ChatColor.RED + "Navigation Menu");
		List<String> lore = new ArrayList<String>();
		lore.add(ChatColor.GRAY + "(Right click) " + ChatColor.GOLD + "Open navigation menu");
		meta.setLore(lore);
		compass.setItemMeta(meta);
		
		return compass;
	}
	
	public void createInventory() {
		navigationMenu = Bukkit.createInventory(null, 27, ChatColor.RED + "Navigation");
		
		navigationMenuItems.add(new NavigationMenuItem(Material.BOW, ChatColor.YELLOW + "" + ChatColor.BOLD + "SkyWars"));
		navigationMenuItems.add(new NavigationMenuItem(Material.SPONGE, ChatColor.RED + "" + ChatColor.BOLD + "SpongeWars"));
		navigationMenuItems.add(new NavigationMenuItem(Material.DIAMOND_SWORD, ChatColor.GREEN + "" + ChatColor.BOLD + "PvP"));
		navigationMenuItems.add(new NavigationMenuItem(Material.DIRT, ChatColor.BLUE + "" + ChatColor.BOLD + "Island Survival"));
		
		for (int i = 0; i < navigationMenuItems.size(); i++) {
			ItemStack item = new ItemStack(navigationMenuItems.get(i).icon);
			ItemMeta meta = item.getItemMeta();
			meta.setDisplayName(navigationMenuItems.get(i).displayName);
			item.setItemMeta(meta);
			
			navigationMenuContents.put(10 + 2*i, item);
		}
		
		for (int slot : navigationMenuContents.keySet()) {
			navigationMenu.setItem(slot, navigationMenuContents.get(slot));
		}
	}
}
