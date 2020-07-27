package tech.jossecottenier.cotteniercraft.events;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

import tech.jossecottenier.cotteniercraft.util.WorldUtil;

public class PlaygroundEvents implements Listener {
	private final int buildLimit = 35;
	
	private boolean checkPlayground(Player player) {
		return player.getWorld().getName().contains("Playground");
	}
	
	@EventHandler
	public void onBlockPlace(BlockPlaceEvent event) {
		Player player = event.getPlayer();
		
		if (!checkPlayground(player)) return;
		
		WorldUtil.applyWorldBorder(event, buildLimit, 55, 80);
		
		player.getInventory().setItem(player.getInventory().getHeldItemSlot(), new ItemStack(Material.OAK_PLANKS, 64));
	}
	
	@EventHandler
	public void onBlockBreak(BlockBreakEvent event) {
		if (!checkPlayground(event.getPlayer())) return;
		
		if (!(event.getBlock().getType() == Material.OAK_PLANKS)) {
			event.setCancelled(true);
			return;
		}
		
		event.setDropItems(false);
	}
	
	@EventHandler
	public void onVoidEnter(PlayerMoveEvent event) {
		Player player = event.getPlayer();
		
		if (!checkPlayground(player)) return;
		
		if (player.getLocation().getBlockY() < 30)
			player.teleport(player.getWorld().getSpawnLocation());
	}
}
