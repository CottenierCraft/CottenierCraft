package tech.jossecottenier.cotteniercraft.events;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import tech.jossecottenier.cotteniercraft.games.ServerList;
import tech.jossecottenier.cotteniercraft.games.spongewars.SpongeWars;

public class ChatEvent implements Listener {
	@EventHandler
	public void onPlayerChat(AsyncPlayerChatEvent event) {
		event.setCancelled(true);
		final Player player = event.getPlayer();
		final SpongeWars spongeWarsInstance = ServerList.getSpongeWarsGameByPlayer(player);
		String playerName = "";
		
		if (spongeWarsInstance != null) {
			playerName += spongeWarsInstance.getTeamByPlayer(player).getColor();
		} else {
			playerName += ChatColor.YELLOW;
		}
		
		playerName += player.getName();
		
		for (final Player receivingPlayer : player.getWorld().getPlayers()) {
			receivingPlayer.sendMessage(playerName + ": " + ChatColor.WHITE + event.getMessage());
		}
	}
}
