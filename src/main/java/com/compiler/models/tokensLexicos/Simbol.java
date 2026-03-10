package com.compiler.models.tokensLexicos;

import com.compiler.models.tokensLexicos.types.DataType;
import com.compiler.models.tokensLexicos.types.FormatType;

public class Simbol extends TokenValor {

    private TokenValor valor;

    public Simbol( Token token, DataType dataType ) {
        super( token, dataType, FormatType.SIMBOLO );
        valor = null;
    }

    public Simbol( TokenValor valor ) {
        super( valor );
        valor = null;
    }

    private TokenValor getValor() {
        return valor;
    }

}
