package tech.jossecottenier.cotteniercraft.games.spongewars;

import org.bukkit.ChatColor;

public class Team {
	private final ChatColor color;
	private boolean hasSponge = true;
	private boolean isAlive = true;
	
	public Team(ChatColor color) {
		this.color = color;
	}
	
	public ChatColor getColor() {
		return color;
	}
	
	public boolean checkSponge() {
		return hasSponge;
	}
	
	public void destroySponge() {
		hasSponge = false;
	}
	
	public boolean checkAlive() {
		return isAlive;
	}
	
	public void killTeam() {
		isAlive = false;
	}
	
	public String toString() {
		return color + Character.toString(color.name().charAt(0)) + color.name().substring(1);
	}
}
