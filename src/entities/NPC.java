package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;

import base.Game;
import world.Camera;
import world.World;

/**
 * NPCs do mundo: 30 personagens narrativos e 20 personagens de tarefas diarias.
 * E abre o dialogo; a segunda interacao aceita a missao e registra o objetivo.
 */
public class NPC extends Entity {
    private static final Random RANDOM = new Random();

    private static final String[] OBJ_TIPO = {"KILL","FRUIT","KILL","EXPLORE","FRUIT","EXPLORE","FRUIT","TALK","KILL","EXPLORE","KILL","TALK","KILL","FRUIT","FRUIT","FRUIT","EXPLORE","TALK","EXPLORE","FRUIT","TALK","EXPLORE","TALK","TALK","FRUIT","EXPLORE","KILL","EXPLORE","KILL","TALK","FRUIT","FRUIT","KILL","FRUIT","FRUIT","TALK","EXPLORE","FRUIT","FRUIT","KILL","FRUIT","TALK","EXPLORE","FRUIT","EXPLORE","TALK","FRUIT","TALK","KILL","FRUIT"};
    private static final String[] OBJ_ALVO = {"","MACA","","","UVA","","BANANA","","","","","","","MORANGO","TOMATE","MELANCIA","","","","NOZ","","","","","UVA","","","","","","BANANA","MACA","","MORANGO","UVA","","","TOMATE","MELANCIA","","BANANA","","","NOZ","","","TOMATE","","","MORANGO"};
    private static final int[] OBJ_META = {8,5,10,900,8,1200,6,3,12,1500,15,5,10,7,8,9,1800,4,2000,10,5,2200,4,4,12,2500,12,2800,15,5,10,8,6,10,10,1,1000,8,8,8,12,2,1200,10,1500,2,12,2,10,15};
    private static final String[][] CATALOGO = {
        {"Ambrósio","comerciante","O deposito foi saqueado. Ainda posso salvar o comercio desta ilha.","Recupere as caixas perdidas e encontre o mapa do antigo deposito.","Loja especial e desconto permanente."},
        {"Helena","medica","Meu abrigo esta ficando sem remedios. Cada minuto importa.","Encontre ervas medicinais e recupere o diario do meu irmao.","Kit medico e tratamento gratuito."},
        {"Tobias","ferreiro","Sem meu martelo, a forja e apenas um monte de pedras.","Recupere o martelo roubado e traga ferro para reabrir a forja.","Acesso a forja e receita de espada."},
        {"Ezequiel","cartografo","Ha uma ilha que nao aparece em nenhum mapa conhecido.","Reuna fragmentos do mapa e encontre uma bussola funcional.","Bussola e coordenadas da ilha esquecida."},
        {"Catarina","agricultor","Minhas sementes comuns nao resistirao a proxima estacao.","Traga sementes raras e fertilizante para cultivar a planta lendaria.","Sementes raras e bonus de colheita."},
        {"Bento","pescador","Meu barco sumiu durante a ultima tempestade.","Recupere o barco, prepare iscas e pesque a criatura das aguas fundas.","Vara aprimorada e barco."},
        {"Iris","inventora","O gerador do abrigo parou. Preciso de pecas antes do anoitecer.","Encontre componentes, uma bateria e pecas para reparar o gerador.","Gerador e receitas de engenharia."},
        {"Padre Miguel","guardiao da capela","A capela guarda nomes que nao podem ser esquecidos.","Recupere o livro de registros e os objetos do memorial.","Amuleto de protecao e abrigo seguro."},
        {"Valentina","cacadora","Meu irmao seguiu rastros na mata e nunca voltou.","Siga as pistas, recupere o arco e encontre o acampamento desaparecido.","Arco de cacada e habilidade de rastrear."},
        {"Gaspar","colecionador","As ruinas escondem pecas de uma estatua muito antiga.","Encontre as pecas da estatua e monte a chave das ruinas.","Detector de reliquias e acesso as ruinas."},
        {"Raul","ex-soldado","Perdi minha unidade quando o posto caiu.","Recupere os documentos militares e resgate os sobreviventes do posto.","Colete reforcado e acesso ao arsenal."},
        {"Nina","mensageira","As ilhas estao isoladas porque ninguem entrega noticias.","Entregue as cartas aos tres assentamentos e retorne com as respostas.","Bolsa de viagem e rota de transporte."},
        {"Otavio","cientista","Os zumbis reagem a certos sons. Isso pode nos salvar.","Colete amostras e recupere o equipamento para testar um emissor sonoro.","Dispositivo de distracao."},
        {"Dolores","costureira","Roupas resistentes podem salvar uma vida na mata.","Encontre tecidos e conserte a maquina de costura abandonada.","Oficina de roupas e vestimenta especial."},
        {"Damiao","lenhador","A serraria esta parada e o abrigo precisa de madeira.","Reuna troncos, recupere a serra e reative a serraria.","Serraria e projetos de construcao."},
        {"Mirela","alquimista","Algumas flores e fungos escondem propriedades raras.","Traga flores raras e cogumelos para preparar um antidoto.","Bancada de alquimia e pocoes."},
        {"Samuel","guardiao da ponte","A ponte caiu e os assentamentos ficaram separados.","Reuna tabuas, limpe a margem e reconstrua a passagem.","Ponte liberada e escudo reforcado."},
        {"Cecilia","sobrevivente","Deixei minhas lembrancas num abrigo que ninguem conhece.","Encontre a fita, a fotografia e a entrada do abrigo secreto.","Abrigo secreto e melhoria de moral."},
        {"Edgar","mecanico naval","Sem motor, nenhum barco atravessa o nevoeiro.","Recupere o motor e as pecas necessarias para reparar a embarcacao.","Barco motorizado e novas rotas."},
        {"Bruna","fermentadora","O inverno esta chegando e precisamos conservar comida.","Encontre as paginas do livro e os ingredientes para um banquete.","Bancada de conservas e alimentos especiais."},
        {"Afonso","pastor","Os animais se espalharam quando os portoes foram abertos.","Reuna o rebanho e reconstrua as cercas do pasto.","Sistema de criacao animal."},
        {"Yara","exploradora de cavernas","Uma passagem subterranea pode ligar os dois vales.","Leve tochas e cordas, explore a caverna e sinalize a passagem.","Lanterna reforcada e acesso a caverna."},
        {"Vicente","juiz dos sobreviventes","Alguem esta roubando os mantimentos do abrigo.","Investigue as pistas, recolha evidencias e descubra quem roubou os suprimentos.","Reputacao no conselho e acesso ao conselho."},
        {"Lucio","musico errante","As pessoas esqueceram como e viver sem medo.","Recupere instrumentos e organize uma apresentacao no assentamento.","Musica no abrigo e bonus de moral."},
        {"Frederico","banqueiro","As trocas estao confusas e moedas desapareceram.","Recupere os livros-caixa e reabra o posto de cambio.","Banco e sistema de cambio."},
        {"Aurora","guardia do farol","O farol apagado deixa os barcos a deriva durante a noite.","Encontre as lentes e combustivel para reativar o farol.","Farol ativo e rota maritima segura."},
        {"Nestor","coveiro","Ha movimento sob os tumulos antigos.","Encontre o diario perdido e investigue a infestacao subterranea.","Acesso a cripta e revelacao da historia local."},
        {"Samuelina","engenheira de pontes","Tenho os calculos, mas faltam materiais para a travessia.","Recupere as plantas e entregue materiais para construir a passagem elevada.","Projetos de pontes e construcoes."},
        {"Icaro","sobrevivente misterioso","O laboratorio descobriu algo sobre a infeccao. Nao sei se devo contar.","Encontre os relatorios e decida o destino da instalacao experimental.","Protecao contra infeccao e acesso a instalacao."},
        {"Morgana","rainha dos corvos","Os corvos estao evitando uma regiao inteira da ilha.","Investigue os ninhos, recolha penas marcadas e descubra o que afugenta as aves.","Corvo companheiro e reconhecimento de area."},
        {"Pedro","lenhador","Preciso de madeira para reforcar o telhado.","Entregue 20 unidades de madeira.","Moedas e materiais de construcao.","D"},
        {"Rosa","cozinheira","A cozinha comunitaria esta sem ingredientes.","Entregue 10 carnes e 5 vegetais.","Refeicao preparada e moedas.","D"},
        {"Marcos","rastreador","Lobos estao rondando o caminho do abrigo.","Derrote 4 lobos e traga 2 peles.","Moedas e couro.","D"},
        {"Elisa","florista","Quero decorar a praca para animar o assentamento.","Entregue 12 flores.","Moedas e sementes.","D"},
        {"Gilberto","minerador","A oficina precisa de materia-prima.","Entregue 15 pedras e 5 minerios de ferro.","Moedas e ferramentas.","D"},
        {"Tiago","carteiro","Uma encomenda precisa chegar ao outro assentamento.","Entregue o pacote ao NPC indicado e volte para confirmar.","Moedas e reputacao.","D"},
        {"Joana","zeladora","O caminho principal esta cheio de entulho.","Remova 8 obstaculos do caminho.","Moedas e acesso facilitado.","D"},
        {"Orlando","criador de aves","Preciso abastecer a feira com ovos frescos.","Entregue 8 ovos.","Moedas e racao animal.","D"},
        {"Bianca","lavadeira","O abrigo precisa de tecidos limpos para curativos.","Entregue 6 tecidos limpos.","Moedas e tecido tratado.","D"},
        {"Renato","vigia","Zumbis estao se aproximando do portao.","Derrote 5 zumbis nas proximidades do portao.","Moedas e municao.","D"},
        {"Fabio","carpinteiro","As ferramentas da oficina estao quebradas.","Fabrique 3 machados simples.","Moedas e madeira tratada.","D"},
        {"Marta","tratadora","Os animais precisam de cuidados antes da noite.","Alimente 5 animais e entregue 3 leites.","Moedas e produtos animais.","D"},
        {"Cesar","arqueologo","As ruinas ainda guardam pequenos objetos de valor.","Encontre 3 objetos antigos nas ruinas.","Moedas e mapa de tesouro.","D"},
        {"Luana","apicultora","As colmeias estao produzindo mel novamente.","Entregue 5 potes de mel.","Moedas e cera.","D"},
        {"Sergio","barqueiro","Tenho passageiros esperando do outro lado.","Transporte 2 passageiros ou cargas de barco.","Moedas e combustivel.","D"},
        {"Patricia","entomologa","Preciso catalogar insetos da regiao.","Capture 4 tipos diferentes de insetos.","Moedas e frasco de coleta.","D"},
        {"Mauro","oleiro","A construcao do forno esta atrasada.","Produza 20 tijolos.","Moedas e materiais de construcao.","D"},
        {"Debora","jogadora","A taverna precisa de alguem que anime a mesa.","Venca 2 partidas de cartas.","Moedas e ficha de jogo.","D"},
        {"Alex","treinador","Quero testar a resistencia dos bonecos de treino.","Aplique 20 golpes nos bonecos de treinamento.","Moedas e experiencia.","D"},
        {"Valdir","sucateiro","A oficina compra qualquer metal que ainda tenha utilidade.","Entregue 10 sucatas metalicas.","Moedas e pecas mecanicas.","D"}
    };

    private final int catalogId;
    private final String nome, profissao, fala, missao, recompensa;
    private final boolean diaria;
    private boolean missaoAceita;
    private int direction, think = 0;
    private double ultimaX, ultimaY;
    private boolean iniciouRastreamento;

    public NPC(int x, int y, String nome, String profissao) {
        this(x, y, -1, nome, profissao, "Vamos reconstruir este lugar.", "Converse comigo novamente para conhecer meu pedido.", "Recompensa a combinar.", false);
    }

    public NPC(int x, int y, int catalogId) {
        this(x, y, catalogId, CATALOGO[catalogId][0], CATALOGO[catalogId][1],
             CATALOGO[catalogId][2], CATALOGO[catalogId][3], CATALOGO[catalogId][4],
             CATALOGO[catalogId].length > 5);
    }

    private NPC(int x, int y, int id, String nome, String profissao, String fala, String missao, String recompensa, boolean diaria) {
        super(x, y, 36, 52, criarSprite(profissao));
        this.catalogId = id;
        this.nome = nome;
        this.profissao = profissao;
        this.fala = fala;
        this.missao = missao;
        this.recompensa = recompensa;
        this.diaria = diaria;
        this.missaoAceita = id >= 0 && Game.player != null && Game.player.getQuestProgress().isAccepted(id);
        setMask(8, 24, 20, 26);
        think = RANDOM.nextInt(100);
    }

    public static int catalogSize() { return CATALOGO.length; }
    public int getCatalogId() { return catalogId; }
    public boolean isMissaoAceita() { return missaoAceita; }
    public void setMissaoAceita(boolean value) { missaoAceita = value; }

    private static BufferedImage criarSprite(String profissao) {
        BufferedImage image = new BufferedImage(36, 52, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        Color roupa;
        if ("medica".equals(profissao)) roupa = new Color(220,225,220);
        else if ("agricultor".equals(profissao)) roupa = new Color(80,135,75);
        else if ("comerciante".equals(profissao)) roupa = new Color(165,115,65);
        else if ("ferreiro".equals(profissao) || "minerador".equals(profissao)) roupa = new Color(95,95,110);
        else if ("cacadora".equals(profissao) || "rastreador".equals(profissao)) roupa = new Color(65,115,75);
        else roupa = new Color(65,105,155);
        g.setColor(new Color(55,40,32)); g.fillRect(10,43,6,9); g.fillRect(21,43,6,9);
        g.setColor(new Color(205,155,115)); g.fillRect(10,3,17,17);
        g.setColor(new Color(75,48,32)); g.fillRect(9,1,19,6);
        g.setColor(roupa); g.fillRect(7,21,23,23); g.fillRect(4,23,5,17); g.fillRect(29,23,5,17);
        g.setColor(Color.BLACK); g.fillRect(14,10,2,2); g.fillRect(22,10,2,2);
        g.dispose();
        return image;
    }

    private String objetivoFormatado() {
        String tipo=OBJ_TIPO[catalogId]; int meta=OBJ_META[catalogId];
        if ("KILL".equals(tipo)) return "Derrote "+meta+" zumbis."; 
        if ("FRUIT".equals(tipo)) return "Colete "+meta+" unidades de "+OBJ_ALVO[catalogId]+"."; 
        if ("EXPLORE".equals(tipo)) return "Explore "+meta+" unidades de distancia pelo mundo."; 
        return "Converse com "+meta+" NPCs diferentes."; 
    }
    public static void registerKill() {
        if(Game.player==null || Game.npcs==null)return;
        for(NPC n:Game.npcs) if(n.catalogId>=0 && n.missaoAceita && !Game.player.getQuestProgress().isCompleted(n.catalogId) && "KILL".equals(OBJ_TIPO[n.catalogId])) Game.player.getQuestProgress().addProgress(n.catalogId,1);
    }
    public static void registerCollection(String name,int amount) {
        if(Game.player==null || Game.npcs==null || name==null)return;
        String item=name.trim().toUpperCase();
        for(NPC n:Game.npcs) if(n.catalogId>=0 && n.missaoAceita && !Game.player.getQuestProgress().isCompleted(n.catalogId) && "FRUIT".equals(OBJ_TIPO[n.catalogId]) && OBJ_ALVO[n.catalogId].equals(item)) Game.player.getQuestProgress().addProgress(n.catalogId,amount);
    }
    public static void updateProgress() {
        if(Game.player==null || Game.npcs==null)return;
        for(NPC n:Game.npcs) {
            if(n.catalogId<0 || !n.missaoAceita || Game.player.getQuestProgress().isCompleted(n.catalogId))continue;
            if("EXPLORE".equals(OBJ_TIPO[n.catalogId])) {
                double px=Game.player.getX(), py=Game.player.getY();
                if(n.iniciouRastreamento) { double d=Math.abs(px-n.ultimaX)+Math.abs(py-n.ultimaY); if(d>0 && d<100) Game.player.getQuestProgress().addProgress(n.catalogId,(int)Math.round(d)); }
                n.ultimaX=px; n.ultimaY=py; n.iniciouRastreamento=true;
            }
        }
    }
    private void registrarConversaComOutroNPC() {
        if(Game.player==null || Game.npcs==null)return;
        for(NPC n:Game.npcs) if(n!=this && n.catalogId>=0 && n.missaoAceita && !Game.player.getQuestProgress().isCompleted(n.catalogId) && "TALK".equals(OBJ_TIPO[n.catalogId])) Game.player.getQuestProgress().addProgress(n.catalogId,1);
    }
    private void concluirMissao() {
        QuestProgress p=Game.player.getQuestProgress(); int id=catalogId;
        if(p.getProgress(id)<OBJ_META[id])return;
        p.complete(id); int moedas=diaria?15:40, xp=diaria?10:30;
        p.addMoedas(moedas); p.addExperience(xp); Game.player.heal(diaria?5:12);
        Game.player.stamine=Math.min(Player.maxStamine,Game.player.stamine+15);
        Game.ambientMessage=nome+": missao concluida! +"+moedas+" moedas de missao, +"+xp+" XP.";
    }
    public static void renderQuestLog(Graphics g) {
        if (Game.player == null || Game.npcs == null) return;
        QuestProgress p = Game.player.getQuestProgress();
        int active = 0;
        for (NPC n : Game.npcs) if (n.catalogId >= 0 && p.isAccepted(n.catalogId) && !p.isCompleted(n.catalogId)) active++;
        if (active == 0) return;
        int x = 14, y = 14, shown = 0;
        g.setColor(new Color(0, 0, 0, 175));
        g.fillRoundRect(x, y, 300, 24 + Math.min(3, active) * 22, 10, 10);
        g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        g.setColor(new Color(255, 220, 100));
        g.drawString("MISSOES | Moedas: " + p.getMoedas() + " | XP: " + p.getExperience(), x + 10, y + 16);
        for (NPC n : Game.npcs) {
            if (n.catalogId < 0 || !p.isAccepted(n.catalogId) || p.isCompleted(n.catalogId)) continue;
            if (shown >= 3) break;
            int id = n.catalogId;
            String tipo = "KILL".equals(OBJ_TIPO[id]) ? "Zumbis" : "FRUIT".equals(OBJ_TIPO[id]) ? OBJ_ALVO[id] : "EXPLORE".equals(OBJ_TIPO[id]) ? "Exploracao" : "Conversas";
            String line = n.nome + ": " + Math.min(p.getProgress(id), OBJ_META[id]) + "/" + OBJ_META[id] + " " + tipo;
            g.setColor(Color.WHITE);
            g.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 10));
            g.drawString(line, x + 10, y + 35 + shown * 22);
            shown++;
        }
    }
    @Override public void tick() {
        if (--think <= 0) { direction = RANDOM.nextInt(5); think = 45 + RANDOM.nextInt(100); }
        double nx=x, ny=y;
        if(direction==0) ny-=0.35; if(direction==1) nx+=0.35;
        if(direction==2) ny+=0.35; if(direction==3) nx-=0.35;
        if(direction!=4 && World.isFree((int)(nx+width/2),(int)(ny+height-5))) { x=nx; y=ny; }
    }

    @Override public void render(Graphics g) {
        int sx=getX()-Camera.x, sy=getY()-Camera.y;
        g.drawImage(sprite,sx,sy,width,height,null);
        g.setColor(new Color(255,255,255,225));
        g.setFont(new java.awt.Font("Arial",java.awt.Font.BOLD,10));
        g.drawString(nome,sx-2,sy-4);
        if (catalogId >= 0) {
            g.setColor(diaria ? new Color(255,220,90) : new Color(120,220,255));
            g.fillOval(sx+width/2-3, sy-13, 7, 7);
        }
    }

    public static boolean interactNearest() {
        if (Game.player==null || Game.npcs==null) return false;
        NPC nearest=null; double best=78.0;
        for (NPC npc:Game.npcs) {
            double dx=npc.getX()-Game.player.getX(), dy=npc.getY()-Game.player.getY();
            double d=Math.sqrt(dx*dx+dy*dy);
            if(d<best) { best=d; nearest=npc; }
        }
        if(nearest==null) return false;
        nearest.registrarConversaComOutroNPC();
        String prefix=nearest.diaria?"[DIARIA] ":"[HISTORIA] ";
        if(nearest.catalogId<0) Game.ambientMessage=nearest.nome+": "+nearest.fala;
        else {
            QuestProgress p=Game.player.getQuestProgress(); int id=nearest.catalogId;
            if(p.isCompleted(id)) {
                if(nearest.diaria && p.resetDailyIfReady(id)) {
                    nearest.missaoAceita=false;
                    Game.ambientMessage=prefix+nearest.nome+": sua tarefa diaria foi renovada. Fale comigo novamente para aceitar.";
                } else {
                    long restante=p.dailyMillisRemaining(id);
                    long horas=(restante+3599999L)/3600000L;
                    Game.ambientMessage=prefix+nearest.nome+": missao concluida. "+(nearest.diaria?"Volte em "+horas+" hora(s) para uma nova tarefa.":"Esta historia ja foi concluida.");
                }
            } else if(!nearest.missaoAceita) { nearest.missaoAceita=true; p.accept(id); Game.ambientMessage=prefix+nearest.nome+": "+nearest.fala+" OBJETIVO: "+nearest.objetivoFormatado()+" Missao aceita!"; }
            else { nearest.concluirMissao(); if(!p.isCompleted(id)) Game.ambientMessage=prefix+nearest.nome+": "+nearest.objetivoFormatado()+" Progresso: "+Math.min(p.getProgress(id),OBJ_META[id])+"/"+OBJ_META[id]+"."; }
        }
        Game.ambientMessageUntil=System.currentTimeMillis()+9000L;
        return true;
    }
}
