package Mißglückte.Drohnenlieferung;

import java.awt.Point;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.AbstractMap.SimpleEntry;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Öffnet Lösungsdateien.
 * 
 * @author philipp
 *
 */
public class SolveLoader {
	/**
	 * Öffnet eine Lösungsdatei.
	 * @param file Die Phat zur Datei.
	 * @param world Die Welt, für die die Datei gedacht ist.
	 * @return Die Lösung der Datei. Als Key die Bewegung der Pakete angeordnet nach der jeweiligen Position 
	 * 		des Paketes im Lösungsprozess und als Value Bewegung der Pakete angeordnet nach dem Ziel der Pakete.
	 */
	public static Entry<int[][][],int[][][]> load(File file,World world){
		try{
			BufferedReader reader = new BufferedReader(new FileReader(file));
			String[] lines = reader.lines().toArray(String[]::new);
			Point[][] packagepos = IntStream.range(0,world.getSizeX())
						.mapToObj(x -> IntStream.range(0, world.getSizeY())
								.mapToObj(y -> new Point(world.getPackage(x,y).pos))
								.toArray(Point[]::new))
						.toArray(Point[][]::new);
			reader.close();
			int[][][] movediaghouse = new int[lines[0].length()-4][world.getSizeX()][world.getSizeY()];
			int[][][] movediagpackage = new int[lines[0].length()-4][world.getSizeX()][world.getSizeY()];
			Stream.of(lines).forEach(s -> {
				int y = Character.getNumericValue(s.charAt(0)); 
				int x = Character.getNumericValue(s.charAt(2)); 
				IntStream.range(4,s.length()).forEach(i -> {
					int dir = getDir(s.charAt(i));
					movediaghouse[i-4][x][y] = dir;
				});});
			IntStream.range(0,movediagpackage.length)
					.forEach(l -> IntStream.range(0,movediagpackage[l].length)
							.forEach(x -> IntStream.range(0,movediagpackage[l][x].length)
									.peek(y -> movediagpackage[l][x][y] = movediaghouse[l][packagepos[x][y].x][packagepos[x][y].y])
									.forEach(y -> Package.move(packagepos[x][y],movediagpackage[l][x][y]))));
			return new SimpleEntry(movediaghouse,movediagpackage);
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	
	/**
	 * Wandelt die Zeichen NSWO_ in Richtungen um.
	 * @param c Das Zeichen.
	 * @return Die Richtung.
	 */
	private static int getDir(char c){
		switch(c){
		case 'N':
			return Package.UP;
		case 'S':
			return Package.Down;
		case 'W':
			return Package.Left;		
		case 'O':
			return Package.Right;
		case '_':
			return Package.None;
		}
		return -1;
	}
}
