package tech.jossecottenier.cotteniercraft.management;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.plugin.RegisteredServiceProvider;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;
import net.md_5.bungee.api.ChatColor;

public class Permissions implements CommandExecutor,Listener {
	private final List<String> protectedWorlds = Arrays.asList(new String[] { "Hub", "IslandSurvival-Plains" });
	private final List<Player> adminsPlus = new ArrayList<>();
	
	@Override
	public boolean onCommand(CommandSender sender, Command cmd,String label,String[] args) {
		final Player playerToReply = (Player) sender;
		
		final RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
		LuckPerms luckPermsApi = null;
		if (provider != null) {
		    luckPermsApi = provider.getProvider();
		}
		
		if (!playerToReply.hasPermission("cc.admins.modifyadmins")) {
			playerToReply.sendMessage(ChatColor.RED + "You don't have the permission to use this command");
			return false;
		}
		
		if (label.equalsIgnoreCase("admins")) {
			Player playerToAdd = null;
			User playerToAddUser = null;
			
			List<String> subCommands = new ArrayList<String>();
			subCommands.add("list");
			subCommands.add("add");
			subCommands.add("remove");
			
			// /admins or  (returns list of subcommands)
			if (args.length == 0) {
				// TODO: More helpful response
				playerToReply.sendMessage(ChatColor.RED + "No/incorrect subcommand");
				return false;
			}
			// /admins <incorrect subcommand> (returns list of subcommands)
			else if (subCommands.indexOf(args[0]) == -1) {
				// TODO: More helpful response
				playerToReply.sendMessage(ChatColor.RED + "No/incorrect subcommand");
				return false;
			}
			// /admins list
			else if (args[0].equals("list")) {
				playerToReply.sendMessage(ChatColor.GREEN + "People in group " + ChatColor.RED + "admins" + ChatColor.GREEN + ":");
				
				for (OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
					CompletableFuture<User> userFuture = luckPermsApi.getUserManager().loadUser(offlinePlayer.getUniqueId(), offlinePlayer.getName());
					User user = userFuture.join();
					if (user.getPrimaryGroup().equals("admins")) {
						playerToReply.sendMessage(ChatColor.GREEN + "- " + ChatColor.GOLD + offlinePlayer.getName());
					}
				}
			}
			// /admins <add|remove> <player> (assign player to variable and handle below)
			else {
				playerToAdd = Bukkit.getPlayer(args[1]);
				playerToAddUser = luckPermsApi.getUserManager().getUser(playerToAdd.getName());
			}
			
			if (playerToAdd != null) {
				// /admins add <player>
				if (args[0].equals("add")) {
					playerToAddUser.setPrimaryGroup("admins");
					return true;
				} 
				// /admins remove <player>
				else if (args[0].equals("remove")) {
					playerToAddUser.setPrimaryGroup("default");
					return true;
				}
			}
		}
		
		if (label.equalsIgnoreCase("toggleworldmodify")) {
			if (adminsPlus.contains(playerToReply)) {
				playerToReply.sendMessage(ChatColor.GOLD + "Modifying world is now " + ChatColor.RED + "off");
				adminsPlus.remove(playerToReply);
				
				return true;
			}
			
			playerToReply.sendMessage(ChatColor.GOLD + "Modifying world is now " + ChatColor.GREEN + "on");
			adminsPlus.add(playerToReply);
			
			return true;
		}
		
		return false;
	}
	
	@EventHandler
	public void onBlockBreak(BlockBreakEvent event) {
		if (protectedWorlds.contains(event.getPlayer().getWorld().getName()) && !adminsPlus.contains(event.getPlayer())) {
			event.setCancelled(true);
		}
		else if (event.getPlayer().getWorld().getName().equals("IslandSurvival-Plains") && !adminsPlus.contains(event.getPlayer())) {
			final double x = event.getBlock().getLocation().getX();
			final double z = event.getBlock().getLocation().getZ();
			if (x < 15 && x > - 20 && z > -150 && z < -100) event.setCancelled(true);
		}
	}
	
	@EventHandler
	public void onBlockPlace(BlockPlaceEvent event) {
		if (protectedWorlds.contains(event.getPlayer().getWorld().getName()) && !adminsPlus.contains(event.getPlayer())) {
			event.setCancelled(true);
		}
		else if (event.getPlayer().getWorld().getName().equals("IslandSurvival-Plains") && !adminsPlus.contains(event.getPlayer())) {
			final double x = event.getBlock().getLocation().getX();
			final double z = event.getBlock().getLocation().getZ();
			if (x < 15 && x > - 20 && z > -150 && z < -100) event.setCancelled(true);
		}
	}
}