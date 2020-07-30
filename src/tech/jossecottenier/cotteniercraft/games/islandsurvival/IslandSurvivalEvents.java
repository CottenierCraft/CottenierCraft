package tech.jossecottenier.cotteniercraft.games.islandsurvival;

import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;

import tech.jossecottenier.cotteniercraft.util.inventories.YMLInventoryManager;

public class IslandSurvivalEvents implements Listener {
	private final Inventory navigationMenu;
	
	public IslandSurvivalEvents() {
		this.navigationMenu = IslandSurvival.getNavigationMenu();
	}

	private boolean checkIslandSurvival(HumanEntity humanEntity) {
		return humanEntity.getWorld().getName().contains("IslandSurvival-");
	}
	
	@EventHandler
	public void onCompassClick(PlayerInteractEvent event) {
		final Player player = event.getPlayer();
		
		if (!checkIslandSurvival(player)) return;
		if (!player.getInventory().getItemInMainHand().equals(IslandSurvival.getDimensionWarper())) return;
		if (!player.getInventory().getItemInMainHand().getItemMeta().hasLore()) return;
		
		event.getPlayer().openInventory(navigationMenu);
	}
	
	@EventHandler
	public void onNavigationMenuInteract(InventoryClickEvent event) {
		if (!checkIslandSurvival(event.getWhoClicked())) return;
		if (!event.getInventory().equals(navigationMenu)) return;
		if (event.getCurrentItem() == null) return;
		
		event.setCancelled(true);
		
		final String destination =
				event.getCurrentItem().getItemMeta().getDisplayName()
				// Filtering out the ChatColor (2 characters) and formatting as enum constant
				.substring(2).replace(" ", "_").toUpperCase();
		
		Dimension dimension;
		
		if (destination.equals("PLAINS_(DEFAULT)")) {
			dimension = Dimension.PLAINS;
		} else {
			dimension = Dimension.valueOf(destination);
		}
		
		event.getWhoClicked().teleport(IslandSurvival.getDimension(dimension).getSpawnLocation());
	}
	
	@EventHandler
	public void onIslandSurvivalJoinOrLeave(PlayerTeleportEvent event) {
		final Player player = event.getPlayer();
		final PlayerInventory inventory = player.getInventory();
		final String worldFrom = event.getFrom().getWorld().getName();
		final String worldTo = event.getTo().getWorld().getName();
		
		// Joining
		if (!worldFrom.contains("IslandSurvival-") && worldTo.contains("IslandSurvival-")) {
			inventory.clear();
			inventory.setContents(YMLInventoryManager.loadInventoryContents(player, "/islandsurvival/inventories.yml"));
			inventory.addItem(IslandSurvival.getDimensionWarper());
		}
		
		// Leaving
		if (worldFrom.contains("IslandSurvival-") && !worldTo.contains("IslandSurvival-")) {
			// Remove dimension warper
			inventory.remove(IslandSurvival.getDimensionWarper());
			
			YMLInventoryManager.saveInventory(player, "/islandsurvival/inventories.yml");
		}
	}
}
