package com.compiler.models.tokensLexicos;

import com.compiler.models.tokensLexicos.types.DataType;
import com.compiler.models.tokensLexicos.types.FormatType;

public class TokenValor extends Token {
    private final DataType dataType;
    private final FormatType formatType;

    public TokenValor( Token token, DataType tipoDato, FormatType formato ) {
        super( token );
        this.dataType = tipoDato;
        this.formatType = formato;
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
