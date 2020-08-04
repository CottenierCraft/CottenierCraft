package tech.jossecottenier.cotteniercraft;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_16_R1.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import com.onarandombox.MultiverseCore.MultiverseCore;
import com.onarandombox.MultiverseCore.api.MVWorldManager;

import net.minecraft.server.v1_16_R1.WorldServer;
import tech.jossecottenier.cotteniercraft.events.ChatEvent;
import tech.jossecottenier.cotteniercraft.events.HidePlayerEvents;
import tech.jossecottenier.cotteniercraft.events.HubEvents;
import tech.jossecottenier.cotteniercraft.events.PlaygroundEvents;
import tech.jossecottenier.cotteniercraft.events.ServerEvents;
import tech.jossecottenier.cotteniercraft.games.Server;
import tech.jossecottenier.cotteniercraft.games.ServerList;
import tech.jossecottenier.cotteniercraft.games.islandsurvival.IslandSurvival;
import tech.jossecottenier.cotteniercraft.games.islandsurvival.IslandSurvivalCommands;
import tech.jossecottenier.cotteniercraft.games.islandsurvival.IslandSurvivalEvents;
import tech.jossecottenier.cotteniercraft.games.islandsurvival.items.CustomItems;
import tech.jossecottenier.cotteniercraft.games.islandsurvival.items.LaunchPad;
import tech.jossecottenier.cotteniercraft.games.spongewars.Events;
import tech.jossecottenier.cotteniercraft.games.spongewars.MapList;
import tech.jossecottenier.cotteniercraft.games.spongewars.ShopNPC;
import tech.jossecottenier.cotteniercraft.games.spongewars.Shops;
import tech.jossecottenier.cotteniercraft.games.spongewars.SpongeWarsMap;
import tech.jossecottenier.cotteniercraft.management.Debugging;
import tech.jossecottenier.cotteniercraft.management.Permissions;
import tech.jossecottenier.cotteniercraft.management.PlayerStatsManager;
import tech.jossecottenier.cotteniercraft.navigation.Compass;
import tech.jossecottenier.cotteniercraft.navigation.Navigation;
import tech.jossecottenier.cotteniercraft.util.npc.NPCCommands;
import tech.jossecottenier.cotteniercraft.util.npc.NPCEvents;

public class Main extends JavaPlugin {
	
	public static Main instance;
	private boolean debugging = false;
	
	@Override
	public void onEnable() {
		instance = this;
		
		final MultiverseCore mv = (MultiverseCore)Bukkit.getServer().getPluginManager().getPlugin("Multiverse-Core");
		final MVWorldManager wm = mv.getMVWorldManager();
		
		final Permissions permissions = new Permissions();
		final Compass compass = new Compass();
		final Navigation navigation = new Navigation(wm);
		
		final Shops spongeWarsShops = new Shops();
		
		compass.createInventory();
		spongeWarsShops.createInventories();
		IslandSurvival.createNavigationMenu();
		MapList.getMaps();
		
		final IslandSurvivalCommands islandSurvivalCommands = new IslandSurvivalCommands();
		
		this.getCommand("hub").setExecutor(navigation);
		this.getCommand("admins").setExecutor(permissions);
		this.getCommand("toggleworldmodify").setExecutor(permissions);
		this.getCommand("toggledebugging").setExecutor(new Debugging());
		this.getCommand("dimension").setExecutor(islandSurvivalCommands);
		this.getCommand("dimensionwarper").setExecutor(islandSurvivalCommands);
		this.getCommand("shop").setExecutor(islandSurvivalCommands);
		this.getCommand("npc").setExecutor(new NPCCommands());
		
		final Listener[] eventClasses = {
				permissions,
				new HubEvents(compass, navigation),
				new PlaygroundEvents(),
				new PlayerStatsManager(),
				new ChatEvent(),
				new HidePlayerEvents(),
				new ServerEvents(),
				new Events(),
				new IslandSurvivalEvents(),
				new NPCEvents(),
				spongeWarsShops
		};
		
		for (Listener eventClass : eventClasses) {
			this.getServer().getPluginManager().registerEvents(eventClass, this);
		}
		
		// Should be initializing after other listeners
		CustomItems.onEnable();
	}
	
	@Override
	public void onDisable() {
		// Delete SpongeWars shops on reload
		for (Server server : ServerList.getServers()) {
			if (server.spongeWars != null) {
				server.spongeWars.stopGame();
			}
		}
	}
	
	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if (label.equalsIgnoreCase("CottenierCraft")) {
			sender.sendMessage(ChatColor.GOLD + "This server is running version " + ChatColor.RED + "0.4" + ChatColor.GOLD + " of " + ChatColor.RED + "CottenierCraft");
			return true;
		}
		
		if (label.equalsIgnoreCase("myshopsaregone")) {
			final SpongeWarsMap spongeWarsMap = MapList.getByWorldName("SpongeWars-Crimson");
			WorldServer worldServer = ((CraftWorld)Bukkit.getWorld("SpongeWars-Crimson")).getHandle();
			
			for (Location shopLocation : spongeWarsMap.shops) {
				ShopNPC shop = new ShopNPC(shopLocation);
				worldServer.addEntity(shop);
			}
		}
		
		if (label.equalsIgnoreCase("launchpad")) {
			((Player)sender).getInventory().addItem(CustomItems.getLaunchPad().getItem());
		}
		
		return false;
	}
	
	public boolean getDebugging() {
		return debugging;
	}
	
	public void setDebugging(boolean newValue) {
		debugging = newValue;
	}
	
}
