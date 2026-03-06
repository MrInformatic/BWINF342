package Mißglückte.Drohnenlieferung;

import java.awt.Point;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Map.Entry;
import java.util.Stack;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Die Welt.
 * 
 * @author philipp
 *
 */
public class World {
	/**
	 * Die Pakete der Welt angeordnet nach den Zielen der Pakete.
	 */
	private Package[][] packages;
	/**
	 * Die Breite der Welt.
	 */
	private int sizex;
	/**
	 * Die Höhe der Welt.
	 */
	private int sizey;
	
	/**
	 * Gibt die Höhe der Welt zurück.
	 * @return Die Höhe der Welt.
	 */
	public int getSizeX(){
		return sizex;
	}
	
	/**
	 * Gibt die Breite der Welt zurück.
	 * @return Die Breite der Welt.
	 */
	public int getSizeY(){
		return sizey;
	}
	
	/**
	 * Erstellt eine Welt.
	 * @param sizex Die Breite der Welt.
	 * @param sizey Die Höhe der Welt.
	 */
	public World(int sizex,int sizey){
		packages = new Package[sizex][sizey];
		this.sizex = sizex;
		this.sizey = sizey;
	}
	
	/**
	 * Gibt ein Paket an einer bestimmten Zielposition zurück.
	 * @param x Die X-Zielposition des Paketes.
	 * @param y Die Y-Zielposition des Paketes.
	 * @return Das Paket.
	 */
	public Package getPackage(int x,int y){
		return packages[x][y];
	}
	
	/**
	 * Setzt ein Paket in die Welt an seine Zielposition.
	 * @param value Das Paket.
	 */
	public void setPackage(Package value){
		packages[value.target.x][value.target.y] = value;
	}
	
	/**
	 * Gibt alle Pakete der Welt zurück.
	 * @return Alle Pakete der Welt.
	 */
	public Package[][] getPackages(){
		return packages;
	}
	
	/**
	 * Die Entfernungen der Pakete zu ihren Zielen angeordnet nach den Zielen der Pakete.
	 * @return Die Entfernungen.
	 */
	public double[][] getPackageDistances(){
		return IntStream.range(0,packages.length).parallel()
				.mapToObj(x -> IntStream.range(0,packages[x].length)
						.mapToDouble(y -> packages[x][y].getDistancefloat())
						.toArray())
				.toArray(double[][]::new);
	}
	
	/**
	 * Die Distanz des Paketes mit der größten Distanz.
	 * @return Die Distanz
	 */
	public int getMaxDistance(){
		return IntStream.range(0,packages.length).parallel()
				.map(x -> IntStream.range(0,packages[x].length)
						.map(y -> packages[x][y].getDistance())
						.max().getAsInt())
				.max().getAsInt();
	}
	
	/**
	 * Löst das Problem mithilfe eines Algorithmus und gibt das Ergebnis zurück. Als Key die Bewegung der Pakete
	 * 		angeordnet nach der jeweiligen Position des Paketes im Lösungsprozesses und als Value die Bewegung der Pakete
	 * 		angeordnet nach den Zielen der Pakete.
	 * @param solverclass Der Algorithmus.
	 * @return Das Ergebnis des Algorithmus.
	 */
	public Entry<int[][][],int[][][]> solve(Class solverclass){
		try {
			if(solverclass.getSuperclass().equals(Solver.class)){
				Solver solver = (Solver)solverclass.getConstructors()[0].newInstance(packages,sizex,sizey);
				return solver.solve();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
}
