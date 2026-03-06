package Mißglückte.Drohnenlieferung;

import java.awt.Point;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.stream.Stream;

/**
 * Lädt eine Welt.
 * 
 * @author philipp
 *
 */
public class WorldLoader {
	/**
	 * Lädt eine Welt.
	 * @param file Der Phat zur Weltdatei.
	 * @return Die Welt.
	 */
	public static World load(File file){
		try{
			BufferedReader reader = new BufferedReader(new FileReader(file));
			int size = Integer.parseInt(reader.readLine());
			World world = new World(size,size);
			reader.lines().parallel()
				.forEach(i -> {
					int[] data = Stream.of(i.split(" "))
							.mapToInt(n -> Integer.parseInt(n))
							.toArray();
					world.setPackage(new Package(new Point(data[1],data[0]),new Point(data[3],data[2])));
				});
			reader.close();
			return world;
		}catch(Exception e){
			return null;
		}
	}
}
