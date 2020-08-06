package tech.jossecottenier.cotteniercraft.util.npc;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_16_R1.CraftServer;
import org.bukkit.craftbukkit.v1_16_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_16_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;

import net.minecraft.server.v1_16_R1.EntityPlayer;
import net.minecraft.server.v1_16_R1.MinecraftServer;
import net.minecraft.server.v1_16_R1.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_16_R1.PacketPlayOutNamedEntitySpawn;
import net.minecraft.server.v1_16_R1.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_16_R1.PlayerConnection;
import net.minecraft.server.v1_16_R1.PlayerInteractManager;
import net.minecraft.server.v1_16_R1.WorldServer;
import tech.jossecottenier.cotteniercraft.Main;

public class NPC {
	private final EntityPlayer entityPlayer;
	private final Location location;
	private final String name;
	
	public NPC(Location location, String color, String name, String skinURL) {
		this.location = location;
		this.name = name;
		
		final MinecraftServer server = ((CraftServer)Bukkit.getServer()).getServer();
		final WorldServer world = ((CraftWorld)Bukkit.getWorld(location.getWorld().getName())).getHandle();
		final GameProfile gameProfile = new GameProfile(UUID.randomUUID(), ChatColor.BOLD + "" + ChatColor.valueOf(color.toUpperCase()) + name.replace("-", " "));
		
		final String[] skin = getSkin(skinURL);
		gameProfile.getProperties().put("textures", new Property("textures", skin[0], skin[1]));
		
		entityPlayer = new EntityPlayer(server, world, gameProfile, new PlayerInteractManager(world));
		entityPlayer.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
		
		addNPCPacket();
	}
	
	private String[] getSkin(String skinURL) {
		try {
			final URL url = new URL("https://api.mineskin.org/generate/url?url=" + skinURL);
			final HttpURLConnection connection = (HttpURLConnection)url.openConnection();
			connection.setRequestMethod("POST");
			
			final BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
			String inputLine;
			final StringBuffer content = new StringBuffer();
			
			while ((inputLine = in.readLine()) != null) {
				content.append(inputLine);
			}
			
			in.close();
			connection.disconnect();
			
			final String jsonResponse = content.toString();
			final JsonObject textureObject = new JsonParser().parse(jsonResponse).getAsJsonObject().get("data").getAsJsonObject().get("texture").getAsJsonObject();
			
			final String value = textureObject.get("value").getAsString();
			final String signature = textureObject.get("signature").getAsString();
			
			return new String[] {value, signature};
		} catch (Exception exception) {
			exception.printStackTrace();
			return null;
		}
	}
	
	private void addNPCPacket() {
		final PacketPlayOutPlayerInfo addPlayerPacket = new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, entityPlayer);
		final PacketPlayOutNamedEntitySpawn entitySpawnPacket = new PacketPlayOutNamedEntitySpawn(entityPlayer);
		
		for (Player player : Bukkit.getOnlinePlayers()) {
			final PlayerConnection connection = ((CraftPlayer)player).getHandle().playerConnection;
			connection.sendPacket(addPlayerPacket);
			connection.sendPacket(entitySpawnPacket);
			
			// Hide NPC from tab list
			Bukkit.getScheduler().runTaskLater(Main.instance, new SendRemovePlayerPacket(connection, entityPlayer), 5l);
		}
	}
	
	public void sendPacketsOnJoin(Player player) {
		final PlayerConnection connection = ((CraftPlayer)player).getHandle().playerConnection;
		connection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER, entityPlayer));
		connection.sendPacket(new PacketPlayOutNamedEntitySpawn(entityPlayer));
		
		// Hide NPC from tab list
		connection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, entityPlayer));
	}
	
	public void remove(Player player) {
		final PlayerConnection connection = ((CraftPlayer)player).getHandle().playerConnection;
		connection.sendPacket(new PacketPlayOutEntityDestroy(entityPlayer.getId()));
	}
	
	@Override
	public String toString() {
		return "NPC{location=" + location.toString() + ", name=" + name + "}";
	}
}

class SendRemovePlayerPacket implements Runnable {
	private final PlayerConnection connection;
	private final EntityPlayer entityPlayer;
	
	SendRemovePlayerPacket(PlayerConnection connection, EntityPlayer entityPlayer) {
		this.connection = connection;
		this.entityPlayer = entityPlayer;
	}
	
	@Override
	public void run() {
		connection.sendPacket(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER, entityPlayer));
	}
}
