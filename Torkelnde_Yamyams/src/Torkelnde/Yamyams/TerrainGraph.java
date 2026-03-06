package Torkelnde.Yamyams;

import java.awt.Point;
import java.lang.reflect.Array;
import java.util.AbstractMap.SimpleEntry;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.Stream.Builder;

/**
 * Eine Version des Graphen, der dazu ausgelegt ist, ein Terrain(Welt) mit den Bewegungsmustern
 * der Yamyams zu analysieren. Point sind die Positionen der Felder des Terrains(Welt), werden in 
 * der Dokumentation aber als Felder bezeichnet.
 * 
 * @author philipp
 *
 */
public class TerrainGraph extends Graph<Point>{
	/**
	 * Richtung Hoch
	 */
	public static final int UP = 0;
	/**
	 * Richtung Runter
	 */
	public static final int Down = 1;
	/**
	 * Richtung Links
	 */
	public static final int Left = 2;
	/**
	 * Richtung Rechts
	 */
	public static final int Right = 3;
	
	/**
	 * Das Terrain(Welt), welches zu analysieren ist.
	 */
	private Terrain terrain;
	/**
	 * Die sicheren Felder des Terrains(Welt)
	 */
	private Point[] save;
	/**
	 * Die unsicheren Felder des Terrains(Welt)
	 */
	private Point[] unsave;
	/**
	 * Die Zielfelder der Yamyams
	 */
	private Point[] targets;
	/**
	 * Felder des Terrains(Welt) mit undefinierter Wahrscheinlichkeit, auf ein Zielfeld 
	 * der Yamyams zu gelangen.
	 */
	private Point[] undifined;
	/**
	 * Felder des Terrains(Welt) mit definierter Wahrscheinlichkeit und der dazugehörigen
	 * Wahrscheinlichkeit, auf ein Zielfeld der Yamyams zu gelangen.
	 */
	private Entry<Point,Float>[] probability;
	
	/**
	 * Erstellt den Graphen und generiert seine Kanten
	 * 
	 * @param terrain Das zu analysierende Terrain(Welt)
	 */
	public TerrainGraph(Terrain terrain) {
		super(terrain.getWalkableFields(true));
		this.terrain = terrain;
		generate(this::terrainFunction,true);
	}
	
	/**
	 * Gibt die Zielfelder der Yamyams zurück.
	 * 
	 * @return Die Zielfelder
	 */
	public Point[] getTargets(){
		if(targets==null){
			analyseTargets();
		}
		return targets;
	}
	
	/**
	 * Gibt die unsicheren Felder zurück.
	 * 
	 * @return Die unsicheren Felder
	 */
	public Point[] getUnsave(){
		if(save==null){
			analyseUnsave();
		}
		return unsave;
	}
	
	/**
	 * Gibt die sicheren Felder zurück.
	 * 
	 * @return Die sicheren Felder 
	 */
	public Point[] getSave(){
		if(save==null){
			analyseSave();
		}
		return save;
	}
	
	/**
	 * Analysiert das Terrain(Welt) auf sichere Felder
	 */
	private void analyseSave(){
		if(unsave==null){
			analyseUnsave();
		}
		save = getNotConected(unsave,targets,true).toArray(Point[]::new);
	}
	
	/**
	 * Analysiert das Terrain(Welt) auf unsichere Felder
	 */
	private void analyseUnsave(){
		if(targets==null){
			analyseTargets();
		}
		unsave = getNotConected(targets,true).toArray(Point[]::new);
	}
	
	/**
	 * Findet die Zielfelder der Yamyams heraus.
	 */
	private void analyseTargets(){
		targets = terrain.getMetaFields(Field.TARGET);
	}
	
	/**
	 * Gibt die Felder mit undefiniert Wahrscheinlichkeit, auf ein Zielfeld der
	 * Yamyams zu gelangen, zurück.
	 * 
	 * @return Die Felder mit undefiniert Wahrscheinlichkeit
	 */
	public Point[] getUndifined(){
		if(undifined==null){
			analyseProbability();
		}
		return undifined;
	}
	
	/**
	 * Gibt die Felder mit definiert Wahrscheinlichkeit, auf ein Zielfeld der
	 * Yamyams und die dazugehörige Wahrscheinlichkeit zu gelangen, zurück.
	 * 
	 * @return Die Felder mit dazugehöriger Wahrscheinlichkeit
	 */
	public Entry<Point,Float>[] getProbability(){
		if(probability==null){
			analyseProbability();
		}
		return probability;
	}
	
	/**
	 * Analysiert das Terrain(Welt) auf Felder mit definierter und undefinierter Wahrscheinlichkeit,
	 * auf ein Zielfeld der Yamyams zu gelangen.
	 */
	private void analyseProbability(){
		if(save==null){
			analyseSave();
		}
		probability = getProbability(joinPointArrays(save,targets),unsave,true);
		undifined = Stream.of(probability)
				.parallel()
				.filter(i -> i.getValue()<0)
				.map(i -> i.getKey())
				.toArray(Point[]::new);
		probability = Stream.of(probability)
				.parallel()
				.filter(i -> i.getValue()>=0)
				.toArray(Entry[]::new);
	}
	
	/**
	 * Gibt alle Felder, die in einer Richtung von einem Startpunkt liegen und begehbar sind
	 * und keine Zielfelder sind, zurück, bis man auf ein nicht begehbares Feld oder Zielfeld 
	 * stößt.
	 * 
	 * @param start Der Startpunkt
	 * @param direction Die Richtung
	 * @return Die Felder
	 */
	private Stream<Point> getAllPointsInDirection(Point start,int direction){
		Builder<Point> points = Stream.builder();
		Stream.iterate(moveonce(start,direction),i -> moveonce(i,direction))
				.peek(i -> {if(terrain.getField(i).walkable&&terrain.getField(i).meta==Field.NONE){points.add(i);}})
				.filter(i -> (!terrain.getField(i).walkable)||terrain.getField(i).meta==Field.TARGET)
				.findAny();
		return points.build();
	}
	
	/**
	 * Gibt den Punkt, der in einer Richtung neben dem Startpunkt liegt, zurück.
	 * 
	 * @param start Der Startpunkt
	 * @param direction Die Richtung
	 * @return Das danebenliegende Feld
	 */
	public Point moveonce(Point start,int direction){
		Point result = new Point(start);
		switch (direction) {
		case UP:
			result.y--;
			break;
		case Down:
			result.y++;
			break;
		case Left:
			result.x--;
			break;
		case Right:
			result.x++;
			break;
		}
		return result;
	}
	
	/**
	 * Gibt den Punkt, der in der entgegengesetzten Richtung neben dem Startpunkt liegt, zurück.
	 * (Gegenteil von "moveonce")
	 * 
	 * @param start Der Startpunkt
	 * @param direction Die Richtung
	 * @return Das danebenliegende Feld
	 */
	public Point moveonceback(Point start,int direction){
		Point result = new Point(start);
		switch (direction) {
		case UP:
			result.y++;
			break;
		case Down:
			result.y--;
			break;
		case Left:
			result.x++;
			break;
		case Right:
			result.x--;
			break;
		}
		return result;
	}
	
	/**
	 * Die Funktion zum Generieren der Kanten des Graphen.
	 * Sie gibt die Felder, von denen man das Startfeld als Yamyam erreichen kann, zurück.
	 * 
	 * @param point Das Startfeld
	 * @return Die mit diesem Feld verbundenen Felder
	 */
	public Stream<Point> terrainFunction(Point point){
		if(terrain.getField(point).meta==Field.TARGET){
			return IntStream.range(0,4)
					.parallel()
					.mapToObj(i -> getAllPointsInDirection(point,i))
					.flatMap(i->i);
		}else{
			return IntStream.range(0,4)
					.parallel()
					.filter(i -> !terrain.getField(moveonceback(point,i)).walkable)
					.mapToObj(i -> getAllPointsInDirection(point,i))
					.flatMap(i->i);
		}
	}
	
	/**
	 * Fügt Point-Arrays zusammen
	 * 
	 * @param arrays Die einzelnen Arrays
	 * @return Die zusammengefügte Array
	 */
	private static Point[] joinPointArrays(Point[]... arrays){
	    return Arrays.stream(arrays).flatMap(Stream::of).distinct().toArray(Point[]::new);
	}
}
