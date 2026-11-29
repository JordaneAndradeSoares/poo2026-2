package com.poo2026_2.model.zumbis;

import java.util.Random;

/**
 * Chefe gigante: ocupa 3 linhas de uma vez, anda bem devagar e, de tempos em
 * tempos, troca de linha (aviso tremendo, depois desliza).
 *
 * getLinha() e a linha do CENTRO. Com 5 linhas no tabuleiro o centro so pode
 * ser a 1, 2 ou 3 (0-based), cobrindo 0-2, 1-3 ou 2-4.
 *
 * @author thoma
 */
public class Doutorando extends Zumbi {

    // ---- ajuste fino ----
    public static final int VIDA = 20000;
    public static final double VELOCIDADE = 0.07;     // colunas por segundo
    private static final int TAMANHO = 3;
    private static final int LINHAS_PADRAO = 5;

    private static final double TROCA_MIN = 6.0;      // segundos parado numa linha
    private static final double TROCA_MAX = 10.0;
    private static final double DURACAO_AVISO = 1.0;  // treme antes de trocar
    private static final double DURACAO_DESLIZE = 1.5;

    private enum Estado { NORMAL, AVISANDO, DESLIZANDO }

    private final Random sorteio = new Random();
    private int totalLinhas = LINHAS_PADRAO;
    private Estado estado = Estado.NORMAL;
    private double tempoParaTrocar;
    private double decorrido;
    private int linhaOrigem;
    private int linhaDestino;
    private boolean jaTrocouLogica;
    private double linhaVisual;

    public Doutorando(int linha) {
        super(VIDA, centrar(linha, LINHAS_PADRAO), VELOCIDADE, DANO_HITKILL);
        this.linhaVisual = getLinha();
        this.tempoParaTrocar = sortearEspera();

        // chefe: imune a controle (gelo do Philipe = lentidao, stun da Thais = paralisia)
        setImuneLentidao(true);
        setImuneParalisia(true);
        setImuneEmpurrao(true); // o boop do professor nao move o chefe
        // setImuneQueimadura(true); // descomente se a queimadura da Glaucia tambem nao deve pegar
    }

    /** Linha do centro valida: o corpo (3 linhas) tem que caber no tabuleiro. */
    private static int centrar(int linha, int totalLinhas) {
        int margem = (TAMANHO - 1) / 2;
        return Math.max(margem, Math.min(linha, totalLinhas - 1 - margem));
    }

    /** O JogoController informa quantas linhas o tabuleiro tem. */
    public void definirTotalDeLinhas(int totalLinhas) {
        this.totalLinhas = totalLinhas;
        setLinha(centrar(getLinha(), totalLinhas));
        this.linhaVisual = getLinha();
    }

    @Override
    public int getTamanhoEmLinhas() {
        return TAMANHO;
    }

    @Override
    public double getLinhaVisual() {
        return linhaVisual;
    }

    /** 0 = sem aviso; de 0 a 1 enquanto esta avisando que vai trocar de linha. */
    public double getProgressoAviso() {
        return estado == Estado.AVISANDO ? Math.min(1.0, decorrido / DURACAO_AVISO) : 0.0;
    }

    public boolean estaTrocandoDeLinha() {
        return estado != Estado.NORMAL;
    }

    @Override
    public void mover(double deltaTime) {
        super.mover(deltaTime);
        if (estaVivo()) {
            atualizarTroca(deltaTime);
        }
    }

    private void atualizarTroca(double dt) {
        if (estaParalisado()) {
            return; // paralisado: congela tambem a troca de linha
        }
        switch (estado) {
            case NORMAL -> {
                tempoParaTrocar -= dt;
                if (tempoParaTrocar <= 0 && !estaAtacando()) { // nao troca no meio do tapa
                    linhaDestino = sortearDestino();
                    decorrido = 0;
                    estado = Estado.AVISANDO;
                }
            }
            case AVISANDO -> {
                decorrido += dt;
                if (decorrido >= DURACAO_AVISO) {
                    linhaOrigem = getLinha();
                    decorrido = 0;
                    jaTrocouLogica = false;
                    estado = Estado.DESLIZANDO;
                }
            }
            case DESLIZANDO -> {
                decorrido += dt;
                double p = Math.min(1.0, decorrido / DURACAO_DESLIZE);
                double suave = p * p * (3 - 2 * p); // acelera e freia
                linhaVisual = linhaOrigem + (linhaDestino - linhaOrigem) * suave;

                // a "posicao de verdade" (quem ele acerta e quem acerta ele) vira no meio
                if (!jaTrocouLogica && p >= 0.5) {
                    setLinha(linhaDestino);
                    jaTrocouLogica = true;
                }
                if (p >= 1.0) {
                    linhaVisual = linhaDestino;
                    estado = Estado.NORMAL;
                    tempoParaTrocar = sortearEspera();
                }
            }
        }
    }

    private int sortearDestino() {
        int margem = (TAMANHO - 1) / 2;
        int minimo = margem;
        int maximo = totalLinhas - 1 - margem;
        int opcoes = maximo - minimo; // todas as linhas validas menos a atual
        if (opcoes <= 0) {
            return getLinha();
        }
        int escolha = minimo + sorteio.nextInt(opcoes);
        return escolha >= getLinha() ? escolha + 1 : escolha;
    }

    private double sortearEspera() {
        return TROCA_MIN + sorteio.nextDouble() * (TROCA_MAX - TROCA_MIN);
    }
}