package com.compiler.models.tokensIntermedios;
import com.compiler.models.tokensLexicos.TokenValor;
import java.util.BitSet;

public class ValorIR implements OperandoIR {

    private final BitSet valor;

    public ValorIR( TokenValor token ) {
        this.valor = representarValor( token );
    }

    public ValorIR( BitSet valorBin ) {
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
