package com.compiler.models.tokensIntermedios;

import com.compiler.models.tokensLexicos.Simbol;
import com.compiler.models.tokensLexicos.TokenValor;

public class SimboloIR extends Direccionable {

    private Simbol simbol;
    private TokenValor tokenValor;
    private OperandoIR valor; //(VALORIR | SimboloIR)

    public SimboloIR( Simbol simbol, DirMem direccionMemoria ) {
        super(direccionMemoria);
        this.simbol = simbol;
        valor = null;
        tokenValor = null;
    }

    public OperandoIR getTokenValor() {
        return valor;
    }
    public void setTokenValor( OperandoIR valor, TokenValor tokenValor ) {
        this.tokenValor = tokenValor;
        this.valor = valor;
    }

    //SOBRECARGA:
    @Override
    public String toBinary() {
            if (valor == null) return "????????";
        return valor.toBinary();
    }

    @Override
    public String toHex() {
            if (valor == null) return "????????";
        return valor.toHex();
    }

     @Override
    public String toString() {
        return String.format("%s\n%d", super.toString(), super.direccion.toString() );
    }

}
