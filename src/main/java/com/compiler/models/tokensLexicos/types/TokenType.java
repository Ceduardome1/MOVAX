package com.compiler.models.tokensLexicos.types;

public enum TokenType {

    // PALABRAS RESERVADAS
    AUTO, BREAK, CASE, CHAR, CONST, CONTINUE, DEFAULT, DO, DOUBLE,
    ELSE, ENUM, EXTERN, FLOAT, FOR, GOTO, IF, INT, LONG, REGISTER,
    RETURN, SHORT, SIGNED, STATIC, STRUCT, SWITCH, TYPEDEF,
    UNION, UNSIGNED, VOID, VOLATILE, WHILE, PACKED, INCLUDE,
    // OPERADORES
    ASSIGN(12), PLUS_ASSIGN(12), MINUS_ASSIGN(12), MUL_ASSIGN(12), DIV_ASSIGN(12), MOD_ASSIGN(12),

    PLUS(3), MINUS(3),

    ASTERISK(2), DIV(2), MOD(2),

    SHL(4), SHR(4),

    LT(5), GT(5), LE(5), GE(5),

    EQ(6), NE(6),

    AND(7),
    XOR(8),
    OR(9),

    LAND(10),
    LOR(11),

    UNARY_ASTERISK(1), UNARY_MINUS(1), UNARY_PLUS(1), UNARY_AMPERSAND(1),

    // PARÉNTESIS
    LPAREN, RPAREN,
    
    // OTROS
    COMMA, NOT(1), INC, DEC, ARROW,
    
    LIB_ID,

    // PUNTUACIÓN
    LBRACE, RBRACE, LBRACKET, RBRACKET,
    SEMICOLON, HASH, QUOTE,
    BACKSLASH, APOSTROPHE,
    LINE_COMMENT, LBLOCK_COMMENT, RBLOCK_COMMENT,

    IDENTIFIER, NUMBER, REAL, STRING, EOF, BOOL,

    UNKNOWN;

    private final int precedencia;

    TokenType(int precedencia) {
        this.precedencia = precedencia;
    }

    TokenType() {
        this.precedencia = -1; // no operador
    }

    public int getPrecedencia() {
        return precedencia;
    }

    public boolean esOperador() {
        return precedencia > 0;
    }

    public boolean esComparador() {
        return 
            this == AND ||
            this == OR ||
            this == LT ||
            this == GT ||
            this == LE ||
            this == GE ||
            this == EQ ||
            this == NE;


    }
}
