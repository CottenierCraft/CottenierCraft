package tech.jossecottenier.cotteniercraft.events;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import com.onarandombox.MultiverseCore.MultiverseCore;
import com.onarandombox.MultiverseCore.api.MVWorldManager;

import net.md_5.bungee.api.ChatColor;
import tech.jossecottenier.cotteniercraft.Main;
import tech.jossecottenier.cotteniercraft.games.islandsurvival.IslandSurvival;
import tech.jossecottenier.cotteniercraft.management.PlayerStatsManager;
import tech.jossecottenier.cotteniercraft.navigation.Compass;
import tech.jossecottenier.cotteniercraft.navigation.Navigation;

public class HubEvents implements Listener {
	
	private Compass compass;
	private Navigation navigation;
	
	public HubEvents(Compass compass, Navigation navigation) {
		this.compass = compass;
		this.navigation = navigation;
	}
	
	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		final MVWorldManager wm = ((MultiverseCore)Bukkit.getServer().getPluginManager().getPlugin("Multiverse-Core")).getMVWorldManager();
		final Player player = event.getPlayer();
		final World hub = wm.getMVWorld("Hub").getCBWorld();
		
		class TeleportOnFirstJoin implements Runnable {
			@Override
			public void run() {
				player.teleport(hub.getSpawnLocation());
			}
		}
		
		player.sendTitle(ChatColor.GREEN + "" + ChatColor.BOLD + "Welcome!", null, 30, 30, 10);
		
		if (player.hasPlayedBefore()) {
			player.teleport(hub.getSpawnLocation());
		} else {
			Bukkit.getServer().getScheduler().runTaskLater(Main.instance, new TeleportOnFirstJoin(), 2l);
		}
		
		PlayerStatsManager.onHubEnter(player);
		player.setPlayerListHeaderFooter(
				ChatColor.YELLOW + "" + ChatColor.BOLD + "Playing on " +
				ChatColor.RED + "" + ChatColor.BOLD + "CottenierCraft" +
				'\n',
				'\n' + "" +
				ChatColor.GOLD + "cotteniercraft.serv.nu"
				);
	}
	
	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		event.getPlayer().getInventory().clear();
	}
	
	@EventHandler
	public void onCompassClick(PlayerInteractEvent event) {
		final Player player = event.getPlayer();
		final ItemStack itemInHand = player.getInventory().getItemInMainHand();
		
		if (!(itemInHand.getType() == Material.COMPASS)) return;
		if (!itemInHand.getItemMeta().getDisplayName().contains("Navigation Menu")) return;
		if (!itemInHand.getItemMeta().hasLore()) return;
		
		player.openInventory(compass.navigationMenu);
	}
	
	@EventHandler
	public void onNavigationMenuInteract(InventoryClickEvent event) {
		
		if (!event.getInventory().equals(compass.navigationMenu)) return;
		if (event.getCurrentItem() == null) return;
		if (event.getCurrentItem().getItemMeta() == null) return;
		if (event.getCurrentItem().getItemMeta().getDisplayName() == null) return;
		
		event.setCancelled(true);
		
		Player player = (Player)event.getWhoClicked();
		String destination = ChatColor.stripColor(compass.navigationMenuContents.get(event.getSlot()).getItemMeta().getDisplayName());
		
		if (destination.equals("SpongeWars")) {
			navigation.toPlayGround(player, destination);
		} else if (destination.equals("Island Survival")) {
			player.teleport(Bukkit.getWorld("IslandSurvival-Plains").getSpawnLocation());
			IslandSurvival.onIslandSurvivalJoin(player);
		} else {
			player.sendMessage(ChatColor.RED + "This gamemode is yet to be implemented");
		}
	}
}
