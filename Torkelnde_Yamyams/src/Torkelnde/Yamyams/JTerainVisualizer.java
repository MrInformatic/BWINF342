package Torkelnde.Yamyams;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.Buffer;
import java.util.stream.IntStream;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

/**
 * Ein Visualizer(Zeichner) für ein Terrain(Welt)
 * 
 * @author philipp
 *
 */
public class JTerainVisualizer extends JPanel{
	/**
	 * Der zu visualisierende Terrain(Welt)
	 */
	private Terrain terrain;
	
	/**
	 * Erstellt ein Visualizer für ein Terrain(Welt)
	 * 
	 * @param b Doublebuffering
	 * @param terrain Der Terain(Welt)
	 */
	public JTerainVisualizer(boolean b,Terrain terrain) {
		super(true);
		this.terrain = terrain;
	}

	/**
	 * Zeichnet das Terrain(Welt)
	 */
	@Override
	public void paint(Graphics g){
		super.paint(g);
		if(terrain!=null){
			Graphics2D g2d = (Graphics2D) g;
			g2d.setColor(new Color(0,0,0));
			IntStream.range(0,terrain.getSizeX()).parallel()
				.forEach(x -> IntStream.range(0,terrain.getSizeY())
						.forEach(y -> g2d.drawRect(x*20,y*20,20,20)));
			g2d.setColor(new Color(255,255,255));
			IntStream.range(0,terrain.getSizeX()).parallel()
				.forEach(x -> IntStream.range(0,terrain.getSizeY())
						.filter(y -> terrain.getField(x,y).walkable
								&&terrain.getField(x,y).meta==Field.NONE)
						.forEach(y -> g2d.fillRect(x*20+1,y*20+1,19,19)));
			g2d.setColor(new Color(64,64,64));
			IntStream.range(0,terrain.getSizeX()).parallel()
				.forEach(x -> IntStream.range(0,terrain.getSizeY())
						.filter(y -> !terrain.getField(x,y).walkable
								&&terrain.getField(x,y).meta==Field.NONE)
						.forEach(y -> g2d.fillRect(x*20+1,y*20+1,19,19)));
			g2d.setColor(new Color(0,255,255));
			IntStream.range(0,terrain.getSizeX()).parallel()
				.forEach(x -> IntStream.range(0,terrain.getSizeY())
						.filter(y -> terrain.getField(x,y).walkable
								&&terrain.getField(x,y).meta==Field.TARGET)
						.forEach(y -> g2d.fillRect(x*20+1,y*20+1,19,19)));
			g2d.setColor(new Color(128,255,128));
			IntStream.range(0,terrain.getSizeX()).parallel()
				.forEach(x -> IntStream.range(0,terrain.getSizeY())
						.filter(y -> terrain.getField(x,y).walkable
								&&terrain.getField(x,y).meta==Field.SAVE)
						.forEach(y -> g2d.fillRect(x*20+1,y*20+1,19,19)));
			g2d.setColor(new Color(255,128,128));
			IntStream.range(0,terrain.getSizeX()).parallel()
				.forEach(x -> IntStream.range(0,terrain.getSizeY())
						.filter(y -> terrain.getField(x,y).walkable
								&&terrain.getField(x,y).meta==Field.UNSAVE)
						.forEach(y -> g2d.fillRect(x*20+1,y*20+1,19,19)));
			IntStream.range(0,terrain.getSizeX())
				.forEach(x -> IntStream.range(0,terrain.getSizeY())
						.filter(y -> terrain.getField(x,y).walkable
								&&terrain.getField(x,y).meta==Field.PROBABLE)
						.peek(y -> g2d.setColor(new Color(Math.round((terrain.getField(x,y).data<=0.5f ? 1f : (1f-terrain.getField(x,y).data)*2f)*255f)
								,Math.round((terrain.getField(x,y).data>=0.5f ? 1f : (terrain.getField(x,y).data)*2f)*255f)
								,0)))
						.forEach(y -> g2d.fillRect(x*20+1,y*20+1,19,19)));
			g2d.setColor(new Color(0,0,0));
			IntStream.range(0,terrain.getSizeX()).parallel()
				.forEach(x -> IntStream.range(0,terrain.getSizeY())
						.filter(y -> terrain.getField(x,y).walkable
								&&terrain.getField(x,y).meta==Field.UNDEFINED)
						.peek(y -> g2d.drawLine(x*20,y*20,x*20+20,y*20+20))
						.forEach(y -> g2d.drawLine(x*20+20,y*20,x*20,y*20+20)));
		}
	}
	
	/**
	 * Generiert einen Screenshot und speichert ihn.
	 * @param file Die Stelle, an welcher der Screenshot gespeichert werden soll.
	 */
	public void saveImage(File file){
		try{
			ImageIO.write(getImage(),"JPEG",file);
		}catch(Exception e){}
	}
	
	/**
	 * Generiert einen Screenshot
	 * @return Der Screenshot
	 */
	public BufferedImage getImage(){
		BufferedImage image = new BufferedImage(terrain.getSizeX()*20,terrain.getSizeY()*20,BufferedImage.TYPE_INT_RGB);
		paint(image.getGraphics());
		return image;
	}
	
	/**
	 * Setzt das zu zeichnende Terrain(Welt)
	 * 
	 * @param terrain Das Terrain(Welt)
	 */
	public void setTerrain(Terrain terrain){
		this.terrain = terrain;
	}
}
