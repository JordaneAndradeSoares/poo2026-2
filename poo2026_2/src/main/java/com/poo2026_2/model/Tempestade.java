package com.poo2026_2.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Sorteia quantas tempestades (0, 1 ou 2) acontecem na fase e quando.
 * Anda no tempo de jogo (o mesmo dt do Cronograma): respeita pausa e velocidade.
 */
public class Tempestade {

    public static final double DURACAO = 60.0; // segundos de jogo
    private static final double INICIO_MIN = 30.0; // tempo para montar a defesa
    private static final double FOLGA_FINAL = 20.0; // nao comeca colada no fim da fase

    // chance (em %) de 0, 1 e 2 tempestades + duracao aproximada da fase (s).
    // Cada linha precisa somar 100 nas tres primeiras colunas.
    //    0%  1   2   duracao
    private static final double[][] TABELA = {
        { 67, 33,  0, 205 },  // fase 1
        { 60, 40,  0, 230 },  // fase 2
        { 45, 45, 10, 300 },  // fase 3
        { 35, 45, 20, 375 },  // fase 4
        { 20, 60, 20, 385 },  // fase 5
        { 20, 60, 20, 485 },  // fase 6
        { 15, 40, 45, 610 },  // fase 7
        { 10, 15, 75, 720 },  // fase 8
    };

    private final List<double[]> janelas = new ArrayList<>(); // {inicio, fim}
    private double tempo;

    public Tempestade(int numeroFase, Random sorteio) {
        int i = numeroFase - 1;
        if (i < 0 || i >= TABELA.length) {
            return; // fase fora da tabela: sem tempestade
        }
        double chance1 = TABELA[i][1];
        double chance2 = TABELA[i][2];
        double duracaoFase = TABELA[i][3];

        double r = sorteio.nextDouble() * 100;
        int quantidade = r < chance2 ? 2
                : r < chance2 + chance1 ? 1
                : 0;

        double livre = duracaoFase - INICIO_MIN - FOLGA_FINAL;
        double fatia = livre / Math.max(1, quantidade); // cada uma tem sua fatia: nunca se sobrepoem

        for (int k = 0; k < quantidade; k++) {
            double base = INICIO_MIN + k * fatia;
            double inicio = base + sorteio.nextDouble() * Math.max(0, fatia - DURACAO);
            janelas.add(new double[] { inicio, inicio + DURACAO });
        }
    }

    public void avancar(double dt) {
        tempo += dt;
    }

    public boolean estaAtiva() {
        for (double[] j : janelas) {
            if (tempo >= j[0] && tempo < j[1]) {
                return true;
            }
        }
        return false;
    }
}