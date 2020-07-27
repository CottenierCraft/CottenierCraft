package tech.jossecottenier.cotteniercraft.management;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import net.luckperms.api.LuckPerms;
import tech.jossecottenier.cotteniercraft.Main;

public class Debugging implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		final RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
		LuckPerms luckPermsApi = null;
		if (provider != null) {
		    luckPermsApi = provider.getProvider();
		}
		
		if (!luckPermsApi.getUserManager().getUser(((Player)sender).getName()).getPrimaryGroup().contains("admin")) {
			sender.sendMessage(ChatColor.RED + "You don't have the permission to use this command");
			return false;
		}
		
		String on = ChatColor.GREEN + "on";
		String off = ChatColor.RED + "off";
		
		Main.instance.setDebugging(!Main.instance.getDebugging());
		
		sender.sendMessage(ChatColor.GOLD + "Debugging is now " + (Main.instance.getDebugging() ? on : off));
		return true;
	}

}
