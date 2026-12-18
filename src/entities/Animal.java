package entities;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import base.Game;
import world.Camera;
import world.World;

/** Animais selvagens que passeiam pelo mapa e fogem do jogador. */
public class Animal extends Entity {
    private static final Random RANDOM = new Random();
    private final String especie;
    private int direction;
    private int think = 0;
    private int fleeTicks = 0;

    public Animal(int x, int y, String especie) {
        super(x, y, 34, 30, criarSprite(especie));
        this.especie = especie;
        setMask(4, 5, 26, 21);
        think = RANDOM.nextInt(90);
    }

    private static BufferedImage criarSprite(String especie) {
        BufferedImage image = new BufferedImage(40, 34, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        Color body = "veado".equals(especie) ? new Color(155,100,55) : "vaca".equals(especie) ? new Color(225,225,210) : "coelho".equals(especie) ? new Color(205,195,180) : new Color(235,220,175);
        g.setColor(new Color(45,38,32)); g.fillRect(8,25,5,7); g.fillRect(27,25,5,7);
        g.setColor(body); g.fillRect(7,12,26,15); g.fillRect(25,7,11,12); g.fillRect(29,2,3,8); g.fillRect(34,3,3,7);
        if ("galinha".equals(especie)) { g.setColor(new Color(190,45,35)); g.fillRect(28,3,5,5); g.setColor(new Color(235,150,35)); g.fillRect(35,12,5,3); }
        else if ("veado".equals(especie)) { g.setColor(new Color(105,75,45)); g.fillRect(27,0,2,8); g.fillRect(24,0,2,5); g.fillRect(34,0,2,7); g.fillRect(37,0,2,5); }
        else if ("vaca".equals(especie)) { g.setColor(new Color(65,60,55)); g.fillRect(12,14,7,6); g.fillRect(27,8,4,4); }
        else { g.setColor(new Color(225,175,175)); g.fillRect(28,0,4,10); g.fillRect(34,0,4,10); }
        g.setColor(Color.BLACK); g.fillRect(34,10,2,2); g.dispose(); return image;
    }

    @Override public void tick() {
        if (Game.player == null) return;
        double dx=getX()-Game.player.getX(), dy=getY()-Game.player.getY();
        double distance=Math.sqrt(dx*dx+dy*dy);
        if (distance<150) { fleeTicks=50; direction=Math.abs(dx)>Math.abs(dy)?(dx>0?1:3):(dy>0?2:0); }
        else if (fleeTicks>0) fleeTicks--;
        else if (--think<=0) { direction=RANDOM.nextInt(4); think=35+RANDOM.nextInt(100); }
        if (fleeTicks>0 || distance>=150) move(direction,fleeTicks>0?1.8:0.55);
    }
    private void move(int dir,double speed) {
        double nx=x,ny=y;
        if(dir==0)ny-=speed; if(dir==1)nx+=speed; if(dir==2)ny+=speed; if(dir==3)nx-=speed;
        if(World.isFree((int)(nx+width/2),(int)(ny+height/2))){x=nx;y=ny;}else think=0;
    }
    @Override public void render(Graphics g){g.drawImage(sprite,getX()-Camera.x,getY()-Camera.y,width,height,null);}
    public String getEspecie(){return especie;}
}