// Equivalencia de expresion de alto nivel a representacion intermedia
package com.compiler.models.traduccion;
import com.vm.logic.code.InstruccionIR;
import com.compiler.models.tokensLexicos.Token;
import com.interaction.contextual.ExpresionContext;
import java.util.LinkedList;
import java.util.List;

public class Expresion extends Instruccion {

    private final List<Token> tokens;
    private final List<InstruccionIR> tokensRI;

    public Expresion(ExpresionContext contexto) {
        super(contexto);
        tokens = new LinkedList<>();
        tokensRI = new LinkedList<>();
    }

    public void addToken( Token token ) { tokens.add(token); }
    public void addTokensRI( InstruccionIR tokensRI ) {
        this.tokensRI.add(tokensRI);
    }

    //GET
    public List<Token> getTokens() {
        return tokens;
    }
    public List<InstruccionIR> getTokensRI() {
        return tokensRI;
    }

}