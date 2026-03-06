package Mißglückte.Drohnenlieferung;

import java.awt.Point;
import java.util.AbstractMap.SimpleEntry;
import java.util.BitSet;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.swing.plaf.basic.BasicInternalFrameTitlePane.MoveAction;

/**
 * Ein Algorithmus, der die Pakete nach dem Funktionsprinzip von Bubblesort
 * sortiert und sich deshalb an Bubblesort anlehnt.
 * 
 * @author philipp
 *
 */
public class BubbleSolver extends Solver{
	/**
	 * Die zu sortierenden Pakete angeordnet nach ihrer aktuellen Position.
	 */
	private Package[][] packages;
	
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
	 * @param packages Die Pakete der Welt, angeordnet nach ihrem Ziel.
	 * @param sizex Die Breite der zu analysierenden Welt.
	 * @param sizey Die Höhe der zu analysierenden Welt.
	 */
	public BubbleSolver(Package[][] packages, int sizex, int sizey) {
		super(packages, sizex, sizey);
		this.packages = new Package[sizex][sizey];
		Stream.of(packages).flatMap(Stream::of).parallel()
				.forEach(p -> this.packages[p.pos.x][p.pos.y] = p);
		this.sizex = sizex;
		this.sizey = sizey;
	}
	
	/**
	 * Löst das Problem mit einem an Bubblesort angelehnten Verfahren
	 * und gibt die Lösung zurück.
	 */
	@Override
	public Entry<int[][][], int[][][]> solve() {
		LinkedList<int[][]> movediaghouselist = new LinkedList();
		LinkedList<int[][]> movediagpackagelist = new LinkedList();
		
		int swapcount = 1;
		while(swapcount>0){
			movediaghouselist.add(new int[sizex][sizey]);
			movediagpackagelist.add(new int[sizex][sizey]);
			BitSet used = new BitSet(sizex*sizey);
			swapcount = (int)IntStream.range(0,sizex).parallel()
					.mapToObj(x -> IntStream.range(0,sizey)
							.mapToObj(y -> IntStream.range(0,2).boxed()
									.filter(d -> shouldswap(x,y,d))
									.map(d -> generateswap(x,y,d)))
							.flatMap(i -> i))
					.flatMap(i -> i).sequential()
					.sorted((s1,s2) -> swapEfficiency(s2)-swapEfficiency(s1))
					.filter(s -> (!used.get(mapPointToInt(s.getKey())))&&(!used.get(mapPointToInt(s.getValue()))))
					.peek(s -> used.set(mapPointToInt(s.getKey())))
					.peek(s -> used.set(mapPointToInt(s.getValue())))
					.peek(s -> swap(s,movediaghouselist.getLast(),movediagpackagelist.getLast()))
					.count();
			System.out.println(movediaghouselist.size());
		}
		
		movediaghouselist.removeLast();
		movediagpackagelist.removeLast();
		
		movediaghouselist.add(new int[sizex][sizey]);
		movediagpackagelist.add(new int[sizex][sizey]);
		BitSet used = new BitSet(sizex*sizey);
		IntStream.range(0,sizex).parallel()
				.mapToObj(x -> IntStream.range(0,sizey)
						.mapToObj(y -> IntStream.range(0,2)
								.filter(d -> canswap(x,y,d))
								.mapToObj(d -> generateswap(x,y,d)))
						.flatMap(i -> i))
				.flatMap(i -> i).sequential()
				.filter(s -> getmaxswapdistance(s)>1)
				.filter(s -> getfutureswapdistancesum(s)==2)
				.filter(s -> (!used.get(mapPointToInt(s.getKey())))&&(!used.get(mapPointToInt(s.getValue()))))
				.peek(s -> used.set(mapPointToInt(s.getKey())))
				.peek(s -> used.set(mapPointToInt(s.getValue())))
				.forEach(s -> swap(s,movediaghouselist.getLast(),movediagpackagelist.getLast()));
		
		movediaghouselist.add(new int[sizex][sizey]);
		movediagpackagelist.add(new int[sizex][sizey]);
		BitSet chained = new BitSet(sizex*sizey);
		IntStream.range(0,sizex).parallel()
				.forEach(x -> IntStream.range(0,sizey)
						.filter(y -> !chained.get(y*sizex+x))
						.mapToObj(y -> new Point(x,y))
						.forEach(p -> dochain(p,p,packages[p.x][p.y],chained,movediaghouselist.getLast(),movediagpackagelist.getLast())));
		
		int[][][] movediaghouse = movediaghouselist.stream().toArray(int[][][]::new);
		int[][][] movediagpackage = movediagpackagelist.stream().toArray(int[][][]::new);
		return new SimpleEntry(movediaghouse,movediagpackage);
	}
	
	/**
	 * Wenn die maximale Distanz aller Pakete 1 ist, dann bringt dieser rekursive
	 * Algorithmus alle Pakete an ihr Ziel. Das sieht dann aus wie eine Kette.
	 * @param orgin Die Position des ersten Gliedes der Kette.
	 * @param curentpos Die Position des aktuellen Gliedes der Kette.
	 * @param curent Das aktuelle Glied der Kette.
	 * @param chained Die schon bewegten Pakete.
	 * @param movediaghouse Die Bewegung der Pakete, angeordnet nach der Position der Pakete.
	 * @param movediagpackage Die Bewegung der Pakete, angeordnet nach den Zielen der Pakete.
	 */
	private void dochain(Point orgin,Point curentpos,Package curent,BitSet chained,int[][] movediaghouse,int[][] movediagpackage){
		chained.set(mapPointToInt(curentpos));
		Point nextpos = curent.target;
		int dir = getDir(curentpos,nextpos);
		movediaghouse[curentpos.x][curentpos.y] = dir;
		movediagpackage[nextpos.x][nextpos.y] = dir;
		Package next = getPackage(curent.target);
		packages[curent.target.x][curent.target.y] = curent;
		if(!orgin.equals(nextpos)){
			dochain(orgin,nextpos,next,chained,movediaghouse,movediagpackage);
		}
	}
	
	/**
	 * Gibt die Bewegungsrichtung eines Paketes zurück.
	 * @param pos Die aktuelle Position des Paketes.
	 * @param next Die nächste Position des Paketes.
	 * @return Die Bewegungsrichtung des Paketes.
	 */
	private int getDir(Point pos,Point next){
		if(next.equals(pos)){
			return Package.None;
		}else if(next.x<pos.x){
			return Package.Left;
		}else if(next.x>pos.x){
			return Package.Right;
		}else if(next.y<pos.y){
			return Package.UP;
		}else{
			return Package.Down;
		}
	}
	
	/**
	 * Gibt die Größere der Distanzen von den an einem Tausch beteiligten Paketen zu ihren Zielen zurück.
	 * @param swap Die am Tausch beteiligten Pakete.
	 * @return Die größere Distanz.
	 */
	private int getmaxswapdistance(Entry<Point,Point> swap){
		return Math.max(getPackageDistance(swap.getKey()),getPackageDistance(swap.getValue()));
	}
	
	/**
	 * Gibt die Summe von den zuküftigen Distanzen zweier an einem Tausch
	 * beteiligter Pakete zu ihren Zielen züruck.
	 * @param swap Die am Tausch beteiligten Pakete.
	 * @return Die Summe der zukünftigen Distanzen.
	 */
	private int getfutureswapdistancesum(Entry<Point,Point> swap){
		return getFuturePackageDistance(swap.getKey(),swap.getValue())+getFuturePackageDistance(swap.getValue(),swap.getKey());
	}
	
	/**
	 * Gibt die Distanz eines Paketes zu seinem Ziel zurück.
	 * @param pos Die aktuelle Position des Paketes.
	 * @return Die Distanz des Paketes.
	 */
	private int getPackageDistance(Point pos){
		return Math.abs(getPackage(pos).target.x-pos.x)+Math.abs(getPackage(pos).target.y-pos.y);
	}
	
	/**
	 * Gibt die zukünftige Distanze eines Paketes zu seinem Ziel zurück.
	 * @param current Die aktuelle Position des Paketes.
	 * @param next Die zukünftige Position des Paketes.
	 * @return Die zukünftige Distanz des Paketes.
	 */
	private int getFuturePackageDistance(Point current,Point next){
		return Math.abs(getPackage(current).target.x-next.x)+Math.abs(getPackage(current).target.y-next.y);
	}
	
	/**
	 * Gibt an, ob der Tausch eines Paketes mit einem Nachbarpaket möglich ist.
	 * @param x Die X-Position des Paketes.
	 * @param y Die Y-Position des Paketes.
	 * @param dir Die Tauschrichtung.
	 * @return Ob der Tausch mögich ist.
	 */
	private boolean canswap(int x,int y,int dir){
		switch (dir) {
		case 0:
			return (x+1)<sizex;
		case 1:
			return (y+1)<sizey;
		}
		return false;
	}
	
	/**
	 * Macht eine Position zu einer Ganzzahl.
	 * @param pos Die Position.
	 * @return Die Ganzzahl
	 */
	private int mapPointToInt(Point pos){
		return pos.y*sizex+pos.x;
	}
	
	/**
	 * Macht aus einer Ganzzahl eine Position.
	 * @param value Die Ganzzahl.
	 * @return Die Position.
	 */
	private Point mapIntToPoint(int value){
		return new Point(value%sizey,(value-(value%sizey))/sizey);
	}
	
	/**
	 * Gibt zurück, ob die Pakete nach Bubblesort mit ihren Nachbarn getauscht werden sollten.
	 * @param x Die X-Position des Paketes.
	 * @param y Die Y-Position des Paketes.
	 * @param dir Die Tauschrichtung.
	 * @return Ob dieses Paket mit einem seiner Nachbarn tauschen sollte.
	 */
	private boolean shouldswap(int x,int y,int dir){
		try{
			switch (dir) {
			case 0:
				return packages[x][y].target.x>packages[x+1][y].target.x;
			case 1:
				return packages[x][y].target.y>packages[x][y+1].target.y;
			}
			return false;
		}catch(Exception e){
			return false;
		}
	}
	
	/**
	 * Generiert den Tausch eines Paketes mit einem seiner Nachbarpakete.
	 * @param x Die X-Position des Paketes.
	 * @param y Die Y-Position des Paketes.
	 * @param dir Die Tauschrichtung.
	 * @return Die am Tausch beteiligten Pakete.
	 */
	private Entry<Point,Point> generateswap(int x,int y,int dir){
		switch (dir) {
		case 0:
			return new SimpleEntry(new Point(x,y),new Point(x+1,y));
		case 1:
			return new SimpleEntry(new Point(x,y),new Point(x,y+1));
		}
		return null;
	}
	
	/**
	 * Gibt die Effizienz des Tausches zweier Pakete zurück.
	 * @param swap Die am Tausch beteiligten Pakete.
	 * @return Die Effizienz.
	 */
	private int swapEfficiency(Entry<Point,Point> swap){
		if(swap.getKey().x<swap.getValue().x){
			return getPackage(swap.getKey()).target.x-getPackage(swap.getValue()).target.x;
		}else if(swap.getKey().x>swap.getValue().x){
			return getPackage(swap.getValue()).target.x-getPackage(swap.getKey()).target.x;
		}else if(swap.getKey().y<swap.getValue().y){
			return getPackage(swap.getKey()).target.y-getPackage(swap.getValue()).target.y;
		}else if(swap.getKey().y>swap.getValue().y){
			return getPackage(swap.getValue()).target.y-getPackage(swap.getKey()).target.y;
		}
		return 0;
	}
	
	/**
	 * Tascht zwei Pakete.
	 * @param swap Die am Tausch beteiligten Pakete.
	 * @param movediaghouse Die Bewegung der Pakete angeordnet nach der Position der Pakete.
	 * @param movediagpackage Die Bewegung der Pakete angeordnet nach den Zielen der Pakete.
	 */
	private void swap(Entry<Point,Point> swap,int[][] movediaghouse,int[][] movediagpackage){
		if(swap.getKey().x<swap.getValue().x){
			movediaghouse[swap.getKey().x][swap.getKey().y] = Package.Right;
			movediaghouse[swap.getValue().x][swap.getValue().y] = Package.Left;
			movediagpackage[getPackage(swap.getKey()).target.x][getPackage(swap.getKey()).target.y] = Package.Right;
			movediagpackage[getPackage(swap.getValue()).target.x][getPackage(swap.getValue()).target.y] = Package.Left;
		}else if(swap.getKey().x>swap.getValue().x){
			movediaghouse[swap.getKey().x][swap.getKey().y] = Package.Left;
			movediaghouse[swap.getValue().x][swap.getValue().y] = Package.Right;
			movediagpackage[getPackage(swap.getKey()).target.x][getPackage(swap.getKey()).target.y] = Package.Left;
			movediagpackage[getPackage(swap.getValue()).target.x][getPackage(swap.getValue()).target.y] = Package.Right;
		}else if(swap.getKey().y<swap.getValue().y){
			movediaghouse[swap.getKey().x][swap.getKey().y] = Package.Down;
			movediaghouse[swap.getValue().x][swap.getValue().y] = Package.UP;
			movediagpackage[getPackage(swap.getKey()).target.x][getPackage(swap.getKey()).target.y] = Package.Down;
			movediagpackage[getPackage(swap.getValue()).target.x][getPackage(swap.getValue()).target.y] = Package.UP;
		}else if(swap.getKey().y>swap.getValue().y){
			movediaghouse[swap.getKey().x][swap.getKey().y] = Package.UP;
			movediaghouse[swap.getValue().x][swap.getValue().y] = Package.Down;
			movediagpackage[getPackage(swap.getKey()).target.x][getPackage(swap.getKey()).target.y] = Package.UP;
			movediagpackage[getPackage(swap.getValue()).target.x][getPackage(swap.getValue()).target.y] = Package.Down;
		}
		Package p = packages[swap.getKey().x][swap.getKey().y];
		packages[swap.getKey().x][swap.getKey().y] = packages[swap.getValue().x][swap.getValue().y];
		packages[swap.getValue().x][swap.getValue().y] = p;
	}
	
	/**
	 * Gibt ein Paket zurück.
	 * @param pos Die Position des Paketes.
	 * @return Das Paket.
	 */
	private Package getPackage(Point pos){
		return packages[pos.x][pos.y];
	}
}
