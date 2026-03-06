package Mißglückte.Drohnenlieferung;

import java.util.Map.Entry;

/**
 * Ein Skelett für die Lösungsalgorithmen.
 * 
 * @author philipp
 *
 */
public abstract class Solver{
	
	/**
	 * Erstellt eine Instanz der Klasse.
	 * @param packages Die Pakete angeordnet nach ihren Zielen.
	 * @param sizex Die Breite der zu analysierenden Welt.
	 * @param sizey Die Höhe der zu analysierenden Welt.
	 */
	public Solver(Package[][] packages,int sizex,int sizey){
		
	}
	
	/**
	 * Über diese Methode wird die Lösung der einzelnen Algorithmen zurückgegeben.
	 * @return Die Lösung der Algorithmen. Als Key die Bewegung der Pakete angeordnet nach der jeweiligen Position 
	 * 		des Paketes im Lösungsprozesses und als Value die Bewegung der Pakete angeordnet nach den Zielen der Pakete.
	 */
	public abstract Entry<int[][][],int[][][]> solve();
}
