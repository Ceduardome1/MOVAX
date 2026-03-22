package com.compiler.models.tokensLexicos;

import com.compiler.models.tokensLexicos.types.DataType;
import com.compiler.models.tokensLexicos.types.FormatType;

public class TokenValor extends Token {
    protected final DataType dataType;
    protected final FormatType formatType;
    protected final byte tamañoBytes;

    public TokenValor( Token token, DataType tipoDato, FormatType formato, int tamaño ) {
        super( token );
        this.dataType = tipoDato;
        this.formatType = formato;
        this.tamañoBytes = (byte)tamaño;
    }

    public TokenValor(TokenValor otro) {
        this(
                new Token( otro.linea, otro.columna, otro.tokenType, otro.lexema)
                , otro.dataType, otro.formatType, otro.tamañoBytes
        );
    }

    public FormatType getFormatType() {
        return formatType;
    }

    public DataType getDataType() {
        return dataType;
    }

    public String toString() {
        return String.format( super.toString() + "[tipo: %s formato: %s tamaño: %dB]", dataType, formatType, tamañoBytes);
    }
}
