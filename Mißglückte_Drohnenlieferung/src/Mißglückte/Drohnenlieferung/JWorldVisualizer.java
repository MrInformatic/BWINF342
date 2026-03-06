package Mißglückte.Drohnenlieferung;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map.Entry;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Visualisiert die Welt und den Lösungsprozess.
 * 
 * @author philipp
 *
 */
public class JWorldVisualizer extends JPanel{
	/**
	 * Die zu visualisierende Welt.
	 */
	private World world;
	
	/**
	 * Die Distanz der einzelnen Pakete zu ihren Zielen angeordnet nach den Zielen der Pakete.
	 */
	private double[][] distances;
	
	/**
	 * Die Position, an denen die Pakete gezeichnet werden angeordnet nach den Zielen der Pakete.
	 */
	private Point[][] drawPosition;
	
	/**
	 * Erstellt eine Instanz der Klasse.
	 * 
	 * @param b Ob DoobleBuffering verwendet werden soll.
	 * @param world Die zu visualisierende Welt.
	 */
	public JWorldVisualizer(boolean b,World world){
		super(b);
		this.world = world;
		update();
	}
	
	/**
	 * Visualisiert den Lösungsprozess.
	 * 
	 * @param solverclass Der zur Lösung zu verwendende Algorithmus.
	 * @return Die Bewegung der Pakete angeordnet nacht der jeweiligen Position
	 * 		des Paketes im Lösungsprozess.
	 */
	public int[][][] visualizeSolve(Class solverclass){
		if(world != null){
			Entry<int[][][],int[][][]> result = world.solve(solverclass);
			int[][][] movediagpackage = result.getValue();
			new Timer(20,new ActionListener() {
				public int i=-50;
				public int l;
				
				@Override
				public void actionPerformed(ActionEvent e) {
					i++;
					l = (int)Math.ceil(i/50f);
					IntStream.range(0,world.getSizeX())
							.forEach(x -> IntStream.range(0,world.getSizeY())
									.forEach(y -> move(drawPosition[x][y],movediagpackage[l][x][y],1)));
					if(i%50==0){
							IntStream.range(0,world.getSizeX())
									.forEach(x -> IntStream.range(0,world.getSizeY())
											.forEach(y -> world.getPackage(x,y).move(movediagpackage[l][x][y])));
							update();
					}
					if(i>=(movediagpackage.length-1)*50){
						((Timer)e.getSource()).stop();
					}
					repaint();
				}
			}).start();
			return result.getKey();
		}
		return null;
	}
	
	/**
	 * Visualisiert den Lösungsprozess.
	 * 
	 * @param movediagpackage Die Bewegung der Pakete angeordnet nach den Zielen der Pakete.
	 */
	public void visualizeSolve(int[][][] movediagpackage){
		new Timer(20,new ActionListener() {
			public int i=-50;
			public int l;
			
			@Override
			public void actionPerformed(ActionEvent e) {
				i++;
				l = (int)Math.ceil(i/50f);
				IntStream.range(0,world.getSizeX())
						.forEach(x -> IntStream.range(0,world.getSizeY())
								.forEach(y -> move(drawPosition[x][y],movediagpackage[l][x][y],1)));
				if(i%50==0){
						IntStream.range(0,world.getSizeX())
								.forEach(x -> IntStream.range(0,world.getSizeY())
										.forEach(y -> world.getPackage(x,y).move(movediagpackage[l][x][y])));
						update();
				}
				if(i>=(movediagpackage.length-1)*50){
					((Timer)e.getSource()).stop();
				}
				repaint();
			}
		}).start();
	}
	
	/**
	 * Aktualisiert den Zeichner.
	 */
	public void update(){
		if(world!=null){
			distances = world.getPackageDistances();
			double max = Stream.of(distances)
					.flatMapToDouble(DoubleStream::of)
					.parallel()
					.max().getAsDouble();
			if(max==0){
				IntStream.range(0,distances.length).parallel()
						.forEach(x -> IntStream.range(0,distances[x].length)
								.forEach(y -> distances[x][y] = 1));
			}else{
				IntStream.range(0,distances.length).parallel()
						.forEach(x -> IntStream.range(0,distances[x].length)
								.forEach(y -> distances[x][y] = Math.pow(1-distances[x][y]/max,1.5f)));
			}
			drawPosition = Stream.of(world.getPackages()).parallel()
					.map(x -> Stream.of(x)
							.map(y -> new Point(y.pos.x*50,y.pos.y*50))
							.toArray(Point[]::new))
					.toArray(Point[][]::new);
		}
	}
	
	/**
	 * Zeichnet die zu visualisierende Welt.
	 */
	@Override
	public void paint(Graphics g){
		super.paint(g);
		if(world!=null){
			Graphics2D g2d = (Graphics2D)g;
			IntStream.range(0,world.getSizeX())
					.forEach(x -> IntStream.range(0,world.getSizeY())
							.forEach(y -> {
								g2d.setColor(new Color((int)Math.round((distances[x][y]<=0.5f ? 1f : (1f-distances[x][y])*2f)*255f)
										,(int)Math.round((distances[x][y]>=0.5f ? 1f : (distances[x][y])*2f)*255f)
										,0));
								g2d.fillRect(drawPosition[x][y].x+1,drawPosition[x][y].y+1,49,49);
							}));
			g2d.setColor(new Color(0,0,0));
			IntStream.range(0,world.getSizeX()).parallel()
					.forEach(x -> IntStream.range(0,world.getSizeY())
							.forEach(y -> {
								g2d.drawRect(drawPosition[x][y].x,drawPosition[x][y].y,50,50);
								g2d.drawString(world.getPackage(x,y).toString(),drawPosition[x][y].x+1,drawPosition[x][y].y+11);
							}));
		}
	}
	
	/**
	 * Setzt die zu visualisierende Welt.
	 * @param world Die zu visualisierende Welt.
	 */
	public void setWorld(World world){
		this.world = world;
		update();
	}
	
	/**
	 * Bewegt eine Position definiert weit in eine Richtung.
	 * @param pos Die Position.
	 * @param direction Die Richtung.
	 * @param speed Die Weite.
	 */
	private static void move(Point pos,int direction,int speed){
		switch(direction){
		case Package.UP:
			pos.y-=speed;
			break;
		case Package.Down:
			pos.y+=speed;
			break;
		case Package.Left:
			pos.x-=speed;
			break;
		case Package.Right:
			pos.x+=speed;
			break;
		}
	}
	
	/**
	 * Bewegt eine Position definiert weit in eine Richtung zurück.
	 * @param pos Die Position.
	 * @param direction Die Richtung.
	 * @param speed Die Weite.
	 */
	private static void moveback(Point pos,int direction,int speed){
		switch(direction){
		case Package.UP:
			pos.y+=speed;
			break;
		case Package.Down:
			pos.y-=speed;
			break;
		case Package.Left:
			pos.x+=speed;
			break;
		case Package.Right:
			pos.x-=speed;
			break;
		}
	}
}
