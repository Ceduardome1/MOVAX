package com.vm.interfaces;

import java.util.BitSet;

public class SubRegistro implements Operable {
    private final byte bitInicial, bitFinal;
    private boolean estaBloqueado;
    private BitSet valorActual;

    public SubRegistro( int bitInicial, int bitFinal ) {
        this.bitInicial = (byte) bitInicial;
        this.bitFinal = (byte) bitFinal;
        valorActual = new BitSet();
        estaBloqueado = false;
    }
    public void bloquear() { estaBloqueado = true; }
    public void desbloquear() { estaBloqueado = false; }
    public int getBitInicial() { return bitInicial; }
    public int getBitFinal() { return bitFinal; }

    @Override
    public String toBinary() {
        return "";
    }

    @Override
    public String toHex() {
        return "";
    }
}
