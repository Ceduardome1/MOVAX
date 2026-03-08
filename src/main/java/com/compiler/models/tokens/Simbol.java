package com.compiler.models.tokens;

import com.compiler.models.tokens.types.DataType;
import com.compiler.models.tokens.types.FormatType;

public class Simbol extends TokenValor {

    private TokenValor valor;

    public Simbol( Token token, DataType dataType ) {
        super( token, dataType, FormatType.SIMBOLO );
        valor = null;
    }

    private TokenValor getValor() {
        return valor;
    }

}
