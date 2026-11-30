package com.poo2026_2.model.zumbis;

/**
 * Fraco, rapido e atrapalhado. (valores provisorios: ajustar no balanceamento)
 *
 * @author thoma
 */
public class VibeCoder extends Zumbi {

    public VibeCoder(int linha) {
        super(250, linha, VELOCIDADE_PADRAO * 1.1, DANO_PADRAO);
    }
}