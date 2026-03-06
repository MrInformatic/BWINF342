package Mißglückte.Drohnenlieferung;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.stream.IntStream;

/**
 * Speichert die Lösung eines Algorithmus.
 * 
 * @author philipp
 *
 */
public class SolveSaver {
	/**
	 * Speichert eine Lösung eines Algorithmus
	 * @param file Der Zielphat der Datei.
	 * @param solve Die Bewegung der Pakete angeordnet nach der jeweiligen Position 
	 * 		des Paketes im Lösungsprozess.
	 * @param sizex Die Breite der Welt.
	 * @param sizey Die Höhe der Welt.
	 */
	public static void save(File file,int[][][] solve,int sizex,int sizey){
		try{
			BufferedWriter writer = new BufferedWriter(new FileWriter(file));
			IntStream.range(0,sizex)
					.forEach(x -> IntStream.range(0,sizey)
							.peek(y -> {
								try{
									writer.write(x+" "+y+" ");
								}catch(Exception e){}
							})
							.peek(y -> IntStream.range(0,solve.length)
									.forEach(l -> {
										try{
											writer.write(dirToStr(solve[l][y][x]));
										}catch(Exception e){}
									}))
							.forEach(y -> {
								try{
									writer.newLine();
								}catch(Exception e){}
							}));
			writer.close();
		}catch(Exception e){
			
		}
	}
	
	/**
	 * Wandelt eine Richtung in ein Zeichen NSWO_ um.
	 * @param value Die Richtung.
	 * @return Das Zeichen.
	 */
	private static String dirToStr(int value){
		switch (value) {
		case Package.None:
			return "_";
		case Package.UP:
			return "N";
		case Package.Down:
			return "S";
		case Package.Left:
			return "W";
		case Package.Right:
			return "O";
		}
		return "";
	}
}
