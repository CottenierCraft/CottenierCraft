package tech.jossecottenier.cotteniercraft.events;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import tech.jossecottenier.cotteniercraft.Main;

public class HidePlayerEvents implements Listener {
	private void applyPlayerVisibility(Player player, World world) {
		for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
			if (world.getPlayers().contains(onlinePlayer)) {
				// Show teleported player and online player to each other if not in the same world
				onlinePlayer.showPlayer(Main.instance, player);
				player.showPlayer(Main.instance, onlinePlayer);
			} else {
				// Hide teleported player and online player from each other if not in the same world
				onlinePlayer.hidePlayer(Main.instance, player);
				player.hidePlayer(Main.instance, onlinePlayer);
			}
		}
	}
	
	@EventHandler
	public void onPlayerTeleport(PlayerTeleportEvent event) {
		final Player player = event.getPlayer();
		final World newWorld = event.getTo().getWorld();
		
		if (event.getFrom().getWorld().equals(newWorld)) {
			return;
		}
		
		applyPlayerVisibility(player, newWorld);
	}
	
	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent event) {
		applyPlayerVisibility(event.getPlayer(), event.getPlayer().getWorld());
	}
}
