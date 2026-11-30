package com.poo2026_2;

import java.util.List;
import java.util.Map;
import java.util.Random;

import com.poo2026_2.model.Cronograma;
import com.poo2026_2.model.Entidade;
import com.poo2026_2.model.Fase;
import com.poo2026_2.model.GerenciadorDeJogo;
import com.poo2026_2.model.Instalavel;
import com.poo2026_2.model.Onda;
import com.poo2026_2.model.Tabuleiro;
import com.poo2026_2.model.TipoPersonagem;
import com.poo2026_2.model.TipoZumbi;
import com.poo2026_2.model.Tiro;
import com.poo2026_2.model.utilizaveis.Cafe;
import com.poo2026_2.model.utilizaveis.Cafeteira;
import com.poo2026_2.model.utilizaveis.Daniel;
import com.poo2026_2.model.utilizaveis.Fabricio;
import com.poo2026_2.model.utilizaveis.Glaucia;
import com.poo2026_2.model.utilizaveis.Lucas;
import com.poo2026_2.model.utilizaveis.Marcus;
import com.poo2026_2.model.utilizaveis.Nacif;
import com.poo2026_2.model.utilizaveis.Philipe;
import com.poo2026_2.model.zumbis.Calouro;
import com.poo2026_2.model.zumbis.Formando;
import com.poo2026_2.model.zumbis.Trote;
import com.poo2026_2.model.zumbis.Viciado;
import com.poo2026_2.model.zumbis.Zumbi;

public class TesteSistema {

    private static final double DELTA = 1e-9;

    private static int total = 0;
    private static int falhas = 0;

    private static void verificar(boolean condicao, String descricao) {
        total++;
        if (condicao) {
            System.out.println("  [OK]    " + descricao);
        } else {
            falhas++;
            System.out.println("  [FALHA] " + descricao);
        }
    }

    private static void verificarIgual(double esperado, double obtido, String descricao) {
        verificar(Math.abs(esperado - obtido) < DELTA, descricao + " (esperado " + esperado + ", obtido " + obtido + ")");
    }

    private static void verificarExcecao(Class<? extends Throwable> tipo, Runnable acao, String descricao) {
        total++;
        try {
            acao.run();
            falhas++;
            System.out.println("  [FALHA] " + descricao + " (nenhuma excecao lancada)");
        } catch (Throwable t) {
            if (tipo.isInstance(t)) {
                System.out.println("  [OK]    " + descricao + " -> " + tipo.getSimpleName());
            } else {
                falhas++;
                System.out.println("  [FALHA] " + descricao + " (lancou " + t.getClass().getSimpleName() + ")");
            }
        }
    }

    private static void secao(String titulo) {
        System.out.println("\n--- " + titulo + " ---");
    }

    private static GerenciadorDeJogo novoJogo(int cafeInicial) {
        return new GerenciadorDeJogo(new Fase(1, "Teste", cafeInicial), new Tabuleiro(5, 9));
    }

    // main
    public static void main(String[] args) {
        System.out.println("=== TESTE DO SISTEMA: Professores vs Zumbiversitarios ===");

        testarEntidade();
        testarTabuleiro();
        testarInstalacaoESaldo();
        testarCafeteira();
        testarProfessores();
        testarZumbis();
        testarEfeitosDeStatus();
        testarFaseOndaCronograma();
        testarTipoZumbi();
        testarTiroAtual();
        testarTabuleiroLimpar();
        testarTipoPersonagem();

        System.out.println("\n====================================");
        System.out.println("Total de verificacoes: " + total);
        System.out.println("Aprovadas: " + (total - falhas));
        System.out.println("Falhas: " + falhas);
        System.out.println(falhas == 0 ? "TODOS OS TESTES FORAM APROVADOS!" : "HA TESTES COM FALHA.");
        System.out.println("====================================");

        if (falhas > 0) {
            System.exit(1);
        }
    }

    // testes 

    private static void testarEntidade() {
        secao("ENTIDADE (vida e dano)");

        Entidade e = new Entidade(100, 2, 3) { };
        verificar(e.getVida() == 100 && e.getLinha() == 2 && e.getColuna() == 3, "Entidade guarda vida e posicao");

        e.receberDano(30);
        verificar(e.getVida() == 70, "Dano de 30 reduz a vida para 70");

        e.receberDano(500);
        verificar(e.getVida() == 0 && !e.estaVivo(), "Dano maior que a vida deixa 0 e morre");

        verificarExcecao(IllegalArgumentException.class, () -> new Entidade(-1, 0, 0) { }, "Vida negativa no construtor");
        verificarExcecao(IllegalArgumentException.class, () -> new Entidade(10, 0, 0) { }.receberDano(-1), "Dano negativo");
    }

    private static void testarTabuleiro() {
        secao("TABULEIRO");

        Tabuleiro t = new Tabuleiro(5, 9);
        Daniel daniel = new Daniel(0, 0);

        verificar(!t.estaOcupada(0, 0), "Tabuleiro novo esta vazio");
        verificar(t.instalarProfessor(daniel, 2, 4), "Instala professor em casa livre");
        verificar(t.getOcupante(2, 4) == daniel, "Ocupante da casa e o professor instalado");
        verificar(daniel.getLinha() == 2 && daniel.getColuna() == 4, "Professor recebe a posicao da casa");
        verificar(!t.instalarProfessor(new Marcus(0, 0), 2, 4), "Nao instala em casa ocupada");
        verificar(!t.instalarProfessor(new Daniel(0, 0), -1, 0), "Nao instala em linha -1");
        verificar(!t.instalarProfessor(new Daniel(0, 0), 0, 9), "Nao instala alem da ultima coluna");
        verificar(!t.instalar(null, 0, 0), "Nao instala objeto nulo");
        verificar(!t.instalar(new Entidade(10, 0, 0) { }, 0, 0), "Nao instala tipo nao permitido");
        verificar(t.removerProfessor(2, 4) == daniel, "Remove e devolve o professor");
        verificar(!t.estaOcupada(2, 4), "Casa fica livre depois de remover");

        Cafeteira cafeteira = new Cafeteira(100, 0, 0, 25, 24.0);
        t.instalar(cafeteira, 0, 0);
        verificar(t.removerProfessor(0, 0) == null && t.getOcupante(0, 0) == cafeteira, "removerProfessor nao tira uma cafeteira");
        verificar(t.getCafeteiras().size() == 1 && t.getProfessores().isEmpty(), "Listas de cafeteiras e professores sao separadas");

        verificarExcecao(IllegalArgumentException.class, () -> new Tabuleiro(0, 9), "Tabuleiro com 0 linhas");
    }

    private static void testarInstalacaoESaldo() {
        secao("INSTALACAO E SALDO DE CAFE");

        GerenciadorDeJogo jogo = novoJogo(200);
        verificar(jogo.getCafe() == 200, "Comeca com o cafe inicial da fase");

        verificar(jogo.adicionarProfessor(new Daniel(0, 0), 0, 0), "Instala Daniel com cafe suficiente");
        verificar(jogo.getCafe() == 100, "Daniel custa 100 cafes");

        int antes = jogo.getCafe();
        verificar(!jogo.adicionarProfessor(new Daniel(0, 0), 0, 0), "Casa ocupada: nao instala");
        verificar(jogo.getCafe() == antes, "Casa ocupada: nao cobra");

        verificar(!jogo.adicionarProfessor(new Daniel(0, 0), -1, 0), "Posicao invalida: nao instala");
        verificar(jogo.getCafe() == antes, "Posicao invalida: nao cobra");

        verificar(!jogo.adicionarProfessor(new Marcus(0, 0), 1, 0), "Sem cafe (Marcus custa 150): nao instala");
        verificar(jogo.getCafe() == antes, "Sem cafe: saldo preservado");

        jogo.adicionarCafe(50);
        verificar(jogo.getCafe() == 150, "adicionarCafe soma ao saldo");
        verificar(jogo.podePagar(150) && !jogo.podePagar(151), "podePagar compara com o saldo");
        verificarExcecao(IllegalArgumentException.class, () -> jogo.adicionarCafe(0), "adicionarCafe(0)");
        verificarExcecao(IllegalArgumentException.class, () -> jogo.adicionarCafe(-5), "adicionarCafe(-5)");

        jogo.removerDoPiso(0, 0);
        verificar(jogo.getOcupante(0, 0) == null, "removerDoPiso libera a casa");

        verificarExcecao(IllegalArgumentException.class, () -> new GerenciadorDeJogo(null, new Tabuleiro(5, 9)), "Fase nula");
        verificarExcecao(IllegalArgumentException.class, () -> new GerenciadorDeJogo(new Fase(1, "X", 0), null), "Tabuleiro nulo");
    }

    private static void testarCafeteira() {
        secao("CAFETEIRA E CAFE");

        GerenciadorDeJogo jogo = novoJogo(100);
        Cafeteira c = new Cafeteira(100, 1, 0, 25, 1.0);
        verificar(jogo.adicionarCafeteira(c, 1, 0), "Instala a cafeteira");
        verificar(jogo.getCafe() == 50, "Cafeteira custa 50 cafes");

        verificar(!c.podeProduzir(0.5), "Nao produz antes do intervalo");
        verificar(c.podeProduzir(0.5), "Produz ao completar o intervalo");
        verificar(!c.podeProduzir(0.5), "Relogio reinicia depois de produzir");
        verificar(c.produzirCafe().getQuantidade() == 25, "Cafe produzido traz 25");

        Cafe cafe = new Cafe(25, 0, 0, 1.0);
        verificar(cafe.atualizar(0.5), "Cafe ainda disponivel apos 0,5 s");
        verificar(!cafe.atualizar(0.5), "Cafe expira apos 1 s");

        verificarExcecao(IllegalArgumentException.class, () -> new Cafeteira(100, 0, 0, 0, 1.0), "Cafe por ciclo 0");
        verificarExcecao(IllegalArgumentException.class, () -> new Cafeteira(100, 0, 0, 25, 0.0), "Intervalo 0");
        verificarExcecao(IllegalArgumentException.class, () -> new Cafeteira(-1, 0, 0, 25, 1.0), "Vida negativa");
    }

    private static void testarProfessores() {
        secao("PROFESSORES (cadencia, tiros, polimorfismo)");

        Daniel daniel = new Daniel(0, 0);
        verificar(daniel.getVida() == 300, "Professor comum tem 300 de vida");
        verificar(!daniel.podeAtacar(), "Daniel recem-instalado ainda carrega");
        daniel.atualizarTempo(2.0);
        verificar(daniel.podeAtacar(), "Daniel pode atacar depois da cadencia");
        List<Tiro> tiros = daniel.atacar();
        verificar(tiros.size() == 1 && tiros.get(0).getDano() == 20, "Daniel dispara 1 tiro de dano 20");
        verificar(!daniel.podeAtacar(), "Carga reinicia depois do disparo");

        Marcus marcus = new Marcus(0, 0);
        verificar(marcus.getVida() == 4000 && !marcus.atira(), "Marcus: 4000 de vida e nao atira");
        verificarExcecao(UnsupportedOperationException.class, marcus::criarTiro, "Marcus nao cria tiro");

        Zumbi alvo = new Calouro(0);
        new Philipe(0, 0).criarTiro().atingir(alvo);
        verificar(alvo.getVida() == 180, "Tiro do Philipe causa 20 de dano");
        verificar(alvo.estaLento(), "Tiro do Philipe deixa o zumbi lento");
        verificarIgual(Zumbi.VELOCIDADE_PADRAO * 0.5, alvo.getVelocidadeEfetiva(), "Velocidade efetiva com lentidao");

        Glaucia glaucia = new Glaucia(0, 0);
        Zumbi vizinho = new Calouro(1);
        vizinho.setPosicaoX(2.0);
        Zumbi longe = new Calouro(0);
        longe.setPosicaoX(5.0);
        Zumbi outraLinha = new Calouro(2);
        outraLinha.setPosicaoX(1.0);
        glaucia.incendiar(List.of(vizinho, longe, outraLinha), 9);
        verificar(vizinho.getVida() == 155 && vizinho.estaQueimando(), "Cone da Glaucia atinge linha vizinha");
        verificar(longe.getVida() == 200, "Cone nao alcanca zumbi distante");
        verificar(outraLinha.getVida() == 200, "Cone nao alcanca linha a 2 de distancia");

        Fabricio fabricio = new Fabricio(2, 0);
        Zumbi primeiro = new Calouro(2);
        primeiro.setPosicaoX(1.0);
        Zumbi atras = new Calouro(2);
        atras.setPosicaoX(3.0);
        Zumbi lado = new Calouro(3);
        lado.setPosicaoX(4.0);
        Zumbi fora = new Calouro(0);
        fora.setPosicaoX(1.0);
        List<Zumbi> alvos = fabricio.escolherAlvos(List.of(atras, primeiro, lado, fora), 9);
        verificar(alvos.size() == 2 && alvos.get(0) == primeiro && alvos.get(1) == lado, "Laser mira o primeiro zumbi de cada linha ao alcance");
        fabricio.aplicarLaser(alvos, 1.0);
        verificar(primeiro.getVida() == 200 - 46 && atras.getVida() == 200, "Laser causa ~46 de dano por segundo so nos alvos");

        Nacif nacif = new Nacif(1, 1);
        verificar(!nacif.estaArmada(), "Nacif recem-colocado nao esta armado");
        nacif.atualizarTempo(Nacif.TEMPO_ATE_EXPLODIR);
        verificar(nacif.estaArmada(), "Nacif arma depois de 2 s");
        Nacif desarmado = new Nacif(1, 1);
        Zumbi z = new Calouro(1);
        z.setPosicaoX(1.0);
        verificar(desarmado.explodir(List.of(z), 9).isEmpty() && z.estaVivo(), "Nacif desarmado nao explode");

        Lucas lucas = new Lucas(0, 3);
        Zumbi perto = new Calouro(0);
        perto.setPosicaoX(3.5);
        lucas.agir(List.of(perto));
        verificar(lucas.estaGolpeando(), "Lucas golpeia zumbi ao alcance");
        verificarIgual(17.0, lucas.getTempoRestanteDeCarga(), "Recarga do Lucas depois do golpe");
        Lucas lucas2 = new Lucas(0, 3);
        Zumbi outra = new Calouro(1);
        outra.setPosicaoX(3.5);
        lucas2.agir(List.of(outra));
        verificar(!lucas2.estaGolpeando(), "Lucas ignora zumbi de outra linha");

        List<Instalavel> loja = List.of(new Daniel(0, 0), new Marcus(0, 0), new Cafeteira(100, 0, 0, 25, 24.0));
        int soma = 0;
        for (Instalavel i : loja) {
            soma += i.getCustoCafe();
        }
        verificar(soma == 300, "Instalavel: custos somados pela interface (100 + 150 + 50)");

        verificarExcecao(IllegalArgumentException.class, () -> new Tiro(0, 0, 1.0, 0, "", "x", ""), "Tiro com dano 0");
        verificarExcecao(IllegalArgumentException.class, () -> new Tiro(0, 0, 0.0, 10, "", "x", ""), "Tiro com velocidade 0");
    }

    private static void testarZumbis() {
        secao("ZUMBIS (movimento, mordida, Viciado)");

        Zumbi z = new Calouro(0);
        z.setPosicaoX(8.0);
        z.mover(1.0);
        verificarIgual(8.0 - Zumbi.VELOCIDADE_PADRAO, z.getPosicaoX(), "Zumbi anda para a esquerda");
        double x = z.getPosicaoX();
        z.iniciarAtaque();
        z.mover(1.0);
        verificarIgual(x, z.getPosicaoX(), "Zumbi atacando nao anda");

        verificarIgual(Zumbi.VELOCIDADE_PADRAO * 2.5, new Trote(0).getVelocidade(), "Trote anda 2,5x mais rapido");

        Zumbi mordedor = new Calouro(0);
        Daniel vitima = new Daniel(0, 0);
        verificar(mordedor.atacar(vitima, 0.0) && vitima.getVida() == 200, "Primeira mordida e imediata (-100)");
        verificar(!mordedor.atacar(vitima, 0.5) && vitima.getVida() == 200, "Sem mordida antes de 1 s");
        verificar(mordedor.atacar(vitima, 0.5) && vitima.getVida() == 100, "Segunda mordida apos 1 s");

        Marcus tanque = new Marcus(0, 0);
        new Formando(0).atacar(tanque, 0.0);
        verificar(tanque.estaVivo(), "Formando mata ate o Marcus em uma mordida");

        Viciado v = new Viciado(0);
        verificar(v.getVida() == 550, "Viciado: 300 de corpo + 250 de telefone");
        v.receberDano(200);
        verificar(!v.estaEstressado(), "Viciado com telefone nao esta estressado");
        v.receberDano(50);
        verificar(v.estaEstressado(), "Viciado estressa quando o telefone quebra");
        verificarIgual(Zumbi.VELOCIDADE_PADRAO * 2.5, v.getVelocidade(), "Viciado estressado: 2,5x mais rapido");
        verificarIgual(0.5, v.getIntervaloAtaque(), "Viciado estressado morde a cada 0,5 s");
        v.receberDano(10);
        verificarIgual(Zumbi.VELOCIDADE_PADRAO * 2.5, v.getVelocidade(), "Bonus de velocidade so uma vez");
    }

    private static void testarEfeitosDeStatus() {
        secao("EFEITOS DE STATUS");

        Zumbi lento = new Calouro(0);
        lento.aplicarLentidao(0.5, 2.0);
        lento.mover(2.0);
        verificar(!lento.estaLento(), "Lentidao expira");
        verificarExcecao(IllegalArgumentException.class, () -> new Calouro(0).aplicarLentidao(1.5, 1.0), "Lentidao 150%");
        verificarExcecao(IllegalArgumentException.class, () -> new Calouro(0).aplicarLentidao(0.5, 0.0), "Lentidao sem duracao");

        Zumbi queimado = new Calouro(0);
        queimado.aplicarQueimadura(10.0, 2.0);
        queimado.mover(1.0);
        verificar(queimado.getVida() == 190, "Queimadura: -10 no 1o segundo");
        queimado.mover(1.0);
        verificar(queimado.getVida() == 180 && !queimado.estaQueimando(), "Queimadura: -10 no 2o segundo e acaba");
        queimado.mover(1.0);
        verificar(queimado.getVida() == 180, "Sem queimadura, sem dano");
        verificarExcecao(IllegalArgumentException.class, () -> new Calouro(0).aplicarQueimadura(0, 1.0), "Queimadura sem dano");

        Zumbi paralisado = new Calouro(0);
        Daniel alvo = new Daniel(0, 0);
        paralisado.setPosicaoX(8.0);
        paralisado.aplicarParalisia(2.0);
        paralisado.mover(1.0);
        verificarIgual(8.0, paralisado.getPosicaoX(), "Paralisado nao anda");
        verificar(!paralisado.atacar(alvo, 5.0) && alvo.getVida() == 300, "Paralisado nao morde");
    }

    private static void testarFaseOndaCronograma() {
        secao("FASE, ONDA E CRONOGRAMA");

        verificarExcecao(IllegalArgumentException.class, () -> new Fase(0, "X", 100), "Fase numero 0");
        verificarExcecao(IllegalArgumentException.class, () -> new Fase(1, "  ", 100), "Fase sem nome");
        verificarExcecao(IllegalArgumentException.class, () -> new Fase(1, "X", -1), "Fase com cafe negativo");

        Fase fase = new Fase(1, "Calourada", 150);
        verificar(!fase.estaConcluida(), "Fase sem cronograma nao esta concluida");
        verificarExcecao(IllegalStateException.class, fase::getCronograma, "Consultar cronograma ausente");

        fase.adicionarProfessorDisponivel(Daniel.class);
        fase.adicionarProfessorDisponivel(Marcus.class);
        fase.removerProfessorDisponivel(Marcus.class);
        verificar(fase.getProfessorDisponiveis().size() == 1, "Adicionar e remover professor disponivel");
        verificarExcecao(UnsupportedOperationException.class, () -> fase.getProfessorDisponiveis().add(Daniel.class), "Lista de disponiveis e imutavel");

        Onda onda = new Onda("Onda 1", 1.0, 1.0, false, List.of(TipoZumbi.CALOURO, TipoZumbi.TROTE));
        Cronograma c = Cronograma.deOndas(List.of(onda));
        verificar(c.getQuantidadeDeZumbis() == 2, "Cronograma tem 2 zumbis");
        verificar(c.avancar(0.5).isEmpty(), "Nenhum zumbi em 0,5 s");
        verificar(c.avancar(0.5).equals(List.of(TipoZumbi.CALOURO)), "Calouro nasce em 1 s");
        verificar(c.avancar(1.0).equals(List.of(TipoZumbi.TROTE)), "Trote nasce em 2 s");
        verificar(c.estaConcluido(), "Cronograma conclui no ultimo zumbi");
        c.reiniciar();
        verificar(!c.estaConcluido(), "Cronograma reinicia");

        fase.setCronograma(Cronograma.deOndas(List.of(onda)));
        fase.getCronograma().avancar(100);
        verificar(fase.estaConcluida(), "Fase conclui quando o cronograma conclui");

        Onda o2 = new Onda("O", 10.0, 2.0, true, List.of(TipoZumbi.CALOURO, TipoZumbi.CALOURO, TipoZumbi.TROTE));
        verificarIgual(16.0, o2.getFim(), "Onda: fim = inicio + n * passo");
        verificar(o2.getResumoEmTexto().equals("2x Calouro, 1x Trote"), "Onda: resumo em texto");

        List<TipoZumbi> um = List.of(TipoZumbi.CALOURO);
        verificarExcecao(IllegalArgumentException.class, () -> new Onda(" ", 0, 1, false, um), "Onda sem nome");
        verificarExcecao(IllegalArgumentException.class, () -> new Onda("A", 0, 0, false, um), "Onda com passo 0");
        verificarExcecao(IllegalArgumentException.class, () -> new Onda("A", 0, 1, false, List.of()), "Onda vazia");
        verificarExcecao(IllegalArgumentException.class, () -> Cronograma.deOndas(List.of()), "Cronograma sem ondas");

        Cronograma continuo = Cronograma.continuo(0, 10, 2, Map.of(TipoZumbi.CALOURO, 1), new Random(1));
        verificar(continuo.getQuantidadeDeZumbis() == 5, "Cronograma continuo: 10 s / 2 s = 5 zumbis");
        verificarExcecao(IllegalArgumentException.class, () -> Cronograma.continuo(0, 10, 2, Map.of(TipoZumbi.CALOURO, 0), new Random(1)), "Cronograma continuo com pesos zerados");
    }

    private static void testarTipoZumbi() {
        secao("TIPOZUMBI (leitura do niveis.json)");

        verificar(TipoZumbi.deTexto("CALOURO_BLINDADO") == TipoZumbi.CALOURO_BLINDADO, "Nome em maiusculas com _");
        verificar(TipoZumbi.deTexto("calouroblindado") == TipoZumbi.CALOURO_BLINDADO, "Nome em minusculas");
        verificar(TipoZumbi.deTexto("Calouro Blindado") == TipoZumbi.CALOURO_BLINDADO, "Nome com espaco");
        verificarExcecao(IllegalArgumentException.class, () -> TipoZumbi.deTexto("DRAGAO"), "Tipo desconhecido");

        Zumbi criado = TipoZumbi.VICIADO.getCriador().apply(1);
        verificar(criado instanceof Viciado && criado.getLinha() == 1, "Criador gera Viciado na linha pedida");
    }

    private static void testarTiroAtual() {
        secao("TIRO (movimento, impacto e desativacao)");

        Tiro tiro = new Tiro(2.0, 1.0, 3.0, 25, "sprite", "efeito", "som");
        tiro.mover(2.0);
        verificarIgual(8.0, tiro.getX(), "Tiro avanca velocidade x tempo");
        verificarIgual(1.0, tiro.getY(), "Movimento horizontal preserva Y");

        Calouro alvo = new Calouro(1);
        int vidaAntes = alvo.getVida();
        tiro.atingir(alvo);
        verificar(alvo.getVida() == vidaAntes - 25, "Tiro aplica dano ao alvo");
        verificar(!tiro.isAtivo(), "Tiro fica inativo depois de atingir");

        Tiro semAlvo = new Tiro(0, 0, 1.0, 10, "", "", "");
        semAlvo.desativar();
        verificar(!semAlvo.isAtivo(), "Desativar tiro altera estado para inativo");

        Tiro comEfeito = new Tiro(0, 0, 1.0, 10, "", "", "", z -> z.aplicarLentidao(0.5, 2.0));
        Calouro alvoComEfeito = new Calouro(0);
        comEfeito.atingir(alvoComEfeito);
        verificar(alvoComEfeito.estaLento(), "Tiro executa efeito adicional ao atingir zumbi");

        verificarExcecao(IllegalArgumentException.class, () -> new Tiro(0, 0, -1.0, 10, "", "", ""), "Tiro com velocidade negativa");
        verificarExcecao(IllegalArgumentException.class, () -> new Tiro(0, 0, 1.0, -1, "", "", ""), "Tiro com dano negativo");
    }

    private static void testarTabuleiroLimpar() {
        secao("TABULEIRO (limpar)");

        Tabuleiro tabuleiro = new Tabuleiro(3, 4);
        tabuleiro.instalarProfessor(new Daniel(0, 0), 0, 0);
        tabuleiro.instalar(new Cafeteira(100, 0, 0, 20, 5.0), 2, 3);

        verificar(tabuleiro.getProfessores().size() == 1, "Tabuleiro lista professor instalado");
        verificar(tabuleiro.getCafeteiras().size() == 1, "Tabuleiro lista cafeteira instalada");

        tabuleiro.limpar();
        verificar(!tabuleiro.estaOcupada(0, 0) && !tabuleiro.estaOcupada(2, 3), "limpar remove todos os ocupantes");
        verificar(tabuleiro.getProfessores().isEmpty() && tabuleiro.getCafeteiras().isEmpty(), "Listas ficam vazias depois de limpar");
    }

    private static void testarTipoPersonagem() {
        secao("TIPO PERSONAGEM (catalogo e criacao)");

        for (TipoPersonagem tipo : TipoPersonagem.values()) {
            Entidade criada = tipo.criar(1, 2);
            verificar(criada != null, "TipoPersonagem cria entidade: " + tipo.name());
            verificar(criada.getLinha() == 1 && criada.getColuna() == 2, "Entidade criada recebe posicao: " + tipo.name());
            verificar(tipo.getNomeExibicao() != null && !tipo.getNomeExibicao().isBlank(), "Tipo tem nome de exibicao: " + tipo.name());
            verificar(tipo.getQuantidadeDeFrames() > 0, "Tipo tem quantidade de frames positiva: " + tipo.name());
        }
    }
}