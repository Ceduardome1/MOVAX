package com.compiler.models.tokensLexicos;

import com.compiler.models.tokensLexicos.types.TokenType;

public class Token {

    protected final int linea, columna;
    protected final TokenType tokenType;
    protected final String lexema;
    
    public Token(int linea, int columna, TokenType tokenType, String lexema ) {
        this.linea = linea;
        this.columna = columna;
        this.tokenType = tokenType;
        this.lexema = lexema;
    }

    public Token(Token otro ) {
        this( otro.columna, otro.linea, otro.tokenType, otro.lexema );
    }

    public TokenType getTokenType() {
        return tokenType;
    }

    public String getLexema() {
        return lexema;
    }

    public String toString() {
        return String.format("[%d][%d] Token[type=%s lexema=%s]", linea, columna, tokenType, lexema);
    }

}
