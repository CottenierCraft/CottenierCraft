package tech.jossecottenier.cotteniercraft.util;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.World;

import tech.jossecottenier.cotteniercraft.games.spongewars.SpongeWarsMap;

public class ParseCoords {
	public static double[][][] parse(FileReader fr) throws IOException {
		String file = "";
		
		int character;
		while ((character = fr.read()) != -1) {
			file += (char)character;
		}
		
		String[] lines = file.split("\n");
		List<String> coordLines = new ArrayList<String>(Arrays.asList(lines));
		
		List<String[]> sections = new ArrayList<String[]>();
		List<String> currentSection = new ArrayList<String>();
		
		for (int i = 1; i < coordLines.size(); i++) {
			if (!coordLines.get(i).contains(",") || i == coordLines.size()-1) {
				sections.add(currentSection.toArray(new String[0]));
				currentSection.clear();
			} else {
				currentSection.add(coordLines.get(i));
			}
		}
		
		List<double[][]> coordinatesList = new ArrayList<double[][]>();
		
		for (String[] section : sections) {
			List<double[]> sectionCoordinatesList = new ArrayList<double[]>();
			
			for (String coordinatesString : section) {
				String[] coordinateStrings = coordinatesString.split(", ");
				double[] individualCoordinates = new double[coordinateStrings.length];
				
				for (int i = 0; i < coordinateStrings.length; i++) {
					individualCoordinates[i] = Double.parseDouble(coordinateStrings[i]);
				}
				
				sectionCoordinatesList.add(individualCoordinates);
			}
			
			double[][] sectionCoordinates = new double[sectionCoordinatesList.size()][5];
			
			for (int i = 0; i < sectionCoordinatesList.size(); i++) {
				sectionCoordinates[i] = sectionCoordinatesList.get(i);
			}
			
			coordinatesList.add(sectionCoordinates);
		}
		
		double[][][] coordinates = new double[coordinatesList.size()][coordinatesList.get(0).length][coordinatesList.get(0)[0].length];
		
		for (int i = 0; i < coordinatesList.size(); i++) {
			coordinates[i] = coordinatesList.get(i);
		}
		
		return coordinates;
	}
	
	public static SpongeWarsMap parseSpongeWars(World world, FileReader fr) {
		double[][][] coordinates = null;
		
		try {
			coordinates = parse(fr);
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		List<Location[]> locationsList = new ArrayList<Location[]>();
		
		for (double[][] locations : coordinates) {
			List<Location> locationList = new ArrayList<Location>();
			for (double[] location : locations) {
				if (location.length == 3) {
					locationList.add(new Location(world, location[0], location[1], location[2]));
				} else {
					locationList.add(new Location(world, location[0], location[1], location[2], (float)location[3], (float)location[4]));
				}
			}
			
			Location[] locationArray = new Location[locationList.size()];
			
			for (int i = 0; i < locationList.size(); i++) {
				locationArray[i] = locationList.get(i);
			}
			
			locationsList.add(locationArray);
		}
		
		return new SpongeWarsMap(locationsList);
	}
}
