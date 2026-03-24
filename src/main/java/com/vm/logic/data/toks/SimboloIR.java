package com.vm.logic.data.toks;

import com.vm.logic.code.DirMem;
import com.compiler.models.tokensLexicos.Simbol;
import com.vm.interfaces.Operable;

public class SimboloIR extends Direccionable
        implements Operable {

    private Simbol simboloLexico;
    private Operable valor; //(VALORIR | SimboloIR)

    public SimboloIR( Simbol simbol, DirMem direccionMemoria ) {
        super(direccionMemoria);
        this.simboloLexico = simbol;
        valor = null;
    }

    public Operable getTokenValor() {
        return valor;
    }
    public void setValor( Operable valor ) {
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
