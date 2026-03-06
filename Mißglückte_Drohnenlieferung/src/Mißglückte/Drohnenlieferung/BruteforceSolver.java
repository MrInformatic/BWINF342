package Mißglückte.Drohnenlieferung;

import java.awt.Point;
import java.util.AbstractMap;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Ein Algorithmus, der das Problem durch Ausprobieren löst.
 * 
 * @author philipp
 *
 */
public class BruteforceSolver extends Solver{
	/**
	 * Die Pakete nach Abstand zum Ziel geordnet(für jeden Schritt desshalb Liste).
	 */
	private ArrayList<Package[]> packages;
	
	/**
	 * Die Breite der zu analysierenden Welt.
	 */
	private int sizex;
	
	/**
	 * Die Höhe der zu analysierenden Welt.
	 */
	private int sizey;
	
	/**
	 * Erstellt eine Instanz der Klasse.
	 * 
	 * @param packages Die Pakete der Welt angeordnet nach ihrem Ziel.
	 * @param sizex Die Breite der zu analysierenden Welt.
	 * @param sizey Die Höhe der zu analysierenden Welt.
	 */
	public BruteforceSolver(Package[][] packages,int sizex,int sizey) {
		super(packages,sizex,sizey);
		this.sizex = sizex;
		this.sizey = sizey;
		this.packages = new ArrayList<Package[]>(Stream.of(packages).flatMap(Stream::of).mapToInt(i -> i.getDistance()).max().getAsInt());
		this.packages.add(Stream.of(packages).flatMap(Stream::of)
				.sorted((p1,p2) -> p2.getDistance()-p1.getDistance())
				.toArray(Package[]::new));
	}

	/**
	 * Löst das Problem mit Bruteforce und gibt die Lösung zurück.
	 */
	@Override
	public Entry<int[][][],int[][][]> solve() {
		int length = packages.get(0)[0].getDistance();
		ArrayList<AtomicInteger[]> skips = new ArrayList<AtomicInteger[]>(length);
		ArrayList<int[][]> reservation = new ArrayList<int[][]>(length);
		boolean clearold = false;
		
		int oldlayer = 0;
		int size = sizex*sizey;
		for(int i=0;i<length*size;){
			int id = i%(size);
			int layer = (i-id)/size;
			
			if(oldlayer<layer){
				if(packages.size()-1<layer){
					packages.add(Stream.of(packages.get(0))
							.sorted((p1,p2) -> p2.getDistance()-p1.getDistance())
							.toArray(Package[]::new));
				}else{
					packages.set(layer,Stream.of(packages.get(0))
							.sorted((p1,p2) -> p2.getDistance()-p1.getDistance())
							.toArray(Package[]::new));
				}
			}
			oldlayer = layer;
			
			while(skips.size()<length){
				skips.add(new AtomicInteger[size]);
				IntStream.range(0,size).parallel()
						.forEach(n -> skips.get(skips.size()-1)[n] = new AtomicInteger(0));
			}
			
			while(reservation.size()<length){
				reservation.add(new int[sizex][sizey]);
				for(int[] forfill : reservation.get(reservation.size()-1)){
					Arrays.fill(forfill,-1);
				}
			}
			
			
			
			if(clearold){
				clearpackage(packages.get(layer)[id],skips.get(layer)[id],reservation.get(layer));
			}
			
			if(solvepackage(packages.get(layer)[id],skips.get(layer)[id],length-layer-1, reservation.get(layer))){
				i++;
				clearold = false;
			}else{
				i--;
				if(i<0){
					length++;
					i=0;
				}
				clearold = true;
			}
		}
		IntStream.iterate(reservation.size()-1,i -> i-1).limit(reservation.size())
				.forEach(l -> IntStream.range(0,size)
						.forEach(i -> {
							packages.get(l)[i].moveback(skips.get(l)[i].get()-1);
							reservation.get(l)[packages.get(l)[i].pos.x][packages.get(l)[i].pos.y] = skips.get(l)[i].get()-1;
						}));
		int[][][] movediaghouse = reservation.stream().toArray(int[][][]::new);
		int[][][] movediagpackage = new int[length][sizex][sizey];
		IntStream.range(0,length).parallel()
				.forEach(l -> IntStream.range(0,size)
						.forEach(i -> {
							movediagpackage[l][packages.get(l)[i].target.x][packages.get(l)[i].target.y] = skips.get(l)[i].decrementAndGet();
						}));
		return new SimpleEntry<int[][][],int[][][]>(movediaghouse,movediagpackage);
	}

	/**
	 * Sucht nach einem Weg für ein Paket, mit Rücksicht auf die Anzahl an 
	 * verbleibenden Schritten bei einer begrenzten Anzahl an Schritten.
	 * 
	 * @param curentpackage Das Paket.
	 * @param skips Gibt an, wieviele Wege schon ausprobiert wurden.
	 * @param remainingsteps Die Anzahl an Schritten, die bis zum erreichen des Ziel 
	 * 		noch übrig bleiben.
	 * @param reservation Felder, auf denen schon Pakete liegen, die also reserviert sind.
	 * @return Ob ein Feld für das Paket gefunden werden konnte.
	 */
	private boolean solvepackage(Package curentpackage,AtomicInteger skips,int remainingsteps,int[][] reservation){
		Point pos = curentpackage.pos;
		if(skips.get()<5){
			curentpackage.move(skips.get());
			try {
				if(reservation[pos.x][pos.y]>-1||remainingsteps-curentpackage.getDistance()<0){
					curentpackage.moveback(skips.getAndIncrement());
					return solvepackage(curentpackage,skips,remainingsteps,reservation);
				}
			} catch (IndexOutOfBoundsException e) {
				curentpackage.moveback(skips.getAndIncrement());
				return solvepackage(curentpackage,skips,remainingsteps,reservation);
			}
			reservation[pos.x][pos.y] = skips.getAndIncrement();
			return true;
		}else{
			skips.set(0);
			return false;
		}
	}
	
	/**
	 * Setzt die Reservierung eines Paketes zurück. 
	 * 
	 * @param curentpackage Das Paket
	 * @param skips Gibt an, wieviele Wege schon ausprobiert wurden.
	 * @param reservation Felder, auf denen schon Pakete liegen, die 
	 * 		also reserviert sind.
	 */
	private void clearpackage(Package curentpackage,AtomicInteger skips,int[][] reservation){
		Point pos = curentpackage.pos;
		reservation[pos.x][pos.y] = -1;
		curentpackage.moveback(skips.get()-1);
	}
}
