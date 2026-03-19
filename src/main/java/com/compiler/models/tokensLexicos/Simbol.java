package com.compiler.models.tokensLexicos;

import com.compiler.models.tokensLexicos.types.DataType;
import com.compiler.models.tokensLexicos.types.FormatType;

public class Simbol extends TokenValor {

    private TokenValor valor;
    private boolean initialized;

    public Simbol( Token token, DataType dataType ) {
        super( token, dataType, FormatType.SIMBOLO );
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

}
