package com.compiler.models.tokens;

import com.compiler.models.tokens.types.DataType;
import com.compiler.models.tokens.types.FormatType;
import com.compiler.models.tokens.types.TokenType;

import java.sql.DataTruncation;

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

}
