// Equivalencia de expresion de alto nivel a representacion intermedia
package com.compiler.models;
import com.compiler.models.tokensIntermedios.TokenRI;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.ExpresionType;

import java.util.LinkedList;
import java.util.List;

public class Expresion {

    private final ExpresionType type;
    private final List<Token> tokens;
    private final List<TokenRI> tokensRI;
    private  Expresion expresionPadre, expresionAnidada;
    private Bloque bloqueAnidado;

    public Expresion( ExpresionType type ) {
        this.type = type;
        this.tokens = new LinkedList<>();
        this.tokensRI = new LinkedList<>();
        expresionAnidada = expresionPadre = null;
        bloqueAnidado = null;
    }

    public ExpresionType getType() {
        return type;
    }
    public List<Token> getTokens() {
        return tokens;
    }
    public List<TokenRI> getTokensRI() {
        return tokensRI;
    }

    public void addToken( Token token ) {
        tokens.add(token);
    }

    public void addTokensRI( TokenRI tokensRI ) {
        this.tokensRI.add(tokensRI);
    }

    private void setExpresionPadre(Expresion expresionAct) {
        this.expresionPadre = expresionAct;
    }

    public void setExpresionAnidada(Expresion expresionAnidada) {
        this.expresionAnidada = expresionAnidada;
        expresionAnidada.setExpresionPadre(this);
    }

    public Expresion getExpresionPadre() {
        return expresionPadre;
    }

    public Expresion getExpresionAnidada() {
        return expresionAnidada;
    }
}