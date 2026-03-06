package Mißglückte.Drohnenlieferung;

import java.awt.Point;
import java.util.AbstractMap.SimpleEntry;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import javax.swing.text.html.parser.Entity;

/**
 * Ein Paket.
 * 
 * @author philipp
 *
 */
public class Package {
	/**
	 * Richtung: Nirgendwohin
	 */
	public static final int None = 0;
	/**
	 * Richtung: Hoch
	 */
	public static final int UP = 1;
	/**
	 * Richtung: Runter
	 */
	public static final int Down = 2;
	/**
	 * Richtung: Links
	 */
	public static final int Left = 3;
	/**
	 * Richtung: Rechts
	 */
	public static final int Right = 4;
	
	/**
	 * Die aktuelle Position des Paketes.
	 */
	public Point pos;
	/**
	 * Die Zielposition des Paketes.
	 */
	public Point target;
	
	/**
	 * Erstellt ein Paket.
	 * @param pos Die aktuelle Position des Paketes.
	 * @param target Die Zielposition des Paketes.
	 */
	public Package(Point pos,Point target){
		this.pos = pos;
		this.target = target;
	}
	
	/**
	 * Wandelt ein Paket in eine Zeichenkette um.
	 */
	@Override
	public String toString(){
		return target.y + " , " + target.x;
	}
	
	/**
	 * Gibt die Distanz eines Paketes zu seinem Ziel als Gleitkommazahl zurück.
	 * @return Die Distanz.
	 */
	public float getDistancefloat(){
		return Math.abs(pos.x-target.x)+Math.abs(pos.y-target.y);
	}
	
	/**
	 * Gibt die Distanz eines Paketes zu seinem Ziel als Ganzzahl zurück.
	 * @return Die Distanz.
	 */
	public int getDistance(){
		return Math.abs(pos.x-target.x)+Math.abs(pos.y-target.y);
	}
	
	/**
	 * Bewegt das Paket in eine Richtung.
	 * @param direction Die Richtung.
	 */
	public void move(int direction){
		move(pos,direction);
	}
	
	/**
	 * Bewegt das Paket eine Richtung zurück.
	 * @param direction Die Richtung.
	 */
	public void moveback(int direction){
		moveback(pos,direction);
	}
	
	/**
	 * Bewegt einen Punkt in eine Richtung.
	 * @param pos Der Punkt.
	 * @param direction Die Richtung.
	 */
	public static void move(Point pos,int direction){
		switch(direction){
		case UP:
			pos.y--;
			break;
		case Down:
			pos.y++;
			break;
		case Left:
			pos.x--;
			break;
		case Right:
			pos.x++;
			break;
		}
	}
	
	/**
	 * Bewegt einen Punkt in eine Richtung zurück.
	 * @param pos Der Punkt.
	 * @param direction Die Richtung.
	 */
	public static void moveback(Point pos,int direction){
		switch(direction){
		case UP:
			pos.y++;
			break;
		case Down:
			pos.y--;
			break;
		case Left:
			pos.x++;
			break;
		case Right:
			pos.x--;
			break;
		}
	}
	
	/**
	 * Kopiert einen Punkt und bewegt diesen in eine Richtung.
	 * @param pos Der Punkt .
	 * @param direction Die Richtung.
	 * @return Der neue Punkt.
	 */
	public static Point getmoveed(Point pos,int direction){
		Point result = new Point(pos);
		switch(direction){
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
	 * Kopiert einen Punkt und bewegt diesen in eine Richtung zurück.
	 * @param pos Der Punkt.
	 * @param direction Die Richtung.
	 * @return Der neue Punkt.
	 */
	public static Point getmoveedback(Point pos,int direction){
		Point result = new Point(pos);
		switch(direction){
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
}
