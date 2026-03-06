package Torkelnde.Yamyams;

import java.awt.Point;
import java.util.AbstractMap.SimpleEntry;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Ein Terrain(Welt) aus Fields(Felder)
 * 
 * @author philipp
 *
 */
public class Terrain {
	/**
	 * Die Fields(Felder) des Terrains(Welt)
	 */
	private Field[][] terrain;
	/**
	 * Die Breite des Terrains(Welt)
	 */
	private int sizex;
	/**
	 * Die Höhe des Terrains(Welt)
	 */
	private int sizey;
	
	/**
	 * Erstellt ein 2-dimensionales Terrain(Welt) aus Fields(Feldern).
	 * 
	 * @param sizex Die Breite des Terrains(Welt)
	 * @param sizey Die Höhe des Terrains(Welt)
	 */
	public Terrain(int sizex,int sizey){
		terrain = new Field[sizex][sizey];
		this.sizex = sizex;
		this.sizey = sizey;
	}
	
	/**
	 * Gibt die Breite des Terrains(Welt) zurück.
	 * 
	 * @return Breite des Terrains(Welt)
	 */
	public int getSizeX(){
		return sizex;
	}
	
	/**
	 * Gibt die Höhe des Terrains(Welt) zurück.
	 * 
	 * @return Höhe des Terrains(Welt)
	 */
	public int getSizeY(){
		return sizey;
	}
	
	
	/**
	 * Gibt ein Feld des Terrains(Welt) zurück.
	 * 
	 * @param x X-Position des Fields(Feld)
	 * @param y Y-Position des Fields(Feld)
	 * @return Das Field(Feld)
	 */
	public Field getField(int x,int y){
		return terrain[x][y];
	}
	
	/**
	 * Gibt ein Field(Feld) des Terrains(Welt) zurück.
	 * 
	 * @param point Position des Fields(Feld)
	 * @return Das Field(Feld)
	 */
	public Field getField(Point point){
		return terrain[point.x][point.y];
	}
	
	/**
	 * Setzt ein Field(Feld) (nur für den Loader).
	 * 
	 * @param x X-Position des Fields(Feld)
	 * @param y Y-Position des Fields(Feld)
	 * @param field Das zu setzende Field(Feld)
	 */
	public void setField(int x,int y,Field field){
		terrain[x][y] = field;
	}
	
	/**
	 * Gibt die Positionen der Fields(Felder) des Terrains(Welt), die in den Parametern 
	 * beschriebenen Eigenschaften übereinstimmen, zurück.
	 * 
	 * @param meta Die Meta-Daten der Fields(Felder)
	 * @param walkable Die Begehbarkeit der Fields(Felder)
	 * @return Die Positionen der Fields(Felder)
	 */
	public Point[] getFields(int meta,boolean walkable){
		return IntStream.range(0,getSizeY())
				.parallel()
				.mapToObj(i -> IntStream.range(0,getSizeX())
						.filter(n -> getField(n,i).walkable==walkable&&getField(n,i).meta==meta)
						.mapToObj(n -> new Point(n,i)))
				.flatMap(i->i)
				.toArray(Point[]::new);
	}
	
	/**
	 * Gibt die Anzahl der Fields(Felder) des Terrains(Welt), die in den Parametern 
	 * beschriebenen Eigenschaften übereinstimmen, zurück.
	 * 
	 * @param meta Die Meta-Daten der Fields(Felder)
	 * @param walkable Die Begehbarkeit der Fields(Felder)
	 * @return Die Anzahl der Fields(Felder)
	 */
	public int getFieldsCount(int meta,boolean walkable){
		return (int)Arrays.stream(terrain)
				.flatMap(Arrays::stream)
				.parallel()
				.filter(i -> i.meta==meta&&i.walkable==walkable)
				.count();
	}
	
	/**
	 * Gibt die Positionen der Fields(Felder) des Terrains(Welt), die in den Parametern 
	 * beschriebenen Eigenschaften übereinstimmen, zurück.
	 * 
	 * @param walkable Die Begehbarkeit der Fields(Felder)
	 * @return Die Positionen der Fields(Felder)
	 */
	public Point[] getWalkableFields(boolean walkable){
		return IntStream.range(0,getSizeY())
				.parallel()
				.mapToObj(i -> IntStream.range(0,getSizeX())
						.filter(n -> getField(n,i).walkable==walkable)
						.mapToObj(n -> new Point(n,i)))
				.flatMap(i->i)
				.toArray(Point[]::new);
	}
	
	/**
	 * Gibt die Anzahl der Fields(Felder) des Terrains(Welt), die in den Parametern 
	 * beschriebenen Eigenschaften übereinstimmen, zurück.
	 * 
	 * @param walkable walkable Die Begehbarkeit der Fields(Felder)
	 * @return Die Anzahl der Fields(Felder)
	 */
	public int getWalkableFieldsCount(boolean walkable){
		return (int)Arrays.stream(terrain)
				.flatMap(Arrays::stream)
				.parallel()
				.filter(i -> i.walkable==walkable)
				.count();
	}
	
	/**
	 * Gibt die Positionen der Fields(Felder) des Terrains(Welt), die in den Parametern 
	 * beschriebenen Eigenschaften übereinstimmen, zurück.
	 * 
	 * @param meta Die Meta-Daten der Fields(Felder)
	 * @return Die Positionen der Fields(Felder)
	 */
	public Point[] getMetaFields(int meta){
		return IntStream.range(0,getSizeY())
				.parallel()
				.mapToObj(i -> IntStream.range(0,getSizeX())
						.filter(n -> getField(n,i).meta==meta)
						.mapToObj(n -> new Point(n,i)))
				.flatMap(i->i)
				.toArray(Point[]::new);
	}
	
	/**
	 * Gibt die Anzahl der Fields(Felder) des Terrains(Welt), die in den Parametern 
	 * beschriebenen Eigenschaften übereinstimmen, zurück.
	 * 
	 * @param meta Die Meta-Daten der Fields(Felder)
	 * @return Die Anzahl der Fields(Felder)
	 */
	public int getMetaFieldsCount(int meta){
		return (int)Arrays.stream(terrain)
				.flatMap(Arrays::stream)
				.parallel()
				.filter(i -> i.meta==meta)
				.count();
	}
	
	/**
	 * Setzt die Meta-Daten der Fields(Felder) an den übergebenen Positionen.
	 * 
	 * @param points Die Positionen der Fields(Felder)
	 * @param meta Die zu setzenden Meta-Daten
	 */
	public void setMetaofFields(Point[] points,int meta){
		Arrays.stream(points).parallel().forEach(i -> getField(i).meta = meta);
	}
	
	/**
	 * Setzt die Meta-Daten der Fields(Felder) an den übergebenen Positionen und
	 * die Daten der Fields(Felder) an den dazugehörigen Positionen.
	 * 
	 * @param data Die Positionen der Fields(Felder) und die dazugehörigen Daten
	 * @param meta Die zu setzenden Meta-Daten
	 */
	public void setDataofFields(Entry<Point,Float>[] data,int meta){
		Stream.of(data)
			.parallel()
			.forEach(i -> {
				getField(i.getKey()).meta = meta;
				getField(i.getKey()).data = i.getValue();
			});
	}
	
	/**
	 * Setzt die Meta-Daten der Fields(Felder), die mit den übergebenen Meta-Daten
	 * übereinstimmen, zurück.
	 * 
	 * @param meta Die Meta-Daten der Fields(Felder)
	 */
	public void resetMeta(int meta){
		IntStream.range(0,getSizeY())
			.parallel()
			.forEach(y -> IntStream.range(0,getSizeX())
				.filter(x -> getField(x,y).meta==meta)
				.forEach(x -> getField(x,y).meta = Field.NONE));
	}
	
	/**
	 * Setzt die Daten aller Fields(Felder) zurück.
	 */
	public void resetData(){
		IntStream.range(0,getSizeY())
			.parallel()
			.forEach(y -> IntStream.range(0,getSizeX())
				.forEach(x -> getField(x,y).data = 0f));
	}
}
