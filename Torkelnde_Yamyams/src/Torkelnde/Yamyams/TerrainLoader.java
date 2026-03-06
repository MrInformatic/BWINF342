package Torkelnde.Yamyams;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.sound.midi.Sequence;

/**
 * Ein Loader, das Terrains(Welten) der Yamyams laden kann.
 * 
 * @author philipp
 *
 */
public class TerrainLoader {
	
	/**
	 * Lädt ein Terrain(Welt) aus einer Datei und gibt ihn zurück.
	 * 
	 * @param file Die Datei
	 * @return Das Terrain(Welt)
	 */
	public static Terrain load(File file){
		try{
			BufferedReader reader = new BufferedReader(new FileReader(file));
			String[] lines = reader.lines()
					.toArray(String[]::new);
			reader.close();
			int sizey = lines.length;
			int sizex = lines[0].length();
			Terrain terrain = new Terrain(sizex,sizey);
			IntStream.range(0,sizex)
				.forEach(x -> IntStream.range(0,sizey)
						.forEach(y -> terrain.setField(x,y,supplieField(lines[y].charAt(x)))));		
			return terrain;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}	
	}
	
	/**
	 * Entschlüsselt den Wert in der Datei und wandelt ihn in ein Field(Feld) um.
	 * 
	 * @param c Der Wert in der Datei
	 * @return Das Feld
	 */
	private static Field supplieField(char c){
		switch(c){
		case ' ':
			return new Field(true,Field.NONE);
		case '#':
			return new Field(false,Field.NONE);
		case 'E':
			return new Field(true,Field.TARGET);
		default:
			return null;
		}
	}
}
