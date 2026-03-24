//REPRESENTACION DE UN VALOR EN MEMORIA
package com.vm.logic.data.toks;
import com.compiler.models.tokensLexicos.TokenValor;
import com.interaction.contextual.DataContext;
import com.vm.interfaces.Operable;

import java.util.BitSet;

public class ValorIR implements Operable {

    private final DataContext contexto;
    private final BitSet valor;

    public ValorIR( TokenValor token ) {
        this.contexto = null;
        this.valor = representarValor( token );
    }

    public ValorIR(DataContext contexto, BitSet valorBin ) {
        this.contexto = contexto;
        valor = valorBin;
    }

    private BitSet representarValor( TokenValor token ) {



        return null;
    }

    @Override
    public String toString() {
        return String.format("%s", toBinary() );
    }

    @Override
    public String toBinary() {
        return valor.toString();
    }

    @Override
    public String toHex() {
        return null;
    }

}
