package menu;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import base.Game;
import entities.CharacterProfile;

/**
 * Criacao de sobrevivente.
 *
 * Usa o primeiro quadro real do painel CORPO BASE (NU), frente/parado.
 * Somente o tom de pele fica habilitado nesta etapa: as demais pecas do atlas
 * ainda precisam de alinhamento individual antes de serem sobrepostas.
 */
public class CharacterSelection {
    private final CharacterProfile profile = new CharacterProfile();
    private BufferedImage atlas;
    private BufferedImage previewSprite;
    private boolean confirmed, cancelled;

    private static final Color[] SKIN = {
        new Color(255,225,195), new Color(240,190,150),
        new Color(205,145,105), new Color(165,105,75),
        new Color(120,75,55), new Color(85,55,42)
    };

    // Recorte medido no arquivo perso.png: boneco frente/parado.
    // Caixa do personagem: x=100..137, y=63..127. Margem transparente: 3 px.
    private static final int SPRITE_X = 97;
    private static final int SPRITE_Y = 60;
    private static final int SPRITE_W = 44;
    private static final int SPRITE_H = 70;

    public CharacterSelection() {
        try {
            java.io.InputStream in =
                CharacterSelection.class.getResourceAsStream("/perso.png");
            if (in == null) {
                throw new IllegalStateException("Arquivo /perso.png nao encontrado em res/");
            }
            try {
                atlas = ImageIO.read(in);
            } finally {
                in.close();
            }
            if (atlas == null) {
                throw new IllegalStateException("Nao foi possivel ler perso.png");
            }
            if (SPRITE_X + SPRITE_W > atlas.getWidth()
                    || SPRITE_Y + SPRITE_H > atlas.getHeight()) {
                throw new IllegalStateException("Recorte do personagem fora do atlas");
            }
            rebuildPreview();
        } catch (Exception e) {
            System.err.println("Falha ao carregar personagem: " + e.getMessage());
        }
    }

    /**
     * Recolore somente os pixels de pele do quadro base.
     * Nao estica o corpo e nao sobrepoe partes modulares desalinhadas.
     */
    private void rebuildPreview() {
        if (atlas == null) return;

        BufferedImage base = atlas.getSubimage(
            SPRITE_X, SPRITE_Y, SPRITE_W, SPRITE_H
        );
        BufferedImage result = new BufferedImage(
            base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_ARGB
        );

        Color targetSkin = SKIN[profile.getSkinTone()];
        for (int y = 0; y < base.getHeight(); y++) {
            for (int x = 0; x < base.getWidth(); x++) {
                int argb = base.getRGB(x, y);
                int alpha = (argb >>> 24) & 255;
                if (alpha == 0) {
                    result.setRGB(x, y, argb);
                    continue;
                }

                Color original = new Color(argb, true);
                int red = original.getRed();
                int green = original.getGreen();
                int blue = original.getBlue();

                // Mascara conservadora: tons quentes da pele, abaixo do cabelo.
                boolean skinPixel = y >= 12
                    && red > 105
                    && red > green * 1.08
                    && green > blue * 1.06
                    && red - blue > 24;

                Color output = original;
                if (skinPixel) {
                    output = shade(targetSkin, (red + green + blue) / 3);
                }

                result.setRGB(x, y,
                    (alpha << 24)
                    | (output.getRed() << 16)
                    | (output.getGreen() << 8)
                    | output.getBlue());
            }
        }
        previewSprite = result;
    }

    private Color shade(Color target, int brightness) {
        double factor = Math.max(0.48, Math.min(1.35, brightness / 135.0));
        return new Color(
            Math.min(255, (int)(target.getRed() * factor)),
            Math.min(255, (int)(target.getGreen() * factor)),
            Math.min(255, (int)(target.getBlue() * factor))
        );
    }

    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A) {
            profile.cycleSkinTone(-1);
            rebuildPreview();
        } else if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) {
            profile.cycleSkinTone(1);
            rebuildPreview();
        } else if (keyCode == KeyEvent.VK_ENTER) {
            confirmed = true;
        } else if (keyCode == KeyEvent.VK_ESCAPE) {
            cancelled = true;
        }
    }

    public void mouseClicked(int x, int y) {
        // Setas da unica opcao funcional: tom de pele.
        if (y >= 185 && y <= 245) {
            if (x >= 915 && x <= 955) {
                profile.cycleSkinTone(-1);
                rebuildPreview();
            } else if (x >= 1000 && x <= 1045) {
                profile.cycleSkinTone(1);
                rebuildPreview();
            }
        }

        if (y >= 480 && y <= 535) {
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

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g.setColor(new Color(12,17,23));
        g.fillRect(0,0,w,h);
        g.setColor(new Color(31,41,51));
        g.fillRoundRect(28,22,w-56,h-44,22,22);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial",Font.BOLD,31));
        g.drawString("CRIAR SOBREVIVENTE",62,68);
        g.setColor(new Color(174,190,204));
        g.setFont(new Font("Arial",Font.PLAIN,14));
        g.drawString("PREVIA COM RECORTE REAL DO ATLAS perso.png",64,94);

        g.setColor(new Color(13,20,27));
        g.fillRoundRect(62,119,355,390,16,16);
        g.setColor(new Color(255,205,91));
        g.setFont(new Font("Arial",Font.BOLD,19));
        g.drawString("PERSONAGEM",88,151);
        g.setColor(new Color(40,53,64));
        g.fillRoundRect(112,169,255,280,14,14);

        if (previewSprite != null) {
            int drawW = 132;
            int drawH = 210;
            int drawX = 112 + (255 - drawW) / 2;
            int drawY = 195;
            g.drawImage(previewSprite, drawX, drawY, drawW, drawH, null);
        } else {
            g.setColor(Color.WHITE);
            g.drawString("Confira res/perso.png",130,290);
        }

        g.setColor(new Color(190,204,216));
        g.setFont(new Font("Arial",Font.PLAIN,13));
        g.drawString("FRENTE / PARADO",155,475);
        g.drawString("Sprite original sem deformacao",125,495);

        g.setColor(new Color(13,20,27));
        g.fillRoundRect(450,119,620,390,16,16);
        g.setColor(new Color(255,205,91));
        g.setFont(new Font("Arial",Font.BOLD,19));
        g.drawString("APARENCIA",478,151);

        g.setColor(new Color(68,82,94));
        g.fillRoundRect(475,185,570,56,10,10);
        g.setColor(new Color(255,211,92));
        g.setFont(new Font("Arial",Font.BOLD,17));
        g.drawString(">  Tom de pele",493,219);
        g.setColor(new Color(177,194,207));
        g.setFont(new Font("Arial",Font.BOLD,19));
        g.drawString("<",920,220);
        g.drawString("Tom " + (profile.getSkinTone()+1),950,219);
        g.drawString(">",1020,220);

        g.setColor(new Color(145,158,170));
        g.setFont(new Font("Arial",Font.PLAIN,14));
        g.drawString("Cabelo, roupas e equipamentos: aguardando",493,285);
        g.drawString("mapeamento e alinhamento das pecas modulares.",493,308);
        g.drawString("As opcoes ainda nao funcionais foram desativadas",493,350);
        g.drawString("para evitar deformar ou duplicar o personagem.",493,373);

        g.setColor(new Color(140,220,160));
        g.setFont(new Font("Arial",Font.BOLD,15));
        g.drawString("ENTER: continuar",478,493);
        g.setColor(new Color(175,190,204));
        g.drawString("ESC: voltar",478,518);

        g.dispose();
    }
}
