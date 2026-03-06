package Torkelnde.Yamyams;

/**
 * Ein Field(Feld).
 * 
 * @author philipp
 *
 */
public class Field {
	/**
	 * Meta-Daten: Keine Meta-Daten
	 */
	public static final int NONE = 0;
	/**
	 * Meta-Daten: Ziel
	 */
	public static final int TARGET = 1;
	/**
	 * Meta-Daten: Sicheres Feld
	 */
	public static final int SAVE = 2;
	/**
	 * Meta-Daten: Unsicheres Feld
	 */
	public static final int UNSAVE = 3;
	/**
	 * Meta-Daten: Feld mit definierter Wahrscheinlichkeit
	 */
	public static final int PROBABLE = 4;
	/**
	 * Meta-Daten: Feld mit undefinierter Wahrscheinlichkeit
	 */
	public static final int UNDEFINED = 5;
	
	/**
	 * Die Begehbarkeit des Feldes
	 */
	public boolean walkable;
	/**
	 * Die Meta-Daten des Feldes
	 */
	public int meta;
	/**
	 * Die Daten des Feldes
	 */
	public float data = 0f;
	
	/**
	 * Erstellt ein Field(Feld) mit Angaben über die Begehbarkeit und mit den Meta-Daten des Feldes.
	 * 
	 * @param walkable Gibt die Begehbarkeit an
	 * @param meta Gibt die Meta-Daten des Feldes an
	 */
	public Field(boolean walkable,int meta){
		this.walkable = walkable;
		this.meta = meta;
	}
}
