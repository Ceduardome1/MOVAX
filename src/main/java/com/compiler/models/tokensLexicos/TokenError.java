package com.compiler.models.tokensLexicos;

public class TokenError extends Token {

    private final String message;

    public TokenError(Token token, String msg ) {
        super( token );
        this.message = msg;
    }

    public String getMessage() {
        return message;
    }

    public String toString() {
        return String.format( super.toString() + "\n[Motivo]: %s", message );
    }

}