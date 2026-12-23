package menu;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import base.Game;
import base.save.GameSaveManager;
import base.save.Save;

public class MenuSalvar extends Menu {

	private boolean confirmOverwrite;
	private int selectedSlot = 1;

	public static final Option[] options = {
		new Option("Save 1", "Save 1"),
		new Option("Save 2", "Save 2"),
		new Option("Save 3", "Save 3"),
		new Option("Voltar", "Back")
	};

	public MenuSalvar() { super(options); }

	public void tick() {
		if (confirmOverwrite) {
			if (up || down) {
				up = false; down = false;
				currentOption = 1 - currentOption;
			}
			if (!enter) return;
			enter = false;
			if (currentOption == 0) startNewSave(selectedSlot);
			else {
				confirmOverwrite = false;
				currentOption = selectedSlot - 1;
			}
			return;
		}
		if (up) { up = false; currentOption = (currentOption + options.length - 1) % options.length; }
		if (down) { down = false; currentOption = (currentOption + 1) % options.length; }
		if (!enter) return;
		enter = false;

		if (currentOption == 3) {
			currentOption = 0;
			Game.gameState = "MENUPRINCIPAL";
			Game.gameState2 = "MENUPRINCIPAL";
			return;
		}

		selectedSlot = currentOption + 1;
		GameSaveManager.setSlot(selectedSlot);
		if ("CARREGAR".equals(Game.gameState2)) {
			if (!GameSaveManager.slotHasAnySave(selectedSlot)) return;
			GameSaveManager.checkAndInitializeSaveLoads();
			Game.menuCarregar = new MenuCarregar();
			Game.gameState = "CARREGAR";
			return;
		}

		if (GameSaveManager.slotHasAnySave(selectedSlot)) {
			confirmOverwrite = true;
			currentOption = 0;
		} else {
			startNewSave(selectedSlot);
		}
	}

	/**
	 * Inicia o Novo Jogo no primeiro save vazio, sem abrir a tela
	 * intermediaria de confirmacao. Cada slot continua tendo seus
	 * tres pontos de salvamento (manual, automatico e ultimo descanso).
	 */
	public void startNewGameInFirstAvailableSlot() {
		GameSaveManager.checkAndInitializeSaveNames();
		int freeSlot = 0;
		for (int i = 1; i <= 3; i++) {
			if (!GameSaveManager.slotHasAnySave(i)) {
				freeSlot = i;
				break;
			}
		}
		if (freeSlot == 0) {
			// Todos os slots estao ocupados: nao sobrescrever sem escolha.
			Game.gameState2 = "MENUPRINCIPAL";
			Game.gameState = "SALVAR";
			return;
		}
		startNewSave(freeSlot);
	}

	private void startNewSave(int slot) {
		GameSaveManager.setSlot(slot);
		if (Game.player == null) {
			Game.gameState = "MENUPRINCIPAL";
			return;
		}
		if (Game.pendingCharacterProfile != null)
			Game.player.setCharacterProfile(Game.pendingCharacterProfile);
		GameSaveManager.saveNames[slot - 1] = Game.playerName;
		tempo.Tempo.timeElapsedSeconds = 0;
		GameSaveManager.resetAutoSaveTimer();
		Save.initializeSavesForSlot();
		Save.addSaveName(Game.playerName);
		Game.gameState2 = "MENUPRINCIPAL";
		Game.previousGameState = "NORMAL";
		Game.gameState = "NORMAL";
		currentOption = 0;
		confirmOverwrite = false;
	}

	public void render(Graphics g) {
		int w = Game.getWIDTH(), h = Game.getHEIGHT();
		g.setColor(new Color(8, 13, 19)); g.fillRect(0, 0, w, h);
		g.setColor(new Color(28, 39, 48)); g.fillRoundRect(70, 35, w - 140, h - 70, 14, 14);
		g.setColor(new Color(255, 205, 91));
		g.setFont(new Font("Monospaced", Font.BOLD, 30));
		g.drawString(confirmOverwrite ? "SUBSTITUIR SAVE?" : ("CARREGAR".equals(Game.gameState2) ? "ESCOLHER SAVE" : "NOVO JOGO - ESCOLHA UM SAVE"), 115, 95);
		g.setColor(new Color(170, 190, 202)); g.setFont(new Font("Monospaced", Font.PLAIN, 15));
		g.drawString("3 arquivos independentes. Cada um possui 3 pontos de salvamento.", 118, 128);

		if (confirmOverwrite) {
			g.setColor(Color.WHITE); g.setFont(new Font("Monospaced", Font.BOLD, 21));
			g.drawString("O SAVE " + selectedSlot + " JA EXISTE.", 330, 220);
			g.drawString("Deseja apagar o progresso anterior e comecar de novo?", 145, 270);
			drawChoice(g, "SIM, SUBSTITUIR", 280, 365, currentOption == 0);
			drawChoice(g, "NAO, VOLTAR", 620, 365, currentOption == 1);
			g.setColor(new Color(170,190,202)); g.setFont(new Font("Monospaced", Font.PLAIN, 14));
			g.drawString("A/D ou SETAS para escolher  |  ENTER confirmar", 300, 445);
			return;
		}

		for (int i=0;i<3;i++) {
			int y=165+i*92;
			boolean active=currentOption==i;
			g.setColor(active?new Color(70,88,99):new Color(16,25,33));
			g.fillRoundRect(145,y,830,72,8,8);
			g.setColor(active?new Color(255,205,91):Color.WHITE);
			g.setFont(new Font("Monospaced",Font.BOLD,21));
			String name=GameSaveManager.saveNames[i];
			g.drawString((active?"> ":"  ")+"SAVE "+(i+1)+(name==null?"":"  -  "+name),175,y+30);
			g.setFont(new Font("Monospaced",Font.PLAIN,13));
			g.setColor(new Color(170,190,202));
			g.drawString(GameSaveManager.slotHasAnySave(i+1)?"PROGRESSO ENCONTRADO":"SLOT VAZIO",178,y+53);
		}
		g.setColor(new Color(16,25,33)); g.fillRoundRect(810,475,165,42,6,6);
		g.setColor(Color.WHITE); g.setFont(new Font("Monospaced",Font.BOLD,15)); g.drawString("VOLTAR",850,502);
		if(currentOption==3) { g.setColor(new Color(255,205,91)); g.drawRect(808,473,168,45); }
		g.setColor(new Color(170,190,202)); g.setFont(new Font("Monospaced",Font.PLAIN,13));
		g.drawString("W/S ou SETAS: selecionar  |  ENTER: confirmar",145,505);
	}

	private void drawChoice(Graphics g,String label,int x,int y,boolean active) {
		g.setColor(active?new Color(140,220,160):new Color(90,105,115));
		g.fillRoundRect(x,y,220,58,7,7);
		g.setColor(new Color(8,13,19)); g.setFont(new Font("Monospaced",Font.BOLD,15));
		g.drawString(label,x+18,y+35);
	}
}
