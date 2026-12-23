package base.save;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import base.Game;
import entities.Player;
import tempo.Tempo;
import tempo.Tempo.UnidadeTempo;

public class Save extends GameSaveManager {

	private static final UnidadeTempo TODOS = null;

	public static void initializeSavesForSlot() {
		ensureSaveDirectoryExists();
		try {
			saveCheckpoint("_User");
			saveCheckpoint("_AutoSaveEvery6Minutes");
			saveCheckpoint("_LastBed");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static boolean saveTxt(String fileName) {
		File target = new File(fileName);
		File temp = new File(fileName + ".tmp");
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(temp))) {
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			sdf.setTimeZone(TimeZone.getTimeZone("America/Sao_Paulo"));
			String currentTime = sdf.format(new Date());

			Tempo currentGameTime = Tempo.getNow();
			String currentGameTimeString = Tempo.getNowToString("TODOS", Tempo.timeElapsedSeconds);

			writer.write("Data/Hora Atual: " + currentTime);
			writer.newLine();
			writer.write("Tempo Total de Jogo em TimeElapsedSeconds: " + Tempo.timeElapsedSeconds);
			writer.newLine();
			writer.write("Tempo Total de Jogo: " + currentGameTime);
			writer.newLine();
			writer.write("Tempo Total de Jogo: " + currentGameTimeString);
			writer.newLine();
			writer.write("Mundo: " + Game.ILHA);
			writer.newLine();
			writer.write("Personagem: " + (Game.playerName == null ? "Sobrevivente" : Game.playerName));
			writer.newLine();
		} catch (IOException e) {
			e.printStackTrace();
			temp.delete();
			return false;
		}
		return replaceFile(temp, target);
	}

	public static boolean saveDat(String fileName) {
		File target = new File(fileName);
		File temp = new File(fileName + ".tmp");
		// Grava primeiro em um arquivo temporario: se algo falhar no meio,
		// o save anterior continua inteiro.
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(temp))) {
			oos.writeObject(Game.player);
		} catch (IOException | RuntimeException e) {
			e.printStackTrace();
			temp.delete();
			return false;
		}
		return replaceFile(temp, target);
	}

	private static boolean replaceFile(File temp, File target) {
		try {
			Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
			return true;
		} catch (IOException e) {
			e.printStackTrace();
			temp.delete();
			return false;
		}
	}

	public static boolean saveCheckpoint(String checkpointType) {
		if (slot < 1 || slot > slotPlayer || Game.player == null) return false;
		ensureSaveDirectoryExists();
		// O .dat vai primeiro: o .txt so e atualizado se o estado do jogador foi gravado.
		if (!saveDat(getFileName(checkpointType, ".dat"))) return false;
		if (!entities.WorldState.save(new File(getFileName(checkpointType, ".world")))) return false;
		return saveTxt(getFileName(checkpointType, ".txt"));
	}

	public static void saveHorarios() {
		String fileName = SAVE_DIRECTORY + "save_slot_" + slot + "_horario.txt";
		try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			writer.println("user:" + userHorario);
			writer.println("autosave:" + autoSaveHorario);
			writer.println("lastbed:" + lastBedHorario);
			writer.println("lastAccessDate:" + sdf.format(new Date())); // Salva a data atual
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void addSaveName(String saveName) {
		File file = new File(SAVE_DIRECTORY + "save_slot_" + slot + "_name.txt");
		try {
			BufferedWriter writer = new BufferedWriter(new FileWriter(file));
			String encodedSaveName = encodeString(saveName);
			writer.write(encodedSaveName);
			System.out.println("Save name created at: " + SAVE_DIRECTORY + "save_slot_" + slot + "_name");
			writer.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static boolean updateSaveUser() {
		return saveCheckpoint("_User");
	}

	public static boolean updateSaveLastBed() {
		return saveCheckpoint("_LastBed");
	}

	public static boolean updateSaveAutoSaveEvery6Minutes() {
		return saveCheckpoint("_AutoSaveEvery6Minutes");
	}
}
