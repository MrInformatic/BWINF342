package Mißglückte.Drohnenlieferung;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.ScrollPane;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.util.Map.Entry;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.Timer;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;

/**
 * Die Hauptklasse.
 * 
 * @author philipp
 *
 */
public class Main implements ActionListener{
	public static void main(String[] args){
		new Main();
	}
	
	/**
	 * Das Fenster.
	 */
	private JFrame frame;
	/**
	 * Die Fläche, auf der man die Welt sieht.
	 */
	private JScrollPane pane;
	/**
	 * Der Zeichner der Welt.
	 */
	private JWorldVisualizer visualizer;
	/**
	 * Die Menüzeile.
	 */
	private JMenuBar menubar;
	/**
	 * Das Datei-Menü.
	 */
	private JMenu datei;
	/**
	 * Die Einträge des Datei-Menüs.
	 */
	private JMenuItem[] dateiitems;
	/**
	 * Das Analyse-Menü.
	 */
	private JMenu analyze;
	/**
	 * Die Einträge des Analyse-Menüs
	 */
	private JMenuItem[] analyzeitems;
	/**
	 * Der Open- und Save-Dialog.
	 */
	private JFileChooser openandsave;
	
	/**
	 * Das Ergebnis des zuletzt verwendeten Algorithmus.
	 */
	private int[][][] lastresult;
	
	/**
	 * Erstellt das Programm.
	 */
	public Main(){
		frame = new JFrame("Mißglückte Drohnenlieferung");
		frame.setSize(800, 600);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		visualizer = new JWorldVisualizer(true,null);
		visualizer.setBackground(new Color(255,255,255));
		visualizer.setPreferredSize(new Dimension(10000,10000));
		
		pane = new JScrollPane(visualizer);
		
		menubar = new JMenuBar();
		
		datei = new JMenu("Datei");
		dateiitems = new JMenuItem[5];
		dateiitems[0] = new JMenuItem("Open");
		dateiitems[1] = new JMenuItem("Open Solve");
		dateiitems[2] = new JMenuItem("Create Random World");
		dateiitems[3] = new JMenuItem("Save Solve");
		dateiitems[4] = new JMenuItem("Close");
		for(int i=0;i<dateiitems.length;i++){
			datei.add(dateiitems[i]);
			dateiitems[i].addActionListener(this);
		}
		
		analyze = new JMenu("Solve");
		analyzeitems = new JMenuItem[4];
		analyzeitems[0] = new JMenuItem("Bruteforce");
		analyzeitems[1] = new JMenuItem("WHCA");
		analyzeitems[2] = new JMenuItem("Bubble");
		analyzeitems[3] = new JMenuItem("Global");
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
	 * Wird ausgeführt, wenn ein Button gedrückt wird und kümmert sich um diese Events.
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		if(e.getSource() instanceof JMenuItem){
			switch(((JMenuItem)e.getSource()).getText()){
			case "Open":
				Open();
				break;
			case "Open Solve":
				Open_Solve();
				break;
			case "Create Random World":
				Create_Random_World();
				break;
			case "Save Solve":
				Save_Solve();
				break;
			case "Close":
				Close();
				break;
			case "Bruteforce":
				Bruteforce();
				break;
			case "WHCA":
				WHCA();
				break;
			case "Bubble":
				Bubble();
				break;
			case "Global":
				Global();
				break;
			}
		}
	}
	
	/**
	 * Die Welt.
	 */
	private World world;
	
	/**
	 * Zeigt den Open-Dialog und öffnet die markierte Welt.
	 */
	private void Open(){
		int result = openandsave.showOpenDialog(frame);
		if(result == JFileChooser.APPROVE_OPTION){
			world = WorldLoader.load(openandsave.getSelectedFile());
			lastresult = null;
		}
		visualizer.setWorld(world);
		pane.repaint();
	}
	
	/**
	 * Zeigt den Open-Dialog und öffnet die markierte Lösungsdatei, falls eine Welt geladen ist.
	 */
	private void Open_Solve(){
		if(world!=null){
			int result = openandsave.showOpenDialog(frame);
			if(result == JFileChooser.APPROVE_OPTION){
				Entry<int[][][],int[][][]> solve = SolveLoader.load(openandsave.getSelectedFile(),world);
				lastresult = solve.getKey();
				visualizer.visualizeSolve(solve.getValue());
			}
		}else{
			JOptionPane.showMessageDialog(frame,"No world found! Open a world.");
		}
	}
	
	/**
	 * Kreiert eine Welt, in der die Pakete zufällig verteilt werden.
	 */
	private void Create_Random_World(){
		String size = JOptionPane.showInputDialog(frame,"Type in the Size","5");
		world = WorldCreator.create(Integer.parseInt(size));
		visualizer.setWorld(world);
		pane.repaint();
	}
	
	/**
	 * Speichert das Ergebnis des zuletzt ausgeführten Algorithmus.
	 */
	private void Save_Solve(){
		if(lastresult != null){
			int result = openandsave.showSaveDialog(frame);
			if(result == JFileChooser.APPROVE_OPTION){
				SolveSaver.save(openandsave.getSelectedFile(),lastresult,world.getSizeX(),world.getSizeY());
			}
		}else{
			JOptionPane.showMessageDialog(frame,"No solve found! Go to Analyse and choose the algorithm to solve the problem.");
		}
	}
	
	/**
	 * Schließt das Programm.
	 */
	private void Close(){
		frame.dispatchEvent(new WindowEvent(frame,WindowEvent.WINDOW_CLOSING));
	}
	
	/**
	 * Führt den Bruteforce-Algorithmus aus.
	 */
	private void Bruteforce(){
		lastresult = visualizer.visualizeSolve(BruteforceSolver.class);
	}
	
	/**
	 * Führt den WHCA-Algorithmus aus.
	 */
	private void WHCA(){
		lastresult = visualizer.visualizeSolve(WHCASolver.class);
	}
	
	/**
	 * Führt den an Bubblesort angelehnten Algorithmus aus.
	 */
	private void Bubble(){
		lastresult = visualizer.visualizeSolve(BubbleSolver.class);
	}
	
	/**
	 * Führt den Algorithmus, der die Pakete nach ihrer globalen Position sortiert aus.
	 */
	private void Global(){
		lastresult = visualizer.visualizeSolve(GlobalSolver.class);
	}
}
