package Mißglückte.Drohnenlieferung;

import java.awt.Point;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * Erstellt eine Welt, in der die Pakete zufällig verteilt werden.
 * 
 * @author philipp
 *
 */
public class WorldCreator {
	/**
	 * Objekt zur Erzeugung von Zufallszahlen.
	 */
	public static Random random = new Random();
	
	/**
	 * Erstellt eine Welt, in der die Pakete zufällig verteilt werden.
	 * @param size Die Größe dieser Welt.
	 * @return Die Welt.
	 */
	public static World create(int size){
		World world = new World(size,size);
		AtomicInteger counter = new AtomicInteger();
		IntStream.range(0,size*size).parallel()
				.boxed()
				.sorted((i1,i2) -> random.nextBoolean() ? 1 : -1)
				.mapToInt(i -> i)
				.forEach(i -> {
					int n = counter.getAndIncrement();
					int tx = i%size;
					int ty = (i-tx)/size;
					int px = n%size;
					int py = (n-px)/size;
					world.setPackage(new Package(new Point(px,py),new Point(tx,ty)));
				});
		return world;
	}
}
