package menu;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import base.Game;
import entities.CharacterProfile;

/**
 * Editor de sobrevivente com pixel art procedural.
 * Cada opcao redesenha o sprite em uma grade de pixels, sem depender
 * de recortes incertos dos atlas externos.
 */
public class CharacterSelection {
    private final CharacterProfile profile = new CharacterProfile();
    private boolean confirmed, cancelled;
    private int selected = 0;
    private BufferedImage preview;

    private static final String[] OPTIONS = {
        "Tipo de corpo", "Tom de pele", "Cabelo",
        "Cor do cabelo", "Camisa", "Calca"
    };

    private static final Color[] SKIN = {
        new Color(255,220,180), new Color(235,185,140),
        new Color(205,145,105), new Color(170,110,75),
        new Color(125,78,52), new Color(82,51,37)
    };
    private static final Color[] HAIR = {
        new Color(65,39,25), new Color(105,62,30),
        new Color(190,135,55), new Color(185,55,42),
        new Color(45,42,48), new Color(220,210,185),
        new Color(70,95,145), new Color(115,75,125)
    };
    private static final Color[] SHIRTS = {
        new Color(55,105,155), new Color(65,125,75),
        new Color(145,55,48), new Color(185,175,145),
        new Color(65,65,75), new Color(125,85,55),
        new Color(175,105,45), new Color(45,115,115)
    };
    private static final Color[] PANTS = {
        new Color(48,65,95), new Color(80,85,95),
        new Color(105,75,48), new Color(55,85,55),
        new Color(35,40,48), new Color(125,105,75),
        new Color(70,100,125), new Color(90,55,45)
    };

    public CharacterSelection() {
        rebuildPreview();
    }

    private void rebuildPreview() {
        preview = new BufferedImage(32, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = preview.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_OFF);

        Color skin = SKIN[profile.getSkinTone()];
        Color hair = HAIR[profile.getHairColor()];
        Color shirt = SHIRTS[profile.getShirtColor()];
        Color pants = PANTS[profile.getPantsColor()];
        Color outline = new Color(45, 32, 29);
        Color shadow = new Color(0, 0, 0, 55);

        // Proporcoes do corpo: somente largura muda, sem esticar o sprite.
        int bodyLeft = profile.getBodyType() == 1 ? 12 :
                       profile.getBodyType() == 2 ? 8 : 10;
        int bodyWidth = profile.getBodyType() == 1 ? 8 :
                        profile.getBodyType() == 2 ? 16 : 12;

        // Sombra no chao
        px(g, 8, 45, 16, 2, shadow);

        // Pernas e calcado
        px(g, bodyLeft + 1, 31, 4, 10, outline);
        px(g, bodyLeft + bodyWidth - 5, 31, 4, 10, outline);
        px(g, bodyLeft + 2, 32, 3, 8, pants);
        px(g, bodyLeft + bodyWidth - 5, 32, 3, 8, pants);
        px(g, bodyLeft, 40, 6, 3, outline);
        px(g, bodyLeft + bodyWidth - 6, 40, 6, 3, outline);
        px(g, bodyLeft + 1, 40, 4, 2, new Color(75,65,58));
        px(g, bodyLeft + bodyWidth - 5, 40, 4, 2, new Color(75,65,58));

        // Tronco e camisa
        px(g, bodyLeft - 2, 17, bodyWidth + 4, 16, outline);
        px(g, bodyLeft - 1, 18, bodyWidth + 2, 14, shirt);
        px(g, bodyLeft + 1, 19, 2, 10, shirt.brighter());
        px(g, bodyLeft + bodyWidth - 2, 19, 1, 10, shirt.darker());

        // Bracos e maos
        px(g, bodyLeft - 5, 19, 4, 12, outline);
        px(g, bodyLeft + bodyWidth + 1, 19, 4, 12, outline);
        px(g, bodyLeft - 4, 20, 2, 9, shirt);
        px(g, bodyLeft + bodyWidth + 2, 20, 2, 9, shirt);
        px(g, bodyLeft - 4, 29, 2, 3, skin);
        px(g, bodyLeft + bodyWidth + 2, 29, 2, 3, skin);

        // Pescoco e cabeca
        px(g, 13, 12, 6, 7, outline);
        px(g, 14, 13, 4, 5, skin);
        px(g, 9, 3, 14, 12, outline);
        px(g, 10, 4, 12, 10, skin);
        px(g, 11, 5, 10, 8, skin.brighter());

        // Orelhas
        px(g, 8, 8, 2, 3, skin.darker());
        px(g, 22, 8, 2, 3, skin.darker());

        // Cabelo: estilos com silhuetas pixeladas diferentes
        int style = profile.getHairStyle();
        if (style == 0) {
            px(g, 9, 3, 14, 4, hair);
            px(g, 9, 5, 3, 4, hair);
            px(g, 19, 5, 4, 3, hair);
        } else if (style == 1) {
            px(g, 9, 2, 14, 5, hair);
            px(g, 8, 5, 4, 7, hair);
            px(g, 20, 5, 4, 7, hair);
        } else if (style == 2) {
            px(g, 9, 2, 14, 4, hair);
            px(g, 8, 4, 3, 3, hair);
            px(g, 12, 1, 7, 3, hair);
            px(g, 20, 4, 4, 3, hair);
        } else if (style == 3) {
            px(g, 9, 2, 14, 5, hair);
            px(g, 8, 5, 4, 8, hair);
            px(g, 20, 5, 4, 8, hair);
            px(g, 11, 8, 3, 2, hair.darker());
        } else if (style == 4) {
            px(g, 9, 3, 14, 3, hair);
            px(g, 9, 5, 3, 2, hair);
            px(g, 20, 5, 3, 2, hair);
        } else if (style == 5) {
            px(g, 9, 2, 14, 5, hair);
            px(g, 8, 5, 4, 5, hair);
            px(g, 20, 5, 4, 5, hair);
            px(g, 11, 7, 10, 2, hair);
        } else {
            px(g, 9, 2, 14, 4, hair);
            px(g, 8, 4, 4, 6, hair);
            px(g, 20, 4, 4, 6, hair);
            px(g, 12, 1, 8, 3, hair.brighter());
        }

        // Rosto: olhos, sobrancelhas e boca
        px(g, 12, 8, 2, 1, outline);
        px(g, 18, 8, 2, 1, outline);
        px(g, 13, 9, 1, 1, Color.WHITE);
        px(g, 19, 9, 1, 1, Color.WHITE);
        px(g, 15, 11, 2, 1, skin.darker());

        // Detalhes da camisa: gola e cinto
        px(g, 14, 18, 4, 2, shirt.brighter());
        px(g, bodyLeft, 30, bodyWidth, 2, new Color(55,45,38));
        px(g, 15, 23, 2, 2, new Color(215,190,105));

        g.dispose();
    }

    private void px(Graphics2D g, int x, int y, int w, int h, Color c) {
        g.setColor(c);
        g.fillRect(x, y, w, h);
    }

    private void change(int direction) {
        switch (selected) {
            case 0: profile.cycleBodyType(direction); break;
            case 1: profile.cycleSkinTone(direction); break;
            case 2: profile.cycleHairStyle(direction); break;
            case 3: profile.cycleHairColor(direction); break;
            case 4: profile.cycleShirtColor(direction); break;
            case 5: profile.cyclePantsColor(direction); break;
            default: break;
        }
        rebuildPreview();
    }

    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W) {
            selected = (selected + OPTIONS.length - 1) % OPTIONS.length;
        } else if (keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_S) {
            selected = (selected + 1) % OPTIONS.length;
        } else if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
            change(-1);
        } else if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
            change(1);
        } else if (keyCode == KeyEvent.VK_ENTER) {
            confirmed = true;
        } else if (keyCode == KeyEvent.VK_ESCAPE) {
            cancelled = true;
        }
    }

    public void mouseClicked(int x, int y) {
        if (y >= 175 && y <= 405) {
            int row = (y - 175) / 38;
            if (row >= 0 && row < OPTIONS.length) {
                selected = row;
                if (x >= 930) change(1);
                else if (x >= 875) change(-1);
            }
        }
        if (y >= 475 && y <= 530) {
            if (x >= 760) confirmed = true;
            else if (x >= 475) cancelled = true;
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public boolean isCancelled() { return cancelled; }
    public CharacterProfile getProfile() { return new CharacterProfile(profile); }

    public void render(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        int w = Game.getWIDTH();
        int h = Game.getHEIGHT();

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setColor(new Color(12,17,23));
        g.fillRect(0,0,w,h);
        g.setColor(new Color(31,41,51));
        g.fillRoundRect(28,22,w-56,h-44,22,22);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial",Font.BOLD,30));
        g.drawString("CRIAR SOBREVIVENTE",62,67);
        g.setColor(new Color(174,190,204));
        g.setFont(new Font("Arial",Font.PLAIN,14));
        g.drawString("EDITOR PIXEL ART - PERSONALIZACAO EM TEMPO REAL",64,94);

        g.setColor(new Color(13,20,27));
        g.fillRoundRect(62,119,355,390,16,16);
        g.setColor(new Color(255,205,91));
        g.setFont(new Font("Arial",Font.BOLD,19));
        g.drawString("PREVIA DO PERSONAGEM",85,151);
        g.setColor(new Color(40,53,64));
        g.fillRoundRect(112,169,255,280,14,14);

        if (preview != null) {
            int scale = 6;
            int drawW = preview.getWidth() * scale;
            int drawH = preview.getHeight() * scale;
            g.drawImage(preview, 112 + (255-drawW)/2,
                185 + (245-drawH)/2, drawW, drawH, null);
        }
        g.setColor(new Color(190,204,216));
        g.setFont(new Font("Arial",Font.PLAIN,13));
        g.drawString("O boneco e redesenhado a cada escolha.",105,475);
        g.drawString("Arte criada por pixels, sem recortes desalinhados.",83,495);

        g.setColor(new Color(13,20,27));
        g.fillRoundRect(450,119,620,390,16,16);
        g.setColor(new Color(255,205,91));
        g.setFont(new Font("Arial",Font.BOLD,19));
        g.drawString("APARENCIA",478,151);

        for (int i=0; i<OPTIONS.length; i++) {
            int y = 175 + i*38;
            boolean active = i == selected;
            g.setColor(active ? new Color(76,91,104) : new Color(38,49,59));
            g.fillRoundRect(475,y,570,32,7,7);
            g.setColor(active ? new Color(255,211,92) : new Color(215,222,228));
            g.setFont(new Font("Arial",active?Font.BOLD:Font.PLAIN,15));
            g.drawString((active ? "> " : "  ") + OPTIONS[i],491,y+21);
            g.setColor(new Color(220,225,230));
            g.setFont(new Font("Arial",Font.BOLD,17));
            g.drawString("<",890,y+22);
            g.drawString(">",1008,y+22);
            g.setFont(new Font("Arial",Font.PLAIN,13));
            g.drawString(optionValue(i),920,y+21);
        }

        g.setColor(new Color(140,220,160));
        g.setFont(new Font("Arial",Font.BOLD,14));
        g.drawString("W/S: selecionar   A/D: alterar   ENTER: continuar   ESC: voltar",
            478,475);
        g.dispose();
    }

    private String optionValue(int option) {
        switch (option) {
            case 0: return profile.describeBodyType();
            case 1: return "Tom " + (profile.getSkinTone()+1);
            case 2: return "Estilo " + (profile.getHairStyle()+1);
            case 3: return "Cor " + (profile.getHairColor()+1);
            case 4: return "Modelo " + (profile.getShirtColor()+1);
            case 5: return "Modelo " + (profile.getPantsColor()+1);
            default: return "";
        }
    }
}
