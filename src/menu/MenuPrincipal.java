package menu;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Iterator;

import base.Game;
import base.save.GameSaveManager;
import entities.Player;
import menu.CharacterSelection;
import world.World;

public class MenuPrincipal extends Menu {

	public static final Option[] options = { new Option("Novo Jogo", "New Game"), new Option("Carregar", "Load Game"),
			new Option("Opções", "Options"), new Option("Sair do Jogo", "Exit Game") };

	public MenuPrincipal() {
		super(options);
	}

	public static boolean saveExists = false;

	public void tick() {

		if (up) {
			up = false;
			currentOption--;

			if (currentOption < 0) {
				currentOption = maxOption;
			}
		}

		if (down) {
			down = false;
			currentOption++;

			if (currentOption > maxOption) {
				currentOption = 0;
			}
		}
		if (enter) {
			enter = false;

			if (options[currentOption].getNomePortugues() == "Novo Jogo") {
				GameSaveManager.checkAndInitializeSaveNames();
                Game.worldCreation = new menu.WorldCreation();
                Game.gameState = "WORLD_CREATOR";
				Game.gameState2 = "MENUPRINCIPAL";

			} else if (options[currentOption].getNomePortugues() == "Carregar") {
				GameSaveManager.checkAndInitializeSaveNames();
				Game.gameState = "SALVAR";
				Game.gameState2 = "CARREGAR";

			} else if (options[currentOption].getNomePortugues() == "Opções") {
				Game.gameState = "OPTIONS";
				Game.previousGameState = "MENUPRINCIPAL";

			} else if (options[currentOption].getNomePortugues() == "Sair") {
				System.exit(1);
			}
		}
	}

	public void render(Graphics g) {

		int larguraDesejada = Game.getWIDTH() * Game.getSCALE();
		int alturaDesejada = Game.getHEIGHT() * Game.getSCALE();
		g.setFont(new Font("Arial", Font.BOLD, 64));
		g.fillRect(0, 0, larguraDesejada, alturaDesejada);
		g.setColor(Color.WHITE);
		g.drawString("Sobrevivência Jogo", larguraDesejada / 5 + 20, alturaDesejada / 5);

		// menu
		g.setFont(new Font("Arial", Font.BOLD, 48));

		int alturaDesejadaUMTERCO = alturaDesejada / 2 - 30;
		int larguraDesejadaUMTERCO = larguraDesejada / 3 + 70;

		int spacingRows = 90;
		switch (Game.linguagem) {

		case "Inglês":
			for (int i = 0; i < options.length - 1; i++) {
				g.drawString(options[i].getNomeIngles(), larguraDesejadaUMTERCO,
						alturaDesejadaUMTERCO + spacingRows * i);
			}

			g.drawString(options[options.length - 1].getNomeIngles(), larguraDesejada - 275, alturaDesejada - 30);
			break;

		case "Português":
			for (int i = 0; i < options.length - 1; i++) {
				g.drawString(options[i].getNomePortugues(), larguraDesejadaUMTERCO,
						alturaDesejadaUMTERCO + spacingRows * i);
			}

			g.drawString(options[options.length - 1].getNomePortugues(), larguraDesejada - 325, alturaDesejada - 30);
			break;
		default:
			break;
		}
		int spacingWidth = 60;

		if (options[currentOption].getNomePortugues() == "Novo Jogo") {
			drawOptionMarker(g, larguraDesejadaUMTERCO - spacingWidth, alturaDesejadaUMTERCO + spacingRows * 0 - 30);
		} else if (options[currentOption].getNomePortugues() == "Carregar") {
			drawOptionMarker(g, larguraDesejadaUMTERCO - spacingWidth, alturaDesejadaUMTERCO + spacingRows * 1 - 30);
		} else if (options[currentOption].getNomePortugues() == "Opções") {
			drawOptionMarker(g, larguraDesejadaUMTERCO - spacingWidth, alturaDesejadaUMTERCO + spacingRows * 2 - 30);
		} else if (options[currentOption].getNomePortugues() == "Sair do Jogo") {
			drawOptionMarker(g, larguraDesejada - 325 - spacingWidth, alturaDesejada - 60);
		}

	}
}
