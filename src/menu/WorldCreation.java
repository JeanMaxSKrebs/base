package menu;
import java.awt.*; import java.awt.event.KeyEvent; import base.Game; import world.World;
public class WorldCreation {
 private final String[] maps={"INICIAL2","INICIAL","fase1","fase2","fase3","fase4","fase5"}; private int selected; private boolean confirmed,cancelled;
 public void keyPressed(int k){if(k==KeyEvent.VK_LEFT||k==KeyEvent.VK_A)selected=(selected+maps.length-1)%maps.length;else if(k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_D)selected=(selected+1)%maps.length;else if(k==KeyEvent.VK_ENTER)confirmed=true;else if(k==KeyEvent.VK_ESCAPE)cancelled=true;}
 public void mouseClicked(int x,int y){if(y>210&&y<360)selected=(selected+(x<560?maps.length-1:1))%maps.length;else if(y>420&&y<510){if(x>610)confirmed=true;else cancelled=true;}}
 public boolean isConfirmed(){return confirmed;} public boolean isCancelled(){return cancelled;}
 public void apply(){Game.ILHA=maps[selected];World.restartGame("/"+Game.ILHA+".png");}
 public void render(Graphics gg){Graphics2D g=(Graphics2D)gg.create();g.setColor(new Color(12,17,23));g.fillRect(0,0,1120,560);g.setColor(new Color(31,41,51));g.fillRoundRect(55,35,1010,490,18,18);g.setColor(new Color(255,205,91));g.setFont(new Font("Monospaced",1,30));g.drawString("CRIAR MUNDO",90,95);g.setColor(Color.WHITE);g.setFont(new Font("Monospaced",1,22));g.drawString("ESCOLHA O MAPA INICIAL",300,170);g.drawString("<",330,290);g.drawString(maps[selected],440,290);g.drawString(">",770,290);g.setFont(new Font("Monospaced",0,15));g.drawString("A/D ou SETAS: escolher mapa",350,370);g.drawString("ENTER: confirmar  |  ESC: voltar",350,400);g.setColor(new Color(140,220,160));g.drawString("[ VOLTAR ]",350,470);g.drawString("[ CRIAR MUNDO ]",650,470);g.dispose();}
}