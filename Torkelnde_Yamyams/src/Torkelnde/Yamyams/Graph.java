package Torkelnde.Yamyams;

import java.util.Arrays;
import java.util.BitSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Queue;
import java.util.Set;
import java.util.Stack;
import java.awt.Point;
import java.lang.reflect.Array;
import java.util.AbstractMap.SimpleEntry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.Stream.Builder;

/**
 * Ein gerichteter Graph mit einer beim Erstellen festgelegten Anzahl an Nodes(Knoten)
 * 
 * @author philipp
 *
 * @param <T> Typ, mit dem eine Node(Knoten) beschrieben wird.
 */
public class Graph<T> {
	/**
	 * Der Graph (Adjazenzliste)
	 */
	private int[][] graph;
	/**
	 * Der Graph mit umgedrehten Kanten (Adjazenzliste)
	 */
	private int[][] graphreversed;
	/**
	 * Einerseits die Gesamtheit der Nodes(Knoten) des Graphen, andererseits zum Umwandeln 
	 * der IDs der Nodes(Knoten) in Nodes(Knoten).
	 */
	private T[] nodetotype;
	/**
	 * Zum Umwandeln von Nodes(Knoten) in die dazugehörigen IDs.
	 */
	private Map<T,Integer> typetonode;
	
	/**
	 * Erstellt den Graphen
	 * 
	 * @param nodes Die Knoten des Graphen
	 */
	public Graph(T[] nodes){
		nodetotype = nodes;
		AtomicInteger ids = new AtomicInteger();
		typetonode = Stream.of(nodes).collect(Collectors.toMap(k -> k,v -> ids.getAndIncrement()));
	}
	
	/**
	 * Generiert die Kanten des Graphen
	 * 
	 * @param generate Eine Funktion, die als Parameter eine Node(Knoten) übergeben bekommt und
	 * 					die Nodes(Knoten), die mit ihm verbunden sind, zurückgibt. 
	 * @param reversed Gibt an, ob die Kanten des Graphen nach dem Generieren umgedreht werden 
	 * 					sollen. 
	 */
	public void generate(Function<T,Stream<T>> generate,boolean reversed){
		if(reversed){
			graphreversed = generateGraph(generate);
			graph = reverseGraph(graphreversed);
		}else{
			graph = generateGraph(generate);
			graphreversed = reverseGraph(graph);
		}
	}
	
	/**
	 * Generiert die Kanten eines Graphen
	 * 
	 * @param generate Eine Funktion, die als Parameter eine Node(Knoten) übergeben bekommt und
	 * 					die Nodes(Knoten), die mit ihm verbunden sind, zurückgibt.
	 * @return Den Graphen
	 */
	private int[][] generateGraph(Function<T,Stream<T>> generate){
			return Stream.of(nodetotype)
					.parallel()
					.map(generate)
					.map(i -> i
						.mapToInt(n -> typetonode.get(n))
						.toArray())
					.toArray(int[][]::new);
	}
	
	/**
	 * Dreht die Kanten eines Graphen um (ohne ihn zu verändern) und gibt den neuen 
	 * Graph zurück. 
	 * 
	 * @param othergraph Der Graph
	 * @return Der neue Graph (mit umgedrehten Kannten)
	 */
	private int[][] reverseGraph(int[][] othergraph){
		Builder<Integer>[] reversedgraph = new Builder[othergraph.length];
		for(int i=0;i<reversedgraph.length;i++){
			reversedgraph[i] = Stream.builder();
		}
		IntStream.range(0,othergraph.length)
			.parallel()
			.forEach(i -> IntStream.of(othergraph[i])
					.forEach(n -> reversedgraph[n].add(i)));
		return Stream.of(reversedgraph)
				.parallel()
				.map(i -> i.build()
						.mapToInt(n->n)
						.toArray())
				.toArray(int[][]::new);
	}
	
	/**
	 * Wandelt eine Liste von IDs von Nodes(Knoten) in Nodes(Knoten) um.
	 * 
	 * @param nodes Die Liste der IDs Der Konten
	 * @return Ein Stream der Knoten
	 */
	private Stream<T> nodestotype(int[] nodes){
		return IntStream.of(nodes).mapToObj(i -> nodetotype[i]);
	}
	
	/**
	 * Wandelt eine Liste von Nodes(Knoten) in einen Stream aus den dazugehörigen IDs der 
	 * Nodes(Knoten) um.
	 * 
	 * @param types Liste der Knoten
	 * @return Ein Stream mit IDs der Knoten
	 */
	private IntStream typetonodes(T[] types){
		return Stream.of(types).mapToInt(i -> typetonode.get(i));
	}
	
	/**
	 * Gibt einen Stream mit Nodes(Knoten), die nicht dierekt und nicht indierekt mit den übergebenen
	 * Nodes(Knoten) verbunden sind, zurück (Gegenteil von getConected). Zudem werden die "ignored"
	 * Nodes(Knoten) ausgeschlossen.  
	 * 
	 * @param nodes Die Startknoten, von denen aus die Suche beginnen soll.
	 * @param ignored Die Knoten, die ignoriert werden sollen.
	 * @param reversed Gibt an, ob die Kanten des Graphen bei der Betrachtung umgedreht werden
	 * 					sollen. 
	 * @return Ein Stream der nicht verbundenen Nodes(Knoten)
	 */
	public Stream<T> getNotConected(T[] nodes,T[] ignored,boolean reversed){
		BitSet result = getConectedRaw(typetonodes(nodes),reversed);
		result.flip(0,graph.length);
		Stream.of(ignored)
			.mapToInt(i -> typetonode.get(i))
			.forEach(i -> result.clear(i));
		return result.stream()
				.mapToObj(i -> nodetotype[i]);
	}
	
	/**
	 * Gibt ein Stream mit Nodes(Knoten), die nicht dierekt und nicht indierekt mit den übergebenen
	 * Nodes(Knoten) verbunden sind, zurück (Gegenteil von getConected).
	 * 
	 * @param nodes Die Startknoten, von denen aus die Suche beginnen soll.
	 * @param reversed Gibt an, ob die Kanten des Graphen bei der Betrachtung umgedreht werden
	 * 					sollen. 
	 * @return Ein Stream der nicht verbundenen Nodes(Knoten)
	 */
	public Stream<T> getNotConected(T[] nodes,boolean reversed){
		BitSet result = getConectedRaw(typetonodes(nodes),reversed);
		result.flip(0,graph.length);
		return result.stream()
				.mapToObj(i -> nodetotype[i]);
	}
	
	/**
	 * Gibt ein Stream mit Nodes(Knoten), die dierekt oder indierekt mit den übergebenen
	 * Nodes(Knoten) verbunden sind, zurück.
	 * 
	 * @param nodes Die Startknoten, von denen aus die Suche beginnen soll.
	 * @param reversed Gibt an, ob die Kanten des Graphen bei der Betrachtung umgedreht werden
	 * 					sollen.
	 * @return Ein Stream der verbundenen Nodes(Knoten)
	 */
	public Stream<T> getConected(T[] nodes,boolean reversed){
		return getConectedRaw(typetonodes(nodes),reversed).stream()
				.mapToObj(i -> nodetotype[i]);
	}
	
	/**
	 * Gibt ein BitSet, welches angibt, ob eine Node(Knoten) dierekt oder indierekt mit den übergebenen
	 * Nodes(Knoten) verbunden ist, zurück.
	 * 
	 * @param nodes Die Startknoten, von denen aus die Suche beginnen soll.
	 * @param reversed Gibt an, ob die Kanten des Graphen bei der Betrachtung umgedreht werden
	 * 					sollen.
	 * @return Das Bitset
	 */
	private BitSet getConectedRaw(IntStream nodes,boolean reversed){
		BitSet result = new BitSet(nodetotype.length);
		nodes.parallel().forEach(node -> investGraph(node,result,reversed));		
		return result;
	}
	
	/**
	 * Rekursive Hilfsfunktion zum Ermitteln der dierekt und indierekt verbundenen Nodes(Knoten).
	 * Wenn die übergebene Node(Knoten) noch nicht im BitSet markiert ist, wird diese
	 * hinzugefügt und die Funktion für die verbundenen Nodes(Knoten) reinkarniert.
	 * 
	 * @param node Die als nächstes zu infizierende Node(Knoten)
	 * @param invested Die schon infizierten Nodes(Knoten)
	 * @param reversed Gibt an, ob die Kanten des Graphen bei der Betrachtung umgedreht werden
	 * 					sollen.
	 */
	private void investGraph(int node,BitSet invested,boolean reversed){
		if(!invested.get(node)){
			invested.set(node);
			if(reversed){
				IntStream.of(graphreversed[node])
					.parallel()
						.forEach(conected -> investGraph(conected,invested,reversed));
			}else{
				IntStream.of(graph[node])
				.parallel()
					.forEach(conected -> investGraph(conected,invested,reversed));
			}
		}
	}
	
	/**
	 * Gibt die Nodes(Knoten) mit den dazugehörigen Warscheinlichkeiten, auf ein Zielknoten 
	 * zu gelangen, zurück.
	 * 
	 * @param fullprobability Felder, von denen die Wahrscheinlichkeit auf ein Zielfeld zu gelangen, 100% ist.
	 * @param noprobability Felder, von denen die Wahrscheinlichkeit auf ein Zielfeld zu gelangen, 0% ist.
	 * @param reversed Gibt an, ob die Kanten des Graphen bei der Betrachtung umgedreht werden
	 * 					sollen.
	 * @return Die Nodes(Knoten) mit den dazugehörigen Wahrscheinlichkeiten
	 */
	public Entry<T,Float>[] getProbability(T[] fullprobability,T[] noprobability,boolean reversed){
		float[] probability = new float[nodetotype.length];
		Arrays.fill(probability,-1);
		Stream.of(fullprobability).parallel()
			.forEach(i -> probability[typetonode.get(i)] = 1);
		Stream.of(noprobability).parallel()
			.forEach(i -> probability[typetonode.get(i)] = 0);
		if(reversed){
			getProbability(probability,graphreversed,graph
					,fullprobability.length+noprobability.length);
			
		}else{
			getProbability(probability,graphreversed,graph
					,fullprobability.length+noprobability.length);
		}
		return IntStream.range(0,nodetotype.length).parallel()
						.mapToObj(i -> new SimpleEntry<T,Float>(nodetotype[i],probability[i]))
						.toArray(Entry[]::new);
	}
	
	/**
	 * Rekursive Hilfsfunktion zum Ermitteln der Wahrscheinlichkeiten von einer Node(Knoten) auf 
	 * ein Zielknoten zu gelangen. 
	 * 
	 * @param probability Die Wahrscheinlichkeiten von einem Feld auf ein Zielfeld
	 * 						zu gelangen.
	 * @param thegraph Der zu analysierende Graph
	 * @param thegraphreversed Der zu analysierende Graph mit umgedrehten Kanten
	 * @param oldsize Die Anzahl an definierbaren Feldern aus dem vorherigen 
	 * 					Rekursionsschritt.
	 */
	private void getProbability(float[] probability,int[][] thegraph,int[][] thegraphreversed,int oldsize){
		AtomicInteger newsize = new AtomicInteger();
		if(true){
			int[] definable = new int[thegraph.length];
			float[] newprobability= new float[thegraph.length];
			IntStream.range(0,thegraph.length).parallel()
				.filter(i -> probability[i]>=0)
				.forEach(i -> IntStream.of(thegraph[i])
						.forEach(n -> {
								definable[n]++;
								newprobability[n]+=probability[i];
						}));
			IntStream.range(0,thegraph.length).parallel()
				.filter(i -> definable[i]>=thegraphreversed[i].length)
				.peek(i -> newsize.incrementAndGet())
				.filter(i -> thegraphreversed[i].length>0)
				.forEach(i -> probability[i] = newprobability[i]/(float)thegraphreversed[i].length);
		}
		if(newsize.get()!=oldsize){
			getProbability(probability,thegraph,thegraphreversed,newsize.get());
		}
	}
}
