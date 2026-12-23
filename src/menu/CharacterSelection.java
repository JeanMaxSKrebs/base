package menu;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import base.Game;
import entities.CharacterProfile;

/**
 * Editor de personagem com composicao ao vivo do atlas modular perso.png.
 * Os indices do perfil selecionam variacoes de cabeca/cabelo e tintas de roupa.
 */
public class CharacterSelection {
    private final CharacterProfile profile = new CharacterProfile();
    private BufferedImage atlas;
    private BufferedImage previewSprite;
    private int selected;
    private boolean confirmed, cancelled;

    private static final String[] OPTIONS = {
        "Tipo de corpo", "Tom de pele", "Cabelo",
        "Cor do cabelo", "Cor da camisa", "Cor da calca"
    };

    private static final Color[] SHIRT_COLORS = {
        new Color(205,205,205), new Color(65,135,210), new Color(170,65,55),
        new Color(55,130,75), new Color(210,180,65), new Color(100,85,145),
        new Color(80,85,90), new Color(145,95,60)
    };
    private static final Color[] PANTS_COLORS = {
        new Color(55,85,145), new Color(75,110,175), new Color(110,75,50),
        new Color(65,105,70), new Color(65,65,70), new Color(125,105,75),
        new Color(45,55,65), new Color(120,120,120)
    };
    private static final Color[] SKIN_TINTS = {
        new Color(255,225,195), new Color(240,190,150),
        new Color(205,145,105), new Color(165,105,75),
        new Color(120,75,55), new Color(85,55,42)
    };

    public CharacterSelection() {
        try {
            java.io.InputStream in = CharacterSelection.class.getResourceAsStream("/perso.png");
            if (in != null) {
                try { atlas = ImageIO.read(in); }
                finally { in.close(); }
            }
            if (atlas == null) throw new IllegalStateException("perso.png nao foi carregado");
            rebuildPreview();
        } catch (Exception e) {
            System.err.println("Falha no atlas do personagem: " + e.getMessage());
        }
    }

    private BufferedImage crop(int x, int y, int w, int h) {
        if (atlas == null) return null;
        x = Math.max(0, Math.min(x, atlas.getWidth()-1));
        y = Math.max(0, Math.min(y, atlas.getHeight()-1));
        w = Math.max(1, Math.min(w, atlas.getWidth()-x));
        h = Math.max(1, Math.min(h, atlas.getHeight()-y));
        return atlas.getSubimage(x,y,w,h);
    }

    /** Reconstrói a prévia sempre que uma opção muda. */
    private void rebuildPreview() {
        if (atlas == null) return;
        int pw = 112, ph = 140;
        BufferedImage out = new BufferedImage(pw, ph, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = out.createGraphics();
        p.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Corpo base: frente/parado. O painel começa no canto superior esquerdo.
        BufferedImage body = crop(91, 59, 57, 69);
        int bodyW = profile.getBodyType() == 1 ? 94 : (profile.getBodyType() == 2 ? 112 : 102);
        int bodyX = (pw-bodyW)/2;
        p.drawImage(body, bodyX, 0, bodyW, ph, null);

        // Regiao do tronco e pernas recebe uma tonalidade selecionavel.
        Color shirt = SHIRT_COLORS[profile.getShirtColor()];
        p.setComposite(AlphaComposite.SrcAtop.derive(0.30f));
        p.setColor(shirt);
        p.fillRoundRect(bodyX+29, 61, bodyW-58, 35, 7, 7);
        p.setColor(PANTS_COLORS[profile.getPantsColor()]);
        p.fillRoundRect(bodyX+25, 96, bodyW-50, 37, 7, 7);
        p.setComposite(AlphaComposite.SrcOver);

        // Cabeça modular: coluna CABECA, linhas de tons/variantes.
        int headRow = Math.min(5, profile.getSkinTone());
        BufferedImage head = crop(435, 49 + headRow*59, 43, 59);
        if (head != null) p.drawImage(head, 29, 1, 54, 61, null);

        // Cabelo modular: coluna CABELO, sete estilos.
        int hairRow = Math.min(6, profile.getHairStyle());
        BufferedImage hair = crop(488, 49 + hairRow*59, 52, 59);
        if (hair != null) {
            // Cor selecionada aplicada apenas aos pixels opacos do cabelo.
            BufferedImage coloredHair = tint(hair, hairColor(profile.getHairColor()));
            p.drawImage(coloredHair, 22, -1, 68, 53, null);
        }

        p.dispose();
        previewSprite = out;
    }

    private Color hairColor(int index) {
        Color[] colors = {new Color(65,40,25), new Color(105,65,35),
            new Color(35,30,28), new Color(175,125,65),
            new Color(180,55,45), new Color(65,85,125),
            new Color(210,205,185), new Color(125,75,145)};
        return colors[index];
    }

    private BufferedImage tint(BufferedImage src, Color color) {
        BufferedImage result = new BufferedImage(src.getWidth(),src.getHeight(),BufferedImage.TYPE_INT_ARGB);
        for (int y=0;y<src.getHeight();y++) for (int x=0;x<src.getWidth();x++) {
            int argb=src.getRGB(x,y), a=(argb>>>24)&255;
            if (a<12) { result.setRGB(x,y,argb); continue; }
            Color original=new Color(argb,true);
            int r=(original.getRed()*color.getRed())/150;
            int g=(original.getGreen()*color.getGreen())/150;
            int b=(original.getBlue()*color.getBlue())/150;
            result.setRGB(x,y,(a<<24)|(Math.min(255,r)<<16)|(Math.min(255,g)<<8)|Math.min(255,b));
        }
        return result;
    }

    public void keyPressed(int keyCode) {
        if (keyCode==KeyEvent.VK_UP || keyCode==KeyEvent.VK_W) selected=(selected+OPTIONS.length-1)%OPTIONS.length;
        else if (keyCode==KeyEvent.VK_DOWN || keyCode==KeyEvent.VK_S) selected=(selected+1)%OPTIONS.length;
        else if (keyCode==KeyEvent.VK_LEFT || keyCode==KeyEvent.VK_A) changeSelected(-1);
        else if (keyCode==KeyEvent.VK_RIGHT || keyCode==KeyEvent.VK_D) changeSelected(1);
        else if (keyCode==KeyEvent.VK_ENTER) confirmed=true;
        else if (keyCode==KeyEvent.VK_ESCAPE) cancelled=true;
    }

    public void mouseClicked(int x,int y) {
        for(int i=0;i<OPTIONS.length;i++){
            int top=174+i*55;
            if(x>=475&&x<=1045&&y>=top&&y<=top+46){
                selected=i;
                if(x>=915&&x<950)changeSelected(-1);
                else if(x>=1010)changeSelected(1);
                return;
            }
        }
        if(y>=480&&y<=535){if(x>=760)confirmed=true;else if(x>=475)cancelled=true;}
    }

    private void changeSelected(int direction) {
        switch(selected){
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

    public boolean isConfirmed(){return confirmed;}
    public boolean isCancelled(){return cancelled;}
    public CharacterProfile getProfile(){return new CharacterProfile(profile);}

    public void render(Graphics graphics) {
        Graphics2D g=(Graphics2D)graphics.create();
        int w=Game.getWIDTH(),h=Game.getHEIGHT();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(12,17,23));g.fillRect(0,0,w,h);
        g.setColor(new Color(31,41,51));g.fillRoundRect(28,22,w-56,h-44,22,22);
        g.setColor(Color.WHITE);g.setFont(new Font("Arial",Font.BOLD,31));
        g.drawString("CRIAR SOBREVIVENTE",62,68);
        g.setColor(new Color(174,190,204));g.setFont(new Font("Arial",Font.PLAIN,14));
        g.drawString("A PREVIA MUDA IMEDIATAMENTE AO ALTERAR CADA OPCAO",64,94);

        g.setColor(new Color(13,20,27));g.fillRoundRect(62,119,355,390,16,16);
        g.setColor(new Color(255,205,91));g.setFont(new Font("Arial",Font.BOLD,19));
        g.drawString("PREVIA EM TEMPO REAL",88,151);
        g.setColor(new Color(40,53,64));g.fillRoundRect(112,169,255,280,14,14);
        if(previewSprite!=null)g.drawImage(previewSprite,170,184,90,220,null);
        else {g.setColor(Color.WHITE);g.drawString("Verifique res/perso.png",125,290);}
        g.setColor(new Color(190,204,216));g.setFont(new Font("Arial",Font.PLAIN,13));
        g.drawString("FRENTE / PARADO",155,475);
        g.drawString("Selecao aplicada no desenho",135,495);

        g.setColor(new Color(13,20,27));g.fillRoundRect(450,119,620,390,16,16);
        g.setColor(new Color(255,205,91));g.setFont(new Font("Arial",Font.BOLD,19));
        g.drawString("PARTES E APARENCIA",478,151);
        for(int i=0;i<OPTIONS.length;i++){
            int top=174+i*55;boolean active=i==selected;
            g.setColor(active?new Color(68,82,94):new Color(39,51,62));
            g.fillRoundRect(475,top,570,46,10,10);
            g.setColor(active?new Color(255,211,92):Color.WHITE);
            g.setFont(new Font("Arial",Font.BOLD,17));
            g.drawString((active?">  ":"   ")+OPTIONS[i],493,top+28);
            g.setColor(new Color(177,194,207));g.setFont(new Font("Arial",Font.BOLD,19));
            g.drawString("<",920,top+29);g.drawString(value(i),950,top+28);g.drawString(">",1020,top+29);
        }
        g.setColor(new Color(140,220,160));g.setFont(new Font("Arial",Font.BOLD,15));
        g.drawString("ENTER: continuar",478,493);
        g.setColor(new Color(175,190,204));g.drawString("ESC: voltar",478,518);
        g.dispose();
    }

    private String value(int i){
        switch(i){
            case 0:return profile.describeBodyType();
            case 1:return "Tom "+(profile.getSkinTone()+1);
            case 2:return new String[]{"Curto","Medio","Longo","Careca","Cacheado","Raspado","Baguncado"}[profile.getHairStyle()];
            case 3:return "Cor "+(profile.getHairColor()+1);
            case 4:return "Cor "+(profile.getShirtColor()+1);
            case 5:return "Cor "+(profile.getPantsColor()+1);
            default:return "";
        }
    }
}
