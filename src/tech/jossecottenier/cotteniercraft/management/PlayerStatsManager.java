package tech.jossecottenier.cotteniercraft.management;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import tech.jossecottenier.cotteniercraft.navigation.Compass;

public class PlayerStatsManager implements Listener {
	private final String[] damagelessWorlds = {"Hub", "Playground"};
	
	public static void onHubEnter(Player player) {
		player.setHealth(20);
		player.setFoodLevel(20);
		
		player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(""));
		
		player.getInventory().clear();
		player.getInventory().setItem(0, (new Compass()).getCompass());
		
		player.setCustomName(player.getName());
		
		if (player.getGameMode() == GameMode.SPECTATOR) {
			player.setGameMode(GameMode.SURVIVAL);
		}
	}
	
	@EventHandler
	public void onPlayerDamage(EntityDamageEvent event) {
		if (!(event.getEntity() instanceof Player)) return;
		
		String worldName = ((Player)event.getEntity()).getWorld().getName();
		boolean inDamagelessWorld = false;
		for (String damagelessWorld : damagelessWorlds) {
			if (worldName.contains(damagelessWorld)) {
				inDamagelessWorld = true;
			}
		}
		
		if (inDamagelessWorld)
			event.setCancelled(true);
	}
}
