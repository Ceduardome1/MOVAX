package com.compiler.models.tokensLexicos;

import com.compiler.models.tokensLexicos.types.DataType;
import com.compiler.models.tokensLexicos.types.FormatType;

public class TokenValor extends Token {
    protected final DataType dataType;
    protected final FormatType formatType;

    public TokenValor( Token token, DataType tipoDato, FormatType formato ) {
        super( token );
        this.dataType = tipoDato;
        this.formatType = formato;
    }

    public TokenValor(TokenValor otro) {
        this(
                new Token( otro.linea, otro.columna, otro.tokenType, otro.lexema)
                , otro.dataType, otro.formatType
        );
    }

    public FormatType getFormatType() {
        return formatType;
    }

    public DataType getDataType() {
        return dataType;
    }

    public String toString() {
        return String.format( super.toString() + "[tipo: %s formato: %s]", dataType, formatType );
    }
}
