package Torkelnde.Yamyams;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Panel;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.FileReader;
import java.lang.management.GarbageCollectorMXBean;
import java.nio.Buffer;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.Queue;
import java.util.Vector;
import java.util.stream.IntStream;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.plaf.FileChooserUI;
import javax.swing.text.Position;

/**
 * Die Hauptklasse des Programms
 * 
 * @author philipp
 *
 */
public class Main implements ActionListener{
	/**
	 * Initialisiert das Programm
	 * 
	 * @param args Argumente
	 */
	public static void main(String[] args) {
		new Main();
	}
	
	/**
	 * Das Fenster
	 */
	private JFrame frame;
	/**
	 * Zum Scrollen im Terrain(Welt)
	 */
	private JScrollPane pane;
	/**
	 * Das Terrain(Welt) Visualizer(Zeichner)
	 */
	private JTerainVisualizer visualizer;
	/**
	 * Das Menü
	 */
	private JMenuBar menubar;
	/**
	 * Der Datei-Menü-Abschnitt
	 */
	private JMenu datei;
	/**
	 * Die Datei-Menü-Abschnitts-Optionen
	 */
	private JMenuItem[] dateiitems;
	/**
	 * Der Analyse-Menü-Abschnitt
	 */
	private JMenu analyze;
	/**
	 * Die Analyse-Menü-Abschnitts-Optionen
	 */
	private JMenuItem[] analyzeitems;
	/**
	 * Der Open-Dialog
	 */
	private JFileChooser openandsave;
	
	/**
	 * Erstellt das Fenster, seinen Inhalt und sorgt dafür, dass später die Welt zu sehen ist.
	 */
	public Main(){
		frame = new JFrame("Torkelnde Yamyams");
		frame.setSize(800, 600);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		visualizer = new JTerainVisualizer(true,null);
		visualizer.setBackground(new Color(255,255,255));
		visualizer.setPreferredSize(new Dimension(10000,10000));

		pane = new JScrollPane(visualizer);
		
		menubar = new JMenuBar();
		
		datei = new JMenu("Datei");
		dateiitems = new JMenuItem[3];
		dateiitems[0] = new JMenuItem("Open");
		dateiitems[1] = new JMenuItem("Save Image");
		dateiitems[2] = new JMenuItem("Close");
		for(int i=0;i<dateiitems.length;i++){
			datei.add(dateiitems[i]);
			dateiitems[i].addActionListener(this);
		}
		
		analyze = new JMenu("Analyze");
		analyzeitems = new JMenuItem[2];
		analyzeitems[0] = new JMenuItem("Show Save and Unsave");
		analyzeitems[1] = new JMenuItem("Show Plausibility");
		for(int i=0;i<analyzeitems.length;i++){
			analyze.add(analyzeitems[i]);
			analyzeitems[i].addActionListener(this);
		}
		
		menubar.add(datei);
		menubar.add(analyze);
		
		frame.setJMenuBar(menubar);
		
		frame.setContentPane(pane);
		frame.setVisible(true);
		
		openandsave = new JFileChooser("./res");
	}

	/**
	 * Bearbeitet Benutzer-Interaktionen
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		if(e.getSource() instanceof JMenuItem){
			switch(((JMenuItem)e.getSource()).getText()){
			case "Open":
				Open();
				break;
			case "Save Image":
				Save_Image();
				break;
			case "Close":
				Close();
				break;
			case "Show Save and Unsave":
				Show_Save_and_Unsave();
				break;
			case "Show Plausibility":
				Show_Plausibility();
				break;
			}
		}
	}
	
	/**
	 * Das Terrain(Welt)
	 */
	private Terrain terrain;
	/**
	 * Der Graph zum Analysieren des Terrains(Welt) mit den Bewegungsmustern der Yamyams 
	 */
	private TerrainGraph graph;
	
	/**
	 * Öffnet einen Open-Dialog, lädt die vom Benutzer ausgewählte Welt und generiert einen
	 * Graphen mit den Bewegungsmustern der Yamyams
	 */
	private void Open(){
		int result = openandsave.showOpenDialog(frame);
		if(result == JFileChooser.APPROVE_OPTION){
			terrain = TerrainLoader.load(openandsave.getSelectedFile());
			graph = new TerrainGraph(terrain);
		}
		visualizer.setTerrain(terrain);
		pane.repaint();
	}
	
	/**
	 * Öffnet einen Save-Dialog und speichert einen Screenshot von der Welt an einer
	 * vom Benutzer ausgewählten Stelle.
	 */
	private void Save_Image(){
		int result = openandsave.showSaveDialog(frame);
		if(result == JFileChooser.APPROVE_OPTION){
			visualizer.saveImage(openandsave.getSelectedFile());
		}
	}
	
	/**
	 * Schließt das Programm
	 */
	private void Close(){
		frame.dispatchEvent(new WindowEvent(frame,WindowEvent.WINDOW_CLOSING));
	}
	
	/**
	 * Zeigt alle sicheren und unsicheren Fields(Felder) des Terrains(Welt)
	 */
	private void Show_Save_and_Unsave(){
		terrain.resetMeta(Field.PROBABLE);
		terrain.resetMeta(Field.UNDEFINED);
		terrain.resetData();
		terrain.setMetaofFields(graph.getUnsave(),Field.UNSAVE);
		terrain.setMetaofFields(graph.getSave(),Field.SAVE);
		pane.repaint();
	}
	
	/**
	 * Zeigt die Wahrscheinlichkeiten der einzelnen Fields(Felder) des Terrains(Feld) in Stufen von
	 * Grün(sicher) über Gelb über Rot(unsicher) an. Felder, dessen Wahrscheinlichkeit nicht 
	 * bestimmt werden kann, werden mit einem Kreuz markiert. 
	 */
	private void Show_Plausibility(){
		terrain.resetMeta(Field.SAVE);
		terrain.resetMeta(Field.UNSAVE);
		terrain.resetMeta(Field.PROBABLE);
		terrain.resetData();
		terrain.setDataofFields(graph.getProbability(),Field.PROBABLE);
		terrain.setMetaofFields(graph.getUndifined(),Field.UNDEFINED);
		terrain.setMetaofFields(graph.getTargets(), Field.TARGET);
		pane.repaint();
	}
}
