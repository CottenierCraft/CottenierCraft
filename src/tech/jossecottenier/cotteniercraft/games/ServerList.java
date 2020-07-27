package tech.jossecottenier.cotteniercraft.games;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import tech.jossecottenier.cotteniercraft.games.spongewars.SpongeWars;

public class ServerList {
	private final static Server[] serverArray = {
		new Server("SpongeWars", "Crimson", 1)
	};
	private static List<Server> servers = Arrays.asList(serverArray);
	
	public static List<Server> getServers() {
		return servers;
	}
	
	public static boolean tryUpdateServer(Server server) {
		if (servers.indexOf(server) == -1) return false;
		
		servers.set(servers.indexOf(server), server);
		return true;
	}
	
	public static Server getByPlayer(Player player) {
		Server server = null;
		
		for (Server potentialServer : servers) {
			for (UUID possiblyMatchingPlayer : potentialServer.getPlayers()) {
				if (possiblyMatchingPlayer == player.getUniqueId()) {
					server = potentialServer;
				}
			}
		}
		return server;
	}
	
	public static SpongeWars getSpongeWarsGameByPlayer(Player player) {
		if (getByPlayer(player) == null) return null;
		
		return getByPlayer(player).spongeWars;
	}
}
