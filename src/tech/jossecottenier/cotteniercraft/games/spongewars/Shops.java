package tech.jossecottenier.cotteniercraft.games.spongewars;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import net.md_5.bungee.api.ChatColor;
import tech.jossecottenier.cotteniercraft.util.TextDecoration;

class ShopMenu {
	public final Material icon;
	public final String title;
	public Inventory destination;
	public final int destinationSize;
	
	ShopMenu(Material icon, String title, Inventory destination, int destinationSize) {
		this.icon = icon;
		this.title = title;
		this.destination = destination;
		this.destinationSize = destinationSize;
	}
}

class ShopItem {
	public final Material item;
	public final int amount;
	public final int cost;
	public final Material currency;
	public final int slot;
	
	ShopItem(Material item, int amount, int cost, Material currency, int slot) {
		this.item = item;
		this.amount = amount;
		this.cost = cost;
		this.currency = currency;
		this.slot = slot;
	}
	
	String getDisplayName() {
		String result = ChatColor.BLUE + "";
		String[] parts = item.toString().split("_");
		
		for (int i = 0; i < parts.length; i++) {
			result += parts[i].charAt(0) + parts[i].substring(1).toLowerCase();
			result += i == parts.length - 1 ? "" : " ";
		}
		
		return result;
	}
}

public class Shops implements Listener {
	private Inventory overview;
	private Inventory buildingBlocks;
	private Inventory tools;
	private Inventory weaponry;
	private Inventory armour;
	private Inventory rangeWeapons;
	private Inventory food;
	
	private final ShopMenu[] shopMenus = {
			new ShopMenu(Material.OAK_PLANKS, ChatColor.YELLOW + "Building Blocks", null, 27),
			new ShopMenu(Material.DIAMOND_PICKAXE, ChatColor.BLUE + "Tools", null, 27),
			new ShopMenu(Material.IRON_SWORD, ChatColor.GRAY + "Weaponry", null, 27),
			new ShopMenu(Material.CHAINMAIL_CHESTPLATE, ChatColor.GOLD + "Armour", null, 36),
			new ShopMenu(Material.BOW, ChatColor.GREEN + "Range weapons", null, 27),
			new ShopMenu(Material.POTATO, ChatColor.GOLD + "Food", null, 27)
	};
	private final ShopItem[] buildingBlockItems = {
			new ShopItem(Material.OAK_PLANKS, 3, 1, Material.IRON_INGOT, 10),
			new ShopItem(Material.COBBLESTONE, 1, 6, Material.IRON_INGOT, 11),
			new ShopItem(Material.INFESTED_COBBLESTONE, 1, 2, Material.GOLD_INGOT, 12),
			new ShopItem(Material.OBSIDIAN, 1, 10, Material.GOLD_INGOT, 13),
			new ShopItem(Material.CHEST, 1, 4, Material.GOLD_INGOT, 15)
	};
	private final ShopItem[] toolItems = {
			new ShopItem(Material.WOODEN_AXE, 1, 6, Material.IRON_INGOT, 9),
			new ShopItem(Material.STONE_AXE, 1, 20, Material.IRON_INGOT, 10),
			new ShopItem(Material.IRON_AXE, 1, 10, Material.GOLD_INGOT, 11),
			new ShopItem(Material.DIAMOND_AXE, 1, 8, Material.DIAMOND, 12),
			new ShopItem(Material.DIAMOND_PICKAXE, 1, 10, Material.DIAMOND, 14),
			new ShopItem(Material.IRON_PICKAXE, 1, 15, Material.GOLD_INGOT, 15),
			new ShopItem(Material.STONE_PICKAXE, 1, 30, Material.IRON_INGOT, 16),
			new ShopItem(Material.WOODEN_PICKAXE, 1, 10, Material.IRON_INGOT, 17),
	};
	private final ShopItem[] weaponryItems = {
			new ShopItem(Material.WOODEN_SWORD, 1, 5, Material.IRON_INGOT, 11),
			new ShopItem(Material.STONE_SWORD, 1, 15, Material.IRON_INGOT, 12),
			new ShopItem(Material.IRON_SWORD, 1, 8, Material.GOLD_INGOT, 14),
			new ShopItem(Material.DIAMOND_SWORD, 1, 5, Material.DIAMOND, 15)
	};
	private final ShopItem[] armourItems = {
			new ShopItem(Material.LEATHER_HELMET, 1, 2, Material.IRON_INGOT, 2),
			new ShopItem(Material.LEATHER_CHESTPLATE, 1, 2, Material.IRON_INGOT, 11),
			new ShopItem(Material.LEATHER_LEGGINGS, 1, 2, Material.IRON_INGOT, 20),
			new ShopItem(Material.LEATHER_BOOTS, 1, 2, Material.IRON_INGOT, 29),
			new ShopItem(Material.GOLDEN_HELMET, 1, 10, Material.IRON_INGOT, 3),
			new ShopItem(Material.GOLDEN_CHESTPLATE, 1, 10, Material.IRON_INGOT, 12),
			new ShopItem(Material.GOLDEN_LEGGINGS, 1, 10, Material.IRON_INGOT, 21),
			new ShopItem(Material.GOLDEN_BOOTS, 1, 10, Material.IRON_INGOT, 30),
			new ShopItem(Material.IRON_HELMET, 1, 10, Material.GOLD_INGOT, 5),
			new ShopItem(Material.IRON_CHESTPLATE, 1, 10, Material.GOLD_INGOT, 14),
			new ShopItem(Material.IRON_LEGGINGS, 1, 10, Material.GOLD_INGOT, 23),
			new ShopItem(Material.IRON_BOOTS, 1, 10, Material.GOLD_INGOT, 32),
			new ShopItem(Material.DIAMOND_HELMET, 1, 5, Material.DIAMOND, 6),
			new ShopItem(Material.DIAMOND_CHESTPLATE, 1, 5, Material.DIAMOND, 15),
			new ShopItem(Material.DIAMOND_LEGGINGS, 1, 5, Material.DIAMOND, 24),
			new ShopItem(Material.DIAMOND_BOOTS, 1, 5, Material.DIAMOND, 33),
	};
	private final ShopItem[] rangeWeaponItems = {
			new ShopItem(Material.SNOWBALL, 16, 2, Material.GOLD_INGOT, 11),
			new ShopItem(Material.BOW, 1, 3, Material.DIAMOND, 13),
			new ShopItem(Material.ARROW, 4, 1, Material.GOLD_INGOT, 15)
	};
	private final ShopItem[] foodItems = {
			new ShopItem(Material.COOKED_BEEF, 3, 1, Material.IRON_INGOT, 12),
			new ShopItem(Material.GOLDEN_APPLE, 1, 5, Material.GOLD_INGOT, 14)
	};
	private final ShopItem[][] shopItems = {
			buildingBlockItems,
			toolItems,
			weaponryItems,
			armourItems,
			rangeWeaponItems,
			foodItems
	};
	private final Inventory[] shopTabs = {
			buildingBlocks,
			tools,
			weaponry,
			armour,
			rangeWeapons,
			food
	};
	
	@EventHandler
	public void onShopOpen(PlayerInteractEntityEvent event) {
		if (!(event.getRightClicked().getType() == EntityType.PIGLIN)) return;
		if (!(event.getHand() == EquipmentSlot.HAND)) return;
		
		event.getPlayer().openInventory(overview);
	}
	
	@EventHandler
	public void onShopClick(InventoryClickEvent event) {
		if (event.getCurrentItem() == null) return;
		if (event.getCurrentItem().getItemMeta() == null) return;
		if (event.getCurrentItem().getItemMeta().getDisplayName() == null) return;
		
		final List<InventoryType> invalidInventoryTypes = new ArrayList<>(Arrays.asList(
				new InventoryType[] { InventoryType.PLAYER, InventoryType.CRAFTING }
		));
		
		if (invalidInventoryTypes.contains(event.getInventory().getType())) return;
		
		HumanEntity whoClicked = event.getWhoClicked();
		
		if (!whoClicked.getWorld().getName().contains("SpongeWars")) return;
		
		event.setCancelled(true);
		
		if (event.getInventory().equals(overview)) {
			whoClicked.closeInventory();
			
			if (event.getSlot() == 8) return;
			
			whoClicked.openInventory(shopMenus[event.getSlot()].destination);
			
			return;
		} 
		
		ItemStack item = event.getInventory().getItem(event.getSlot());
		if (item == null) return;
		
		ShopItem shopItem = null;
		
		for (ShopItem[] shopItemTab : shopItems) {
			for (ShopItem potentialShopItem : shopItemTab) {
				if (potentialShopItem.item == item.getType() && potentialShopItem.amount == item.getAmount()) {
					shopItem = potentialShopItem;
				}
			}
		}
		
		Inventory playerInventory = whoClicked.getInventory();
		
		if (!playerInventory.containsAtLeast(new ItemStack(shopItem.currency), shopItem.cost)) {
			whoClicked.sendMessage(
					ChatColor.RED + "You need more " + 
					TextDecoration.displayCurrency(shopItem.currency) + 
					ChatColor.RED + " in order to purchase this."
			);
			return;
		}
		
		((Player)whoClicked).playSound(whoClicked.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1, 1);
		
		if (event.isShiftClick()) {
			while (playerInventory.containsAtLeast(new ItemStack(shopItem.currency), shopItem.cost)) {
				playerInventory.addItem(new ItemStack(shopItem.item, shopItem.amount));
				playerInventory.removeItem(new ItemStack(shopItem.currency, shopItem.cost));
			}
			
			return;
		}
		
		playerInventory.addItem(new ItemStack(shopItem.item, shopItem.amount));
		playerInventory.removeItem(new ItemStack(shopItem.currency, shopItem.cost));
	}
	
	public void createInventories() {
		// Creating inventories
		overview = Bukkit.createInventory(null, 9, ChatColor.GOLD + "" + ChatColor.BOLD + "Shop");
		
		// Overview
		for (int i = 0; i < shopMenus.length; i++) {
			ItemStack itemStack = new ItemStack(shopMenus[i].icon);
			ItemMeta itemMeta = itemStack.getItemMeta();
			itemMeta.setDisplayName(shopMenus[i].title);
			itemStack.setItemMeta(itemMeta);
			
			overview.setItem(i, itemStack);
		}
		
		ItemStack barrier = new ItemStack(Material.BARRIER);
		ItemMeta barrierMeta = barrier.getItemMeta();
		barrierMeta.setDisplayName(ChatColor.RED + "" + ChatColor.BOLD + "Close shop");
		barrier.setItemMeta(barrierMeta);
		overview.setItem(8, barrier);
		
		// Individual tabs
		for (int i = 0; i < shopItems.length; i++) {
			shopTabs[i] = Bukkit.createInventory(null, shopMenus[i].destinationSize, shopMenus[i].title);
			
			for (ShopItem item : shopItems[i]) {
				ItemStack itemStack = new ItemStack(item.item, item.amount);
				ItemMeta itemMeta = itemStack.getItemMeta();
				itemMeta.setDisplayName(item.getDisplayName());
				
				List<String> lore = new ArrayList<String>();
				lore.add(ChatColor.GRAY + Integer.toString(item.cost) + " " + TextDecoration.displayCurrency(item.currency));
				itemMeta.setLore(lore);
				itemStack.setItemMeta(itemMeta);
				
				shopTabs[i].setItem(item.slot, itemStack);
				shopMenus[i].destination = shopTabs[i];
			}
		}
	}
}
