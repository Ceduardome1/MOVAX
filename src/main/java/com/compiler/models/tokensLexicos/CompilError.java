package com.compiler.models.tokensLexicos;

public class CompilError extends Token{

    private final int linea, columna;
    private final String message;

    public CompilError( Token token, String msg, int linea, int columna ) {
        super( token );
        this.linea = linea;
        this.columna = columna;
        this.message = msg;
    }

    public int getColumna() {
        return columna;
    }

    public int getLinea() {
        return linea;
    }

    public String getMessage() {
        return message;
    }

}