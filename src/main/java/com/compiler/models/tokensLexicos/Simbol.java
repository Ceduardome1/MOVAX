package com.compiler.models.tokensLexicos;
import com.compiler.models.tokensLexicos.types.DataType;
import com.compiler.models.tokensLexicos.types.FormatType;
import com.core.reglasNegocio.Arquitectura;

public class Simbol extends TokenValor {

    private TokenValor valor;
    private boolean initialized;

    public Simbol( Token token, DataType dataType, int tamaño ) {
        super( token, dataType, FormatType.SIMBOLO, tamaño );
        valor = null;
        initialized = false;
    }

    public Simbol( TokenValor valor ) {
        super( valor );
        valor = null;
    }

    private TokenValor getValor() {
        return valor;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void setInitialized(boolean initialized) {
        this.initialized = initialized;
    }

    public static int getTamaño ( DataType dataType ) {
        switch (dataType) {
            case ENTERO: case REAL:
                return 4;
            case CARACTER: BOOLEANO: CARACTER:
                return 1;
            case DOUBLE: LONG:
                return 8;
            default:
                return Arquitectura.SEG_TAM_BYTES / 8; //Dirección de memoria
        }
    }

}