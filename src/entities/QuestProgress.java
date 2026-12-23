package entities;
import java.io.Serializable;
/** Progresso das missoes persistido dentro do save do jogador. */
public class QuestProgress implements Serializable {
 private static final long serialVersionUID=1L;
 private final int[] progresso=new int[50];
 private final boolean[] aceitas=new boolean[50];
 private final boolean[] concluidas=new boolean[50];
 private final long[] concluidaEm=new long[50];
 private int moedas, experiencia;
 public boolean isAccepted(int id){return id>=0&&id<50&&aceitas[id];}
 public boolean isCompleted(int id){return id>=0&&id<50&&concluidas[id];}
 public int getProgress(int id){return id>=0&&id<50?progresso[id]:0;}
 public void accept(int id){if(id>=0&&id<50&&!concluidas[id])aceitas[id]=true;}
 public void addProgress(int id,int amount){if(id>=0&&id<50&&aceitas[id]&&!concluidas[id]&&amount>0)progresso[id]=Math.min(1000000,progresso[id]+amount);}
 public void complete(int id){if(id>=0&&id<50&&aceitas[id]){concluidas[id]=true;concluidaEm[id]=System.currentTimeMillis();}}
 public boolean resetDailyIfReady(int id){if(id<30||id>=50||!concluidas[id])return false;if(System.currentTimeMillis()-concluidaEm[id]<86400000L)return false;progresso[id]=0;aceitas[id]=false;concluidas[id]=false;concluidaEm[id]=0L;return true;}
 public long dailyMillisRemaining(int id){if(id<30||id>=50||!concluidas[id])return 0L;return Math.max(0L,86400000L-(System.currentTimeMillis()-concluidaEm[id]));}
 public void addMoedas(int n){moedas+=Math.max(0,n);}
 public void addExperience(int n){experiencia+=Math.max(0,n);}
 public int getMoedas(){return moedas;}
 public int getExperience(){return experiencia;}
}
