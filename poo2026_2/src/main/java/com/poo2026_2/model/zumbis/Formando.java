package com.poo2026_2.model.zumbis;

/**
 * Minitanque: muita vida e lento, quase imune a controle (lentidao, queimadura
 * e paralisia pegam so 25% do efeito). (valores provisorios: ajustar no balanceamento)
 *
 * @author thoma
 */
public class Formando extends Zumbi {

    public static final int VIDA = 5000;
    public static final int DANO = 2000;
    public static final double RESISTENCIA_A_EFEITOS = 0.25;

    public Formando(int linha) {
        super(VIDA, linha, VELOCIDADE_PADRAO, DANO);
        setFatorDeEfeitos(RESISTENCIA_A_EFEITOS);
    }
}