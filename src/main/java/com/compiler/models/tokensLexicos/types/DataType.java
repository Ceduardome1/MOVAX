package com.compiler.models.tokensLexicos.types;

import com.compiler.models.tokensLexicos.Token;

public enum DataType {
    ENTERO, REAL, CARACTER, CADENA, BOOLEANO, PUNTERO, LONG, DOUBLE, VOID,
    INT_ARRAY, CHAR_ARRAY, STRING_ARRAY, BOOL_ARRAY, LONG_ARRAY, DOUBLE_ARRAY;

    public static DataType fromToken(Token token) {
        switch (token.getTokenType()) {
            case INT: return ENTERO;
            case REAL: return REAL;
            case CHAR: return CARACTER;
            case STRING: return CADENA;
            case BOOL: return BOOLEANO;
            case LONG: return LONG;
            case DOUBLE: return DOUBLE; 
            case VOID: return VOID;
            default: throw new IllegalArgumentException("Tipo de dato no reconocido: " + token.getTokenType());
        }
    }

    public DataType toArray() {
        switch (this) {
            case ENTERO: return INT_ARRAY;
            case CARACTER: return CHAR_ARRAY;
            case CADENA: return STRING_ARRAY;
            case BOOLEANO: return BOOL_ARRAY;
            case LONG: return LONG_ARRAY;
            case DOUBLE: return DOUBLE_ARRAY;
            default: return this;
        }
    }
}
