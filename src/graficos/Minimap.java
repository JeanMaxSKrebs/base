package graficos;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import base.Game;
import entities.Enemy;
import entities.Entity;
import entities.NPC;
import entities.itens.Item;
import world.Camera;
import world.Tile;
import world.Tiledoor;
import world.Tilewall;
import world.World;

/**
 * Minimapa desenhado no canto inferior direito da tela.
 * Mostra paredes, portas, itens, sobreviventes, zumbis e o jogador.
 * A tecla M liga e desliga.
 */
public class Minimap {

	public static boolean visible = true;

	private static final int MAX_SIZE = 150;
	private static final int MARGIN = 12;
	private static final int BOTTOM_OFFSET = 84; // deixa livre a faixa de avisos
	private static final int REFRESH_TICKS = 30;

	private static final Color FLOOR = new Color(46, 58, 50);
	private static final Color WALL = new Color(150, 156, 148);
	private static final Color DOOR = new Color(196, 120, 52);
	private static final Color FRAME = new Color(12, 16, 18, 210);
	private static final Color BORDER = new Color(232, 183, 91);
	private static final Color PLAYER = new Color(90, 200, 255);
	private static final Color ENEMY = new Color(230, 60, 60);
	private static final Color NPC_COLOR = new Color(255, 220, 90);
	private static final Color ITEM = new Color(230, 110, 230);
	private static final Color VIEW = new Color(255, 255, 255, 110);

	private static BufferedImage cache;
	private static Tile[] cachedTiles;
	private static int ticksSinceRefresh;

	private Minimap() {
	}

	public static void render(Graphics g) {
		if (!visible || World.tiles == null || Game.player == null) return;
		int mapW = World.WIDTH;
		int mapH = World.HEIGHT;
		if (mapW <= 0 || mapH <= 0 || World.tiles.length < mapW * mapH) return;

		// As portas somem do mapa quando sao abertas, entao a imagem e refeita de tempos em tempos.
		ticksSinceRefresh++;
		if (cache == null || cachedTiles != World.tiles || cache.getWidth() != mapW || cache.getHeight() != mapH
				|| ticksSinceRefresh >= REFRESH_TICKS) {
			rebuild(mapW, mapH);
		}

		double scale = Math.min(MAX_SIZE / (double) mapW, MAX_SIZE / (double) mapH);
		int drawW = Math.max(1, (int) Math.round(mapW * scale));
		int drawH = Math.max(1, (int) Math.round(mapH * scale));
		int x0 = Game.getWIDTH() - drawW - MARGIN;
		int y0 = Game.getHEIGHT() - drawH - BOTTOM_OFFSET;

		g.setColor(FRAME);
		g.fillRect(x0 - 4, y0 - 18, drawW + 8, drawH + 22);
		g.setColor(BORDER);
		g.drawRect(x0 - 4, y0 - 18, drawW + 7, drawH + 21);
		g.setFont(new Font("Monospaced", Font.BOLD, 11));
		g.drawString("MAPA (M)", x0, y0 - 6);

		g.drawImage(cache, x0, y0, drawW, drawH, null);

		double pixelScale = scale / World.TILE_SIZE; // pixels do mundo -> pixels do minimapa

		for (int i = 0; i < Game.itens.size(); i++) {
			dot(g, Game.itens.get(i), x0, y0, pixelScale, ITEM, 3);
		}
		for (int i = 0; i < Game.npcs.size(); i++) {
			dot(g, Game.npcs.get(i), x0, y0, pixelScale, NPC_COLOR, 3);
		}
		for (int i = 0; i < Game.enemies.size(); i++) {
			dot(g, Game.enemies.get(i), x0, y0, pixelScale, ENEMY, 2);
		}

		// Retangulo da area visivel na tela.
		g.setColor(VIEW);
		g.drawRect(x0 + (int) (Camera.x * pixelScale), y0 + (int) (Camera.y * pixelScale),
				Math.max(2, (int) (Game.getWIDTH() * pixelScale)), Math.max(2, (int) (Game.getHEIGHT() * pixelScale)));

		dot(g, Game.player, x0, y0, pixelScale, PLAYER, 5);
	}

	private static void dot(Graphics g, Entity e, int x0, int y0, double pixelScale, Color color, int size) {
		if (e == null) return;
		int px = x0 + (int) ((e.getX() + e.getWidth() / 2.0) * pixelScale) - size / 2;
		int py = y0 + (int) ((e.getY() + e.getHeight() / 2.0) * pixelScale) - size / 2;
		g.setColor(color);
		g.fillRect(px, py, size, size);
	}

	private static void rebuild(int mapW, int mapH) {
		BufferedImage img = new BufferedImage(mapW, mapH, BufferedImage.TYPE_INT_RGB);
		Tile[] tiles = World.tiles;
		for (int yy = 0; yy < mapH; yy++) {
			for (int xx = 0; xx < mapW; xx++) {
				Tile tile = tiles[xx + yy * mapW];
				Color c = FLOOR;
				if (tile instanceof Tiledoor) c = DOOR;
				else if (tile instanceof Tilewall) c = WALL;
				img.setRGB(xx, yy, c.getRGB());
			}
		}
		cache = img;
		cachedTiles = tiles;
		ticksSinceRefresh = 0;
	}
}
