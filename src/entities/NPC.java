package entities;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import base.Game;
import world.Camera;
import world.World;

/** Sobrevivente amigavel que anda pelo mapa e conversa usando E. */
public class NPC extends Entity {
    private static final Random RANDOM=new Random();
    private final String nome, profissao;
    private int direction, think=0;
    public NPC(int x,int y,String nome,String profissao){
        super(x,y,36,52,criarSprite(profissao)); this.nome=nome; this.profissao=profissao;
        setMask(8,24,20,26); think=RANDOM.nextInt(100);
    }
    private static BufferedImage criarSprite(String profissao){
        BufferedImage image=new BufferedImage(36,52,BufferedImage.TYPE_INT_ARGB); Graphics2D g=image.createGraphics();
        Color roupa="medica".equals(profissao)?new Color(220,225,220):"agricultor".equals(profissao)?new Color(80,135,75):"comerciante".equals(profissao)?new Color(165,115,65):new Color(65,105,155);
        g.setColor(new Color(55,40,32));g.fillRect(10,43,6,9);g.fillRect(21,43,6,9);
        g.setColor(new Color(205,155,115));g.fillRect(10,3,17,17);g.setColor(new Color(75,48,32));g.fillRect(9,1,19,6);
        g.setColor(roupa);g.fillRect(7,21,23,23);g.setColor(new Color(35,35,40));g.fillRect(4,23,5,17);g.fillRect(29,23,5,17);
        g.setColor(Color.BLACK);g.fillRect(14,10,2,2);g.fillRect(22,10,2,2);g.dispose();return image;
    }
    @Override public void tick(){
        if(--think<=0){direction=RANDOM.nextInt(5);think=45+RANDOM.nextInt(100);}
        double nx=x,ny=y;if(direction==0)ny-=0.35;if(direction==1)nx+=0.35;if(direction==2)ny+=0.35;if(direction==3)nx-=0.35;
        if(direction!=4&&World.isFree((int)(nx+width/2),(int)(ny+height-5))){x=nx;y=ny;}
    }
    @Override public void render(Graphics g){
        int sx=getX()-Camera.x,sy=getY()-Camera.y;g.drawImage(sprite,sx,sy,width,height,null);
        g.setColor(new Color(255,255,255,220));g.setFont(new java.awt.Font("Arial",java.awt.Font.BOLD,10));g.drawString(nome,sx-2,sy-4);
    }
    public static boolean interactNearest(){
        if(Game.player==null||Game.npcs==null)return false;NPC nearest=null;double best=78.0;
        for(NPC npc:Game.npcs){double dx=npc.getX()-Game.player.getX(),dy=npc.getY()-Game.player.getY();double d=Math.sqrt(dx*dx+dy*dy);if(d<best){best=d;nearest=npc;}}
        if(nearest==null)return false;String fala;
        if("comerciante".equals(nearest.profissao))fala="Tenho suprimentos para trocar. Em breve abrirei minha loja.";
        else if("agricultor".equals(nearest.profissao))fala="Estou procurando sementes e ferramentas para plantar.";
        else if("medica".equals(nearest.profissao))fala="Cuide dos ferimentos e mantenha os curativos limpos.";
        else if("exploradora".equals(nearest.profissao))fala="Ouvi barulhos estranhos perto da mata. Tome cuidado!";
        else fala="Estamos tentando reconstruir um abrigo. Fique atento aos zumbis.";
        Game.ambientMessage=nearest.nome+": "+fala;Game.ambientMessageUntil=System.currentTimeMillis()+5000L;return true;
    }
}