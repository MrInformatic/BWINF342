package Mißglückte.Drohnenlieferung;

import java.awt.Point;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.sound.midi.Synthesizer;
import javax.swing.text.html.parser.Entity;

/**
 * Löst das Problem mithilfe des WHCA-Algorithmus.
 * 
 * @author philipp
 *
 */
public class WHCASolver extends Solver{
	/**
	 * Objekt zur Erzeugung von Zufallszahlen.
	 */
	private static Random random = new Random();
	
	/**
	 * Die Pakete geordnet nach ihrer momentanen Distanz zum Ziel.
	 */
	private Package[] packages;
	/**
	 * Die Breite der zu analysierenden Welt.
	 */
	private int sizex;
	/**
	 * Die Höhe der zu analysierenden Welt.
	 */
	private int sizey;
	
	/**
	 * Initialisiert den WHCA-Algorithmus.
	 * @param packages Die Pakete angeordnet nach ihrer Zielposition.
	 * @param sizex Die Breite der zu analysierenden Welt.
	 * @param sizey Die Höhe der zu analysierenden Welt.
	 */
	public WHCASolver(Package[][] packages, int sizex, int sizey) {
		super(packages, sizex, sizey);
		this.sizex = sizex;
		this.sizey = sizey;
		this.packages = Stream.of(packages).flatMap(Stream::of)
				.toArray(Package[]::new);
	}

	/**
	 * Startet den WHCA-Algorithmus.
	 */
	@Override
	public Entry<int[][][], int[][][]> solve() {
		LinkedList<int[][]> reservationlist = new LinkedList<int[][]>();
		LinkedList<int[][]> movediagpackagelist = new LinkedList<int[][]>();
		while(!Stream.of(packages).allMatch(i -> i.target.equals(i.pos))){
			Entry<int[][],int[][]> result = plan();
			if(result==null){
				System.out.println("Faild");
				return null;
			}
			reservationlist.add(result.getKey());
			movediagpackagelist.add(result.getValue());
			if(reservationlist.size()==100){
				break;
			}
		}
		int[][][] reservation = reservationlist.stream().toArray(int[][][]::new);
		int[][][] movediaghouse = new int[reservationlist.size()][sizex][sizey];
		int[][][] movediagpackage = movediagpackagelist.stream().toArray(int[][][]::new);
		IntStream.iterate(movediagpackage.length-1,i -> i-1).limit(movediagpackage.length)
				.forEach(m ->  Stream.of(packages)
						.forEach(p -> {
							p.moveback(movediagpackage[m][p.target.x][p.target.y]);
							movediaghouse[m][p.pos.x][p.pos.y] = movediagpackage[m][p.target.x][p.target.y];
						}));
		return new SimpleEntry(movediaghouse,movediagpackage);
	}
	
	/**
	 * Führt einen Durchlauf des WHCA-Algorithmus durch.
	 * @return Das Ergebnis dieses Durchlaufes.
	 */
	public Entry<int[][],int[][]> plan(){
		packages = Stream.of(packages)
				.sorted((p1,p2) -> p2.getDistance()-p1.getDistance())
				.toArray(Package[]::new);
		int maxdistance = (int)Math.floor(packages[0].getDistance());
		int[][][] reservation = new int[maxdistance][sizex][sizey];
		IntStream.range(0,maxdistance).parallel()
				.forEach(l -> IntStream.range(0,sizex)
						.forEach(x -> IntStream.range(0,sizey)
								.forEach(y -> reservation[l][x][y] = -1)));
		int[][][] movediagpackage = new int[maxdistance][sizex][sizey];
		for(int i=0;i<packages.length;i++){
			if(!findPath(maxdistance,1,reservation,movediagpackage,packages[i])){
				if(i==packages.length-1){
					IntStream.range(0,i)
							.forEach(n -> packages[n].moveback(movediagpackage[0][packages[n].target.x][packages[n].target.y]));
					return null;
				}
				Package p = packages[i];
				packages[i] = packages[i+1];
				packages[i+1] = p;
				for(int n=i-1;n>=0;n--){
					packages[i].moveback(movediagpackage[0][packages[i].target.x][packages[i].target.y]);
				}
				IntStream.range(0,maxdistance).parallel()
					.forEach(l -> IntStream.range(0,sizex)
							.forEach(x -> IntStream.range(0,sizey)
									.peek(y -> movediagpackage[l][x][y] = 0)
									.forEach(y -> reservation[l][x][y] = -1)));
				i = 0;
			}
		}
		return new SimpleEntry(reservation[0],movediagpackage[0]);
	}
	
	/**
	 * Findet einen Weg für ein Paket unter Beachtung der anderen Pakete von der
	 * Länge W, wobei ein Paket nur K Schritte dieses Weges beschreitet.
	 * @param W Die Länge des geplanten Weges.
	 * @param K Die Anzahl an Schritten, die von diesem Weg gegangen werden.
	 * @param reservation Die Reservation-Table.
	 * @param movediagpackage Die Bewegung der Pakete angeordnet nach den Zielpositionen der Pakete.
	 * @param currentpackage Das Paket.
	 * @return Ob ein Weg gefunden werden konnte.
	 */
	public boolean findPath(int W,int K,int[][][] reservation,int[][][] movediagpackage,Package currentpackage){
		PriorityQueue<Node> openlist = new PriorityQueue<Node>((n1,n2) -> n1.getCost(currentpackage.target)-n2.getCost(currentpackage.target));
		HashMap<Node,LinkedList<Node>> graph = new HashMap();
		openlist.add(new Node(currentpackage.pos,-1));
		do{
			Node current = openlist.poll();
			if(current.getMove()==W-1){
				Node[] path = new Node[W+1];
				findPathHelper(graph,current,path,W,currentpackage.target);
				IntStream.range(0,path.length-1).parallel()
						.forEach(i -> {
							int dir = path[i].getDir(path[i+1]);
							reservation[i][path[i+1].getPosX()][path[i+1].getPosY()] = dir;
							movediagpackage[i][currentpackage.target.x][currentpackage.target.y] = dir;
						});
				IntStream.range(0,K)
						.forEach(i -> currentpackage.pos = path[i+1].getPos());
				return true;
			}
			IntStream.range(0,5)
					.mapToObj(i -> new Node(current,4-i,1))
					.filter(i -> {
						try{
							return reservation[i.getMove()][i.getPosX()][i.getPosY()]==-1;
						}catch(Exception e){
							return false;
						}
					}).forEach(i -> {
						if(!graph.containsKey(i)){
							graph.put(i,new LinkedList());
						}
						graph.get(i).add(current);
						openlist.add(i);
					});
		}while(!openlist.isEmpty());
		return false;
	}
	
	/**
	 * Verfolgt den Weg mit den geringsten Kosten durch einen Graphen vom Ziel zurück und gibt diesen zurück.
	 * @param graph Der Graph.
	 * @param current Der aktuelle Knoten.
	 * @param path Der Weg.
	 * @param n Der aktuelle Abschnitt des Weges.
	 * @param target Die Zielposition.
	 */
	public void findPathHelper(HashMap<Node,LinkedList<Node>> graph,Node current,Node[] path,int n,Point target){
		path[n] = current;
		try{
			LinkedList<Node> conected = graph.get(current);
			int max = conected.stream().mapToInt(i -> i.getCost(target)).max().getAsInt();
			Node[] nodes = conected.stream().filter(i -> i.getCost(target)==max).toArray(Node[]::new);
			findPathHelper(graph,nodes[random.nextInt(nodes.length)],path,n-1,target);
		}catch(Exception e){}
	}
	
	/**
	 * Ein Punkt in einem System mit zwei Raumachsen und einer Zeitachse.
	 * 
	 * @author philipp
	 *
	 */
	public class Node extends SimpleEntry<Point,Integer>{
		/**
		 * Erstellt einen Punkt.
		 * @param pos Die Position auf den Raumachsen.
		 * @param move Die Position auf der Zeitachse.
		 */
		public Node(Point pos,int move){
			super(pos,move);
		}
		
		/**
		 * Erstellt einen Punkt in Bezug auf einen anderen Punkt, der in einer Richtung verschoben wird.
		 * @param old Der andere Punkt.
		 * @param dir Die Richtung, auf der der Punkt auf den Raumachsen verschoben wird.
		 * @param movedir Die Richtung, auf der der Punkt auf der Zeitachse verschoben wird.
		 */
		public Node(Node old,int dir,int movedir){
			this(Package.getmoveed(old.getKey(),dir),old.getValue()+movedir);
		}
		
		/**
		 * Gibt die Verschiebung auf der Zeitachse zurück.
		 * @return Die Verschiebung auf der Zeitachse.
		 */
		public int getMove(){
			return getValue();
		}
		
		/**
		 * Gibt die Kosten, von diesen Punkt einen anderen Punkt zu erreichen, zurück.
		 * @param pos Der andere Punkt.
		 * @return Die Kosten.
		 */
		public int getCost(Point pos){
			return getValue()+(Math.abs(pos.x-this.getKey().x)+Math.abs(pos.y-this.getKey().y))*2;
		}
		
		/**
		 * Gibt die Verschiebung auf der X-Achse zurück.
		 * @return Die Verschiebung auf der X-Achse.
		 */
		public int getPosX(){
			return getKey().x;
		}
		
		/**
		 * Gibt die Verschiebung auf der Y-Achse zurück.
		 * @return Die Verschiebung auf der Y-Achse.
		 */
		public int getPosY(){
			return getKey().y;
		}
		
		/**
		 * Gibt die Position auf den Raumachsen zurück.
		 * @return Die Position auf den Raumachsen.
		 */
		public Point getPos(){
			return getKey();
		}
		/**
		 * Gibt die Richtung der Verschiebung auf den Raumachsen in Bezug auf einen anderen Punkt zurück.
		 * @param next Der andere Punkt.
		 * @return Die Richtung.
		 */
		public int getDir(Node next){
			if(next.getPos().equals(getPos())){
				return Package.None;
			}else if(next.getPosX()<getPosX()){
				return Package.Left;
			}else if(next.getPosX()>getPosX()){
				return Package.Right;
			}else if(next.getPosY()<getPosY()){
				return Package.UP;
			}else{
				return Package.Down;
			}
		}
	}
}
