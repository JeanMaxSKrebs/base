package menu;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import base.Game;
import base.save.GameSaveManager;
import base.save.Load;

public class MenuCarregar extends Menu {

	public static final Option[] options = {
		new Option("Manual", "Manual"),
		new Option("Automatico", "Automatic"),
		new Option("Ultimo Descanso", "Last Rest"),
		new Option("Voltar", "Back")
	};

	public MenuCarregar() { super(options); }

	public void tick() {
		if (up) { up=false; currentOption=(currentOption+options.length-1)%options.length; }
		if (down) { down=false; currentOption=(currentOption+1)%options.length; }
		if (!enter) return;
		enter=false;
		if (currentOption==3) {
			currentOption=0;
			Game.gameState="SALVAR";
			return;
		}
		if (Load.loadCheckpoint(currentOption)) {
			MenuPause.currentOptionto0();
			Game.previousGameState="NORMAL";
			Game.gameState="NORMAL";
		}
	}

	public void render(Graphics g) {
		int w=Game.getWIDTH(), h=Game.getHEIGHT();
		g.setColor(new Color(8,13,19)); g.fillRect(0,0,w,h);
		g.setColor(new Color(28,39,48)); g.fillRoundRect(70,35,w-140,h-70,14,14);
		g.setColor(new Color(255,205,91)); g.setFont(new Font("Monospaced",Font.BOLD,30));
		g.drawString("PONTOS DE SALVAMENTO",115,95);
		g.setColor(Color.WHITE); g.setFont(new Font("Monospaced",Font.PLAIN,16));
		String name=GameSaveManager.saveNames[GameSaveManager.slot-1];
		g.drawString("SAVE "+GameSaveManager.slot+"  -  "+(name==null?"SOBREVIVENTE":name),118,130);

		String[] descriptions={
			"Gravado manualmente pelo jogador.",
			"Atualizado automaticamente durante a partida.",
			"Estado registrado ao descansar em uma cama."
		};
		for(int i=0;i<3;i++) {
			int y=175+i*92;
			boolean active=currentOption==i;
			boolean exists=GameSaveManager.checkpointExists(i);
			g.setColor(active?new Color(70,88,99):new Color(16,25,33));
			g.fillRoundRect(145,y,830,72,8,8);
			g.setColor(active?new Color(255,205,91):Color.WHITE);
			g.setFont(new Font("Monospaced",Font.BOLD,20));
			g.drawString((active?"> ":"  ")+options[i].getNomePortugues(),175,y+29);
			g.setColor(new Color(170,190,202)); g.setFont(new Font("Monospaced",Font.PLAIN,13));
			g.drawString(exists?descriptions[i]:"Ainda nao existe uma gravacao deste tipo.",178,y+52);
		}
		g.setColor(new Color(16,25,33)); g.fillRoundRect(810,475,165,42,6,6);
		g.setColor(Color.WHITE); g.setFont(new Font("Monospaced",Font.BOLD,15)); g.drawString("VOLTAR",850,502);
		if(currentOption==3) { g.setColor(new Color(255,205,91)); g.drawRect(808,473,168,45); }
		g.setColor(new Color(170,190,202)); g.setFont(new Font("Monospaced",Font.PLAIN,13));
		g.drawString("W/S ou SETAS: selecionar  |  ENTER: carregar",145,505);
	}
}
