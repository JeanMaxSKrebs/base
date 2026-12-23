package menu;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import base.Game;
import entities.CharacterProfile;

/** Editor visual do sobrevivente, usando o atlas original res/perso.png. */
public class CharacterSelection {
    private final CharacterProfile profile = new CharacterProfile();
    private BufferedImage previewSprite;
    private int selected = 0;
    private boolean confirmed;
    private boolean cancelled;

    private static final String[] OPTIONS = {
        "Tipo de corpo", "Tom de pele", "Cabelo",
        "Cor do cabelo", "Cor da camisa", "Cor da calca"
    };

    public CharacterSelection() {
        try {
            java.io.InputStream in = CharacterSelection.class.getResourceAsStream("/perso.png");
            if (in != null) {
                try {
                    BufferedImage atlas = ImageIO.read(in);
                    // Primeiro boneco do painel CORPO BASE (NU), frente/parado.
                    if (atlas != null && atlas.getWidth() >= 150 && atlas.getHeight() >= 145) {
                        previewSprite = atlas.getSubimage(90, 59, 60, 68);
                    }
                } finally {
                    in.close();
                }
            } else {
                System.err.println("Arquivo /perso.png nao encontrado em res/perso.png");
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar /perso.png: " + e.getMessage());
        }
    }

    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W) {
            selected = (selected + OPTIONS.length - 1) % OPTIONS.length;
        } else if (keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_S) {
            selected = (selected + 1) % OPTIONS.length;
        } else if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
            changeSelected(-1);
        } else if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
            changeSelected(1);
        } else if (keyCode == KeyEvent.VK_ENTER) {
            confirmed = true;
        } else if (keyCode == KeyEvent.VK_ESCAPE) {
            cancelled = true;
        }
    }

    public void mouseClicked(int mouseX, int mouseY) {
        for (int i = 0; i < OPTIONS.length; i++) {
            int top = 174 + i * 55;
            if (mouseX >= 475 && mouseX <= 1045 && mouseY >= top && mouseY <= top + 46) {
                selected = i;
                if (mouseX >= 915 && mouseX < 950) changeSelected(-1);
                else if (mouseX >= 1010) changeSelected(1);
                return;
            }
        }
        if (mouseY >= 480 && mouseY <= 535) {
            if (mouseX >= 760) confirmed = true;
            else if (mouseX >= 475) cancelled = true;
        }
    }

    private void changeSelected(int direction) {
        switch (selected) {
            case 0: profile.cycleBodyType(direction); break;
            case 1: profile.cycleSkinTone(direction); break;
            case 2: profile.cycleHairStyle(direction); break;
            case 3: profile.cycleHairColor(direction); break;
            case 4: profile.cycleShirtColor(direction); break;
            case 5: profile.cyclePantsColor(direction); break;
            default: break;
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public boolean isCancelled() { return cancelled; }
    public CharacterProfile getProfile() { return new CharacterProfile(profile); }

    public void render(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        int w = Game.getWIDTH();
        int h = Game.getHEIGHT();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(12, 17, 23));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(31, 41, 51));
        g.fillRoundRect(28, 22, w - 56, h - 44, 22, 22);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 31));
        g.drawString("CRIAR SOBREVIVENTE", 62, 68);
        g.setColor(new Color(174, 190, 204));
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("PERSONALIZE A APARENCIA | SETAS OU CLIQUE PARA ALTERAR", 64, 94);

        drawPreview(g);

        g.setColor(new Color(13, 20, 27));
        g.fillRoundRect(450, 119, 620, 390, 16, 16);
        g.setColor(new Color(255, 205, 91));
        g.setFont(new Font("Arial", Font.BOLD, 19));
        g.drawString("APARENCIA DO SOBREVIVENTE", 478, 151);

        for (int i = 0; i < OPTIONS.length; i++) {
            int top = 174 + i * 55;
            boolean active = i == selected;
            g.setColor(active ? new Color(68, 82, 94) : new Color(39, 51, 62));
            g.fillRoundRect(475, top, 570, 46, 10, 10);
            g.setColor(active ? new Color(255, 211, 92) : Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 17));
            g.drawString((active ? ">  " : "   ") + OPTIONS[i], 493, top + 28);
            g.setColor(new Color(177, 194, 207));
            g.setFont(new Font("Arial", Font.BOLD, 19));
            g.drawString("<", 920, top + 29);
            g.drawString(getValue(i), 950, top + 28);
            g.drawString(">", 1020, top + 29);
        }

        g.setColor(new Color(140, 220, 160));
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("ENTER: continuar", 478, 493);
        g.setColor(new Color(175, 190, 204));
        g.drawString("ESC: voltar", 478, 518);
        g.setColor(new Color(255, 211, 92));
        g.drawString("Clique em < ou > para trocar", 760, 518);
        g.dispose();
    }

    private void drawPreview(Graphics2D g) {
        g.setColor(new Color(13, 20, 27));
        g.fillRoundRect(62, 119, 355, 390, 16, 16);
        g.setColor(new Color(255, 205, 91));
        g.setFont(new Font("Arial", Font.BOLD, 19));
        g.drawString("PREVIA DO PERSONAGEM", 88, 151);
        g.setColor(new Color(40, 53, 64));
        g.fillRoundRect(112, 169, 255, 280, 14, 14);

        if (previewSprite != null) {
            int dw = 198, dh = 224;
            g.drawImage(previewSprite, 112 + (255 - dw) / 2, 190, dw, dh, null);
        } else {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 15));
            g.drawString("Imagem nao encontrada:", 130, 285);
            g.drawString("res/perso.png", 160, 310);
        }

        g.setColor(new Color(190, 204, 216));
        g.setFont(new Font("Arial", Font.PLAIN, 13));
        g.drawString("VISTA: FRENTE | PARADO", 128, 475);
        g.drawString("Atlas original do personagem", 125, 495);
    }

    private String getValue(int option) {
        switch (option) {
            case 0: return profile.describeBodyType();
            case 1: return "Tom " + (profile.getSkinTone() + 1);
            case 2: return new String[] {"Curto", "Medio", "Longo", "Careca",
                "Cacheado", "Raspado", "Baguncado"}[profile.getHairStyle()];
            case 3: return "Cor " + (profile.getHairColor() + 1);
            case 4: return "Cor " + (profile.getShirtColor() + 1);
            case 5: return "Cor " + (profile.getPantsColor() + 1);
            default: return "";
        }
    }
}
