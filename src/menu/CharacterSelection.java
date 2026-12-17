package menu;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

import base.Game;
import entities.CharacterProfile;

/**
 * Tela inicial de criacao do sobrevivente.
 * A tela guarda os parametros; os sprites modulares serao ligados quando
 * houver folhas de partes do corpo separadas e alinhadas.
 */
public class CharacterSelection {
    private final CharacterProfile profile = new CharacterProfile();
    private int selected = 0;
    private boolean confirmed;
    private boolean cancelled;

    private static final String[] OPTIONS = {
        "Tipo de corpo", "Tom de pele", "Cabelo", "Cor do cabelo",
        "Cor da camisa", "Cor da calca"
    };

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

        g.setColor(new Color(13, 17, 22));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(38, 48, 58));
        g.fillRoundRect(35, 35, w - 70, h - 70, 22, 22);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 34));
        g.drawString("CRIAR SOBREVIVENTE", 75, 92);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.setColor(new Color(190, 200, 210));
        g.drawString("Setas: escolher e alterar  |  ENTER: confirmar  |  ESC: voltar", 78, 124);

        drawPreview(g, 220, 190);

        g.setFont(new Font("Arial", Font.BOLD, 22));
        for (int i = 0; i < OPTIONS.length; i++) {
            int y = 205 + i * 48;
            g.setColor(i == selected ? new Color(255, 211, 92) : Color.WHITE);
            g.drawString((i == selected ? "> " : "  ") + OPTIONS[i], 520, y);
            g.setColor(new Color(190, 200, 210));
            g.drawString(getValue(i), 760, y);
        }

        g.setColor(new Color(140, 220, 160));
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("ENTER para continuar para a escolha do save", 520, 510);
        g.dispose();
    }

    private String getValue(int option) {
        switch (option) {
            case 0: return profile.describeBodyType();
            case 1: return "Tom " + (profile.getSkinTone() + 1);
            case 2: return new String[] { "Curto", "Medio", "Longo", "Careca", "Cacheado", "Raspado", "Baguncado" }[profile.getHairStyle()];
            case 3: return "Cor " + (profile.getHairColor() + 1);
            case 4: return "Cor " + (profile.getShirtColor() + 1);
            case 5: return "Cor " + (profile.getPantsColor() + 1);
            default: return "";
        }
    }

    private void drawPreview(Graphics2D g, int centerX, int top) {
        Color[] skin = {
            new Color(246, 205, 166), new Color(224, 174, 128),
            new Color(190, 132, 91), new Color(145, 91, 62),
            new Color(105, 67, 49), new Color( seventy(),  fifty(),  forty())
        };
        Color[] hair = {
            new Color(55, 35, 25), new Color(105, 65, 35), new Color(190, 145, 70),
            new Color(180, 55, 45), new Color(45, 45, 50), new Color(225, 220, 200),
            new Color(90, 120, 155), new Color(65, 110, 70)
        };
        Color[] clothes = {
            new Color(75, 115, 80), new Color(55, 85, 130), new Color(130, 65, 55),
            new Color(100, 100, 100), new Color(185, 155, 90), new Color(45, 45, 45),
            new Color(125, 90, 65), new Color(65, 120, 115)
        };
        Color body = skin[profile.getSkinTone()];
        int bodyWidth = profile.getBodyType() == 2 ? 76 : profile.getBodyType() == 1 ? 54 : 64;

        g.setColor(new Color(20, 24, 28));
        g.fillRoundRect(centerX - 85, top - 12, 170, 310, 18, 18);
        g.setColor(body);
        g.fillOval(centerX - 25, top, 50, 52);
        g.setColor(hair[profile.getHairColor()]);
        if (profile.getHairStyle() != 3) {
            g.fillArc(centerX - 27, top - 5, 54, 35, 0, 180);
        }
        g.fillRoundRect(centerX - bodyWidth / 2, top + 55, bodyWidth, 88, 14, 14);
        g.fillRoundRect(centerX - bodyWidth / 2 - 19, top + 61, 17, 78, 8, 8);
        g.fillRoundRect(centerX + bodyWidth / 2 + 2, top + 61, 17, 78, 8, 8);
        g.setColor(clothes[profile.getShirtColor()]);
        g.fillRoundRect(centerX - bodyWidth / 2, top + 55, bodyWidth, 88, 14, 14);
        g.setColor(body);
        g.fillRoundRect(centerX - 16, top + 140, 14, 82, 7, 7);
        g.fillRoundRect(centerX + 2, top + 140, 14, 82, 7, 7);
        g.setColor(clothes[profile.getPantsColor()]);
        g.fillRoundRect(centerX - 17, top + 140, 15, 82, 6, 6);
        g.fillRoundRect(centerX + 2, top + 140, 15, 82, 6, 6);
        g.setColor(new Color(65, 55, 48));
        g.fillRect(centerX - 20, top + 220, 20, 10);
        g.fillRect(centerX + 1, top + 220, 20, 10);
    }

    private int seventy() { return 70; }
    private int fifty() { return 50; }
    private int forty() { return 40; }
}
