package tech.jossecottenier.cotteniercraft.util;

import java.io.File;
import java.io.FileInputStream;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.block.BlockPlaceEvent;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitWorld;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;

import tech.jossecottenier.cotteniercraft.Main;


public class WorldUtil {
	public static void applyWorldBorder(BlockPlaceEvent event, int buildLimit, int minY, int maxY) {
		final Location blockLocation = event.getBlock().getLocation();
		boolean outsideBorder = false;
		
		if (blockLocation.getBlockX() < -buildLimit || blockLocation.getBlockX() > buildLimit) {
			outsideBorder = true;
		} else if (blockLocation.getBlockY() < minY || blockLocation.getBlockY() > maxY) {
			outsideBorder = true;
		} else if (blockLocation.getBlockZ() < -buildLimit || blockLocation.getBlockZ() > buildLimit) {
			outsideBorder = true;
		}
		
		if (outsideBorder) {
			event.setCancelled(true);
			event.getPlayer().sendMessage(ChatColor.RED + "You cannot build here.");
		}
	}
	
	public static void resetWorld(String schematicPath, World world) {
		File schematic = new File(Main.instance.getDataFolder() + File.separator + "schematics/" + schematicPath + ".schem");
		
		ClipboardFormat format = ClipboardFormats.findByFile(schematic);
		Clipboard clipboard = null;
		try (ClipboardReader reader = format.getReader(new FileInputStream(schematic))) {
		   clipboard = reader.read();
		} catch (Exception exception) {
			exception.printStackTrace();
		}
		
		try (EditSession editSession = WorldEdit.getInstance().getEditSessionFactory().getEditSession(new BukkitWorld(world), -1)) {
			Operation operation = new ClipboardHolder(clipboard)
					.createPaste(editSession)
					.to(BlockVector3.at(0, 60, 0))
					.ignoreAirBlocks(false)
					.build();
			Operations.complete(operation);
		} catch (Exception exception) {
			exception.printStackTrace();
		}
	}
}
