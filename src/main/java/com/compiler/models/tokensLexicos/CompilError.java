package com.compiler.models.tokensLexicos;

public class CompilError extends Token{

    private final String message;

    public CompilError( Token token, String msg ) {
        super( token );
        this.message = msg;
    }

    public String getMessage() {
        return message;
    }

}