// Equivalencia de expresion de alto nivel a representacion intermedia
package com.compiler.models.tokensLexicos;
import com.compiler.models.tokensIntermedios.TokenRI;
import com.compiler.models.tokensLexicos.types.ExpresionType;

import java.util.LinkedList;
import java.util.List;

public class Expresion {

    private final ExpresionType type;
    private final List<Token> tokens;
    private final List<TokenRI> tokensRI;
    private  Expresion expresionAnidada;

    public Expresion( ExpresionType type ) {
        this.type = type;
        this.tokens = new LinkedList<>();
        this.tokensRI = new LinkedList<>();
        expresionAnidada = null;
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

}