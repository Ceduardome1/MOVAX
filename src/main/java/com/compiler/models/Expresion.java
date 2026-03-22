// Equivalencia de expresion de alto nivel a representacion intermedia
package com.compiler.models;
import com.compiler.models.tokensIntermedios.TokenIR;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.ExpresionType;

import java.util.LinkedList;
import java.util.List;

public class Expresion {

    private ExpresionType contexto;
    private final List<Token> tokens;
    private final List<TokenIR> tokensRI;
    private  Expresion expresionPadre, subExpresion;
    private Bloque bloqueAnidado;

    public Expresion( ExpresionType contexto ) {
        this.contexto = contexto;
        this.tokens = new LinkedList<>();
        this.tokensRI = new LinkedList<>();
        subExpresion = expresionPadre = null;
        bloqueAnidado = null;
    }

    public ExpresionType getContexto() {
        return contexto;
    }
    public List<Token> getTokens() {
        return tokens;
    }
    public List<TokenIR> getTokensRI() {
        return tokensRI;
    }

    public void addToken( Token token ) {
        tokens.add(token);
    }

    public void addTokensRI( TokenIR tokensRI ) {
        this.tokensRI.add(tokensRI);
    }

    private void setExpresionPadre(Expresion expresionAct) {
        this.expresionPadre = expresionAct;
    }

    public void setSubExpresion(Expresion expresionAnidada) {
        this.subExpresion = expresionAnidada;
        expresionAnidada.setExpresionPadre(this);
    }

    public void setContexto(ExpresionType tipo) {
        this.contexto = tipo;
    }

    public Expresion getExpresionPadre() {
        return expresionPadre;
    }

    public Expresion getSubExpresion() {
        return subExpresion;
    }
}