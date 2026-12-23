package menu;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

import base.Game;
import world.World;

/**
 * Tela de seleção de mundo. Interface desenhada em pixel-art para combinar
 * com o visual 2D do jogo, sem componentes Swing externos.
 */
public class WorldCreation {
    private final String[] maps = {"INICIAL2", "INICIAL", "fase1", "fase2", "fase3", "fase4", "fase5", "fase6", "fase7", "fase8"};
    private final String[] names = {
        "REFUGIO INICIAL", "ILHA VERDE", "FLORESTA ANTIGA",
        "TERRAS SOMBRIAS", "VALE PERDIDO", "REGIAO GELADA", "TERRAS FINAIS",
        "LABIRINTO", "CIDADE ABANDONADA", "CAVERNAS"
    };
    private final String[] descriptions = {
        "Um pequeno abrigo para recomecar a vida.",
        "Uma ilha tranquila, cercada pela natureza.",
        "Uma floresta densa cheia de recursos.",
        "Uma regiao perigosa tomada pela escuridao.",
        "Explore ruinas e descubra caminhos esquecidos.",
        "Frio intenso e pouca chance de sobrevivencia.",
        "O maior desafio espera por voce neste lugar.",
        "Corredores estreitos onde e facil se perder.",
        "Casas trancadas e ruas tomadas por zumbis.",
        "Tuneis escuros e saloes abertos debaixo da terra."
    };

    private int selected;
    private boolean confirmed;
    private boolean cancelled;
    private BufferedImage preview;
    private String previewName = "";

    private static final Color GOLD = new Color(232, 183, 91);
    private static final Color GOLD_LIGHT = new Color(255, 220, 143);
    private static final Color INK = new Color(19, 24, 29);
    private static final Color PANEL = new Color(35, 43, 48);
    private static final Color PANEL_LIGHT = new Color(52, 62, 65);
    private static final Color TEXT = new Color(238, 232, 211);
    private static final Color MUTED = new Color(169, 174, 160);
    private static final Font PIXEL_TITLE = new Font("Monospaced", Font.BOLD, 29);
    private static final Font PIXEL_SUB = new Font("Monospaced", Font.BOLD, 15);
    private static final Font PIXEL_BODY = new Font("Monospaced", Font.PLAIN, 13);

    public void keyPressed(int key) {
        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            selected = (selected + maps.length - 1) % maps.length;
            preview = null;
        } else if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            selected = (selected + 1) % maps.length;
            preview = null;
        } else if (key == KeyEvent.VK_ENTER) {
            confirmed = true;
        } else if (key == KeyEvent.VK_ESCAPE) {
            cancelled = true;
        }
    }

    public void mouseClicked(int x, int y) {
        // Navegacao pelas setas laterais do cartao de mapa.
        if (y >= 190 && y <= 390 && x >= 70 && x <= 1050) {
            if (x < 250) {
                selected = (selected + maps.length - 1) % maps.length;
                preview = null;
            } else if (x > 870) {
                selected = (selected + 1) % maps.length;
                preview = null;
            }
        }
        if (y >= 455 && y <= 525) {
            if (x >= 610 && x <= 850) confirmed = true;
            else if (x >= 870 && x <= 1050) cancelled = true;
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public boolean isCancelled() { return cancelled; }

    public void apply() {
        Game.ILHA = maps[selected];
        World.restartGame("/" + Game.ILHA + ".png");
    }

    private void loadPreview() {
        if (preview != null && maps[selected].equals(previewName)) return;
        previewName = maps[selected];
        try (InputStream in = WorldCreation.class.getResourceAsStream("/" + maps[selected] + ".png")) {
            preview = in == null ? null : ImageIO.read(in);
        } catch (Exception ignored) {
            preview = null;
        }
    }

    private void drawPixelFrame(Graphics2D g, int x, int y, int w, int h, Color fill, Color edge) {
        g.setColor(edge);
        g.fillRect(x, y, w, h);
        g.setColor(fill);
        g.fillRect(x + 4, y + 4, w - 8, h - 8);
        g.setColor(new Color(255, 255, 255, 24));
        g.drawLine(x + 6, y + 6, x + w - 7, y + 6);
    }

    private void drawButton(Graphics2D g, int x, int y, int w, String label, boolean primary) {
        Color edge = primary ? new Color(117, 79, 38) : new Color(20, 25, 28);
        Color fill = primary ? new Color(151, 104, 49) : new Color(54, 64, 66);
        drawPixelFrame(g, x, y, w, 48, fill, edge);
        g.setFont(PIXEL_SUB);
        g.setColor(primary ? new Color(255, 235, 188) : TEXT);
        int tw = g.getFontMetrics().stringWidth(label);
        g.drawString(label, x + (w - tw) / 2, y + 30);
    }

    public void render(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        // Fundo ilustrado em camadas, evitando o aspecto de janela/formulario.
        g.setColor(new Color(16, 25, 29));
        g.fillRect(0, 0, 1120, 560);
        g.setColor(new Color(25, 43, 43));
        for (int i = 0; i < 1120; i += 48) g.fillRect(i, 0, 1, 560);
        for (int i = 0; i < 560; i += 48) g.fillRect(0, i, 1120, 1);
        g.setColor(new Color(9, 14, 17, 130));
        g.fillRect(0, 0, 1120, 560);

        // Moldura principal com acabamento de madeira/metal.
        drawPixelFrame(g, 58, 28, 1004, 504, PANEL, new Color(11, 15, 17));
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(2));
        g.drawRect(68, 38, 984, 484);
        g.setStroke(new BasicStroke(1));

        g.setFont(PIXEL_TITLE);
        g.setColor(GOLD_LIGHT);
        g.drawString("NOVA JORNADA", 100, 88);
        g.setFont(PIXEL_BODY);
        g.setColor(MUTED);
        g.drawString("ESCOLHA ONDE SUA HISTORIA VAI COMECAR", 102, 113);
        g.setColor(new Color(104, 112, 99));
        g.drawLine(100, 132, 1020, 132);

        // Cartao de mapa.
        drawPixelFrame(g, 102, 151, 916, 276, new Color(27, 34, 37), new Color(12, 17, 19));

        loadPreview();
        int px = 250, py = 174, pw = 620, ph = 190;
        if (preview != null) {
            g.setColor(Color.BLACK);
            g.fillRect(px - 3, py - 3, pw + 6, ph + 6);
            g.drawImage(preview, px, py, pw, ph, null);
            g.setColor(new Color(10, 14, 15, 105));
            g.fillRect(px, py, pw, ph);
        } else {
            g.setColor(new Color(45, 64, 56));
            g.fillRect(px, py, pw, ph);
            g.setColor(new Color(75, 96, 68));
            for (int i = 0; i < 620; i += 32) g.fillRect(px + i, py + 20 + (i % 4) * 9, 18, 12);
        }

        // Nome e descricao ficam sobre a previa, com faixa escura para leitura.
        g.setColor(new Color(8, 12, 14, 205));
        g.fillRect(px, py + 126, pw, 64);
        g.setFont(new Font("Monospaced", Font.BOLD, 21));
        g.setColor(GOLD_LIGHT);
        g.drawString(names[selected], px + 18, py + 153);
        g.setFont(PIXEL_BODY);
        g.setColor(TEXT);
        g.drawString(descriptions[selected], px + 18, py + 176);

        // Navegacao visual.
        drawPixelFrame(g, 135, 244, 82, 58, new Color(60, 70, 68), new Color(15, 20, 21));
        g.setFont(new Font("Monospaced", Font.BOLD, 30));
        g.setColor(GOLD_LIGHT);
        g.drawString("<", 166, 282);
        drawPixelFrame(g, 903, 244, 82, 58, new Color(60, 70, 68), new Color(15, 20, 21));
        g.drawString(">", 934, 282);

        // Indicadores de paginas.
        int dotsWidth = maps.length * 18;
        int start = 560 - dotsWidth / 2;
        for (int i = 0; i < maps.length; i++) {
            g.setColor(i == selected ? GOLD_LIGHT : new Color(92, 103, 99));
            g.fillRect(start + i * 18, 391, i == selected ? 12 : 8, i == selected ? 8 : 6);
        }

        g.setFont(PIXEL_BODY);
        g.setColor(MUTED);
        g.drawString("A / D ou SETAS  -  TROCAR REGIAO", 104, 452);
        g.drawString("ENTER  -  CONFIRMAR     ESC  -  VOLTAR", 104, 474);

        drawButton(g, 610, 465, 240, "CRIAR MUNDO", true);
        drawButton(g, 870, 465, 150, "VOLTAR", false);

        // Parafusos decorativos nos cantos da moldura.
        g.setColor(new Color(130, 107, 69));
        g.fillRect(78, 48, 5, 5);
        g.fillRect(1037, 48, 5, 5);
        g.fillRect(78, 507, 5, 5);
        g.fillRect(1037, 507, 5, 5);
        g.dispose();
    }
}
