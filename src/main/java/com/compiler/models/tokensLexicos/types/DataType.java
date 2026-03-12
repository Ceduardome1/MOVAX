package com.compiler.models.tokensLexicos.types;

import com.compiler.models.tokensLexicos.Token;

public enum DataType {
    ENTERO, REAL, CARACTER, CADENA, BOOLEANO, PUNTERO, LONG, DOUBLE;

    public static DataType fromToken(Token token) {
        switch (token.getTokenType()) {
            case INT: return ENTERO;
            case REAL: return REAL;
            case CHAR: return CARACTER;
            case STRING: return CADENA;
            case BOOL: return BOOLEANO;
            case LONG: return LONG;
            case DOUBLE: return DOUBLE; 
            default: throw new IllegalArgumentException("Tipo de dato no reconocido: " + token.getTokenType());
        }
    }
}
