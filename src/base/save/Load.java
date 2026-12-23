package base.save;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;

import base.Game;
import entities.Player;
import tempo.Tempo;
import world.World;

public class Load extends GameSaveManager {

	private static ObjectInputStream ois;

	public static boolean loadCheckpoint(int currentOption) {
		if (!checkpointExists(currentOption)) return false;
		String fileName = getFileName(String.valueOf(currentOption), ".txt");
		String savedWorld = null;
		String savedPlayerName = null;
		long savedTime = 0L;

		try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.startsWith(lineSearch)) {
					savedTime = Long.parseLong(line.substring(lineSearch.length()).trim());
				} else if (line.startsWith("Mundo: ")) {
					savedWorld = line.substring("Mundo: ".length()).trim();
				} else if (line.startsWith("Personagem: ")) {
					savedPlayerName = line.substring("Personagem: ".length()).trim();
				}
			}
		} catch (IOException | NumberFormatException e) {
			e.printStackTrace();
			return false;
		}

		// Saves antigos não possuem metadados de mundo; nesses casos preservamos o mapa atual.
		if (savedWorld != null && !savedWorld.isEmpty()) {
			Game.ILHA = savedWorld;
			World.restartGame("/" + Game.ILHA + ".png");
		}
		if (savedPlayerName != null && !savedPlayerName.isEmpty()) Game.playerName = savedPlayerName;

		// Saves antigos nao tem o arquivo do mundo; nesses casos o mundo e sorteado de novo.
		entities.WorldState.load(new File(getFileName(String.valueOf(currentOption), ".world")));

		String datFile = getFileName(String.valueOf(currentOption), ".dat");
		if (!loadPlayerFromDat(datFile)) return false;
		Tempo.timeElapsedSeconds = savedTime;
		resetAutoSaveTimer();
		return true;
	}

	public static boolean loadPlayerFromDat(String fileName) {
		try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(fileName))) {
			Player playerFromDat = (Player) input.readObject();
			if (playerFromDat == null) return false;
			updatePlayerStateFromDat(playerFromDat);
			return true;
		} catch (IOException | ClassNotFoundException | ClassCastException e) {
			e.printStackTrace();
			return false;
		}
	}

	private static void updatePlayerStateFromDat(Player playerFromDat) {
		Game.player.setInstance(playerFromDat);
		Game.player.updateFrom();
	}
}
