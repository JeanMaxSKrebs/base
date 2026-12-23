package entities;

import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import base.Game;
import entities.arvores.Arvore;
import entities.itens.Item;
import entities.itens.Key;
import entities.itens.SpecialKey;
import entities.itens.comidas.Comida;
import entities.itens.comidas.frutas.Fruta;
import entities.itens.utensilios.Fogueira;
import entities.itens.utensilios.BagPacks.BagPack;
import world.Tile;
import world.Tiledoor;
import world.Tilefloor;
import world.World;

/**
 * Grava e restaura o estado do mundo de um ponto de salvamento:
 * zumbis, arvores, frutas, itens no chao, portas ainda fechadas,
 * sobreviventes e animais. Fica no arquivo ".world" ao lado do ".dat".
 */
public final class WorldState {

	private static final int MAGIC = 0x5A575331; // "ZWS1"
	private static final int MAX_ENTITIES = 100_000;

	private WorldState() {
	}

	// ------------------------------------------------------------------ gravar

	public static boolean save(File target) {
		if (World.tiles == null) return false;
		File temp = new File(target.getPath() + ".tmp");
		try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(temp)))) {
			out.writeInt(MAGIC);
			out.writeUTF(Game.ILHA);
			out.writeInt(World.WIDTH);
			out.writeInt(World.HEIGHT);

			// Portas que ainda estao fechadas (as abertas viram piso).
			List<Integer> doors = new ArrayList<>();
			for (int i = 0; i < World.tiles.length; i++) {
				if (World.tiles[i] instanceof Tiledoor) doors.add(i);
			}
			out.writeInt(doors.size());
			for (int index : doors) out.writeInt(index);

			out.writeInt(Game.enemies.size());
			for (Enemy enemy : Game.enemies) {
				writeEntity(out, enemy);
				out.writeInt(enemy.life);
			}
			writeEntities(out, Game.arvores);
			writeEntities(out, Game.itens);
			writeEntities(out, Game.comidas);
			writeEntities(out, Game.frutas);

			out.writeInt(Game.npcs.size());
			for (NPC npc : Game.npcs) {
				out.writeInt(npc.getCatalogId());
				out.writeDouble(npc.x);
				out.writeDouble(npc.y);
				out.writeBoolean(npc.isMissaoAceita());
			}
			out.writeInt(Game.animals.size());
			for (Animal animal : Game.animals) {
				out.writeUTF(animal.getEspecie());
				out.writeDouble(animal.x);
				out.writeDouble(animal.y);
			}
		} catch (IOException | RuntimeException e) {
			e.printStackTrace();
			temp.delete();
			return false;
		}
		try {
			Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
			return true;
		} catch (IOException e) {
			e.printStackTrace();
			temp.delete();
			return false;
		}
	}

	private static void writeEntities(DataOutputStream out, List<? extends Entity> list) throws IOException {
		out.writeInt(list.size());
		for (Entity entity : list) writeEntity(out, entity);
	}

	private static void writeEntity(DataOutputStream out, Entity e) throws IOException {
		out.writeUTF(e.getClass().getName());
		out.writeDouble(e.x);
		out.writeDouble(e.y);
		out.writeInt(e.width);
		out.writeInt(e.height);
		out.writeInt(e.maskx);
		out.writeInt(e.masky);
		out.writeInt(e.mwidth);
		out.writeInt(e.mheight);
	}

	// --------------------------------------------------------------- restaurar

	/**
	 * Substitui o mundo recem-gerado pelo mundo gravado. Deve ser chamado
	 * depois de World.restartGame(). Nada e alterado se o arquivo estiver
	 * incompleto ou pertencer a outro mapa.
	 */
	public static boolean load(File source) {
		if (!source.exists() || World.tiles == null) return false;

		Set<Integer> closedDoors = new HashSet<>();
		List<Enemy> enemies = new ArrayList<>();
		List<Arvore> arvores = new ArrayList<>();
		List<Item> itens = new ArrayList<>();
		List<Comida> comidas = new ArrayList<>();
		List<Fruta> frutas = new ArrayList<>();
		List<NPC> npcs = new ArrayList<>();
		List<Animal> animals = new ArrayList<>();

		try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(source)))) {
			if (in.readInt() != MAGIC) return false;
			String map = in.readUTF();
			int width = in.readInt();
			int height = in.readInt();
			if (!map.equals(Game.ILHA) || width != World.WIDTH || height != World.HEIGHT) return false;

			int doorCount = count(in);
			for (int i = 0; i < doorCount; i++) closedDoors.add(in.readInt());

			int enemyCount = count(in);
			for (int i = 0; i < enemyCount; i++) {
				Enemy enemy = readEntity(in, Enemy.class);
				int life = in.readInt();
				if (enemy != null) {
					enemy.life = life;
					enemies.add(enemy);
				}
			}
			// As arvores criam frutas ao nascer; essas frutas sao descartadas
			// logo abaixo, quando a lista gravada toma o lugar.
			readEntities(in, Arvore.class, arvores);
			readEntities(in, Item.class, itens);
			readEntities(in, Comida.class, comidas);
			readEntities(in, Fruta.class, frutas);

			int npcCount = count(in);
			for (int i = 0; i < npcCount; i++) {
				int catalogId = in.readInt();
				double x = in.readDouble();
				double y = in.readDouble();
				boolean accepted = in.readBoolean();
				if (catalogId < 0 || catalogId >= NPC.catalogSize()) continue;
				NPC npc = new NPC((int) x, (int) y, catalogId);
				npc.x = x;
				npc.y = y;
				npc.setMissaoAceita(accepted);
				npcs.add(npc);
			}
			int animalCount = count(in);
			for (int i = 0; i < animalCount; i++) {
				String especie = in.readUTF();
				double x = in.readDouble();
				double y = in.readDouble();
				Animal animal = new Animal((int) x, (int) y, especie);
				animal.x = x;
				animal.y = y;
				animals.add(animal);
			}
		} catch (IOException | RuntimeException e) {
			e.printStackTrace();
			return false;
		}

		// Leitura completa: so agora o mundo e trocado.
		for (int i = 0; i < World.tiles.length; i++) {
			Tile tile = World.tiles[i];
			if (tile instanceof Tiledoor && !closedDoors.contains(i)) {
				World.tiles[i] = new Tilefloor(tile.getX(), tile.getY(), World.TILE_SIZE, World.TILE_SIZE,
						Tile.TILE_FLOOR);
				final int doorX = tile.getX(), doorY = tile.getY();
				Game.tiledoors.removeIf(door -> door.getX() == doorX && door.getY() == doorY);
			}
		}
		Game.enemies = enemies;
		Game.arvores = arvores;
		Game.itens = itens;
		Game.comidas = comidas;
		Game.frutas = frutas;
		Game.npcs = npcs;
		Game.animals = animals;
		return true;
	}

	private static int count(DataInputStream in) throws IOException {
		int value = in.readInt();
		if (value < 0 || value > MAX_ENTITIES) throw new IOException("Contagem invalida no save do mundo: " + value);
		return value;
	}

	private static <T extends Entity> void readEntities(DataInputStream in, Class<T> base, List<T> target)
			throws IOException {
		int total = count(in);
		for (int i = 0; i < total; i++) {
			T entity = readEntity(in, base);
			if (entity != null) target.add(entity);
		}
	}

	/** Le um registro e recria a entidade pelo mesmo construtor usado pelo mapa. */
	private static <T extends Entity> T readEntity(DataInputStream in, Class<T> base) throws IOException {
		String className = in.readUTF();
		double x = in.readDouble();
		double y = in.readDouble();
		int width = in.readInt();
		int height = in.readInt();
		int maskx = in.readInt();
		int masky = in.readInt();
		int mwidth = in.readInt();
		int mheight = in.readInt();
		try {
			Class<?> type = Class.forName(className);
			if (!base.isAssignableFrom(type)) return null;
			Constructor<?> constructor = type.getConstructor(int.class, int.class, int.class, int.class,
					BufferedImage.class);
			T entity = base.cast(constructor.newInstance((int) x, (int) y, width, height, spriteFor(type)));
			entity.x = x;
			entity.y = y;
			entity.width = width;
			entity.height = height;
			entity.setMask(maskx, masky, mwidth, mheight);
			return entity;
		} catch (ReflectiveOperationException | RuntimeException e) {
			// Tipo desconhecido (por exemplo, de uma versao mais nova do jogo): ignora so este registro.
			System.out.println("Nao foi possivel restaurar " + className + ": " + e);
			return null;
		}
	}

	private static BufferedImage spriteFor(Class<?> type) {
		if (Enemy.class.isAssignableFrom(type)) return Entity.ENEMY_EN;
		if (type == Key.class) return Item.KEY_EN;
		if (type == SpecialKey.class) return Item.SPECIALKEY_EN;
		if (type == BagPack.class) return BagPack.BAGPACK_EN;
		if (type == Fogueira.class) return Entity.FOGUEIRA_IT;
		return null; // arvores e frutas montam os proprios sprites
	}
}
