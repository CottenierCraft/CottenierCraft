package tech.jossecottenier.cotteniercraft.events;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import tech.jossecottenier.cotteniercraft.games.Server;
import tech.jossecottenier.cotteniercraft.games.ServerList;

public class ServerEvents implements Listener {
	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent event) {
		Server server = ServerList.getByPlayer(event.getPlayer());
		
		if (server != null) {
			server.removePlayer(event.getPlayer());
			
			if (server.getPlayers().size() == 0) {
				server.resetPlayground();
			}
			ServerList.tryUpdateServer(server);
		}
	}
}
