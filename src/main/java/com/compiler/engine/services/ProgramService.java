package com.compiler.engine.services;

import com.compiler.engine.models.NodoParseTree;
import com.compiler.models.AST;
import com.compiler.models.Automata;
import com.compiler.models.Bloque;
import com.compiler.models.tokensLexicos.TokenError;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.models.Programa;
import com.compiler.models.tokensLexicos.Token;

import java.util.LinkedList;
import java.util.List;

public class ProgramService {

    private CompilException exception;
    private final List<Token>  tokens;
    private final Programa programa;

    public ProgramService() {
        this.tokens = new LinkedList<Token>();
        this.programa = new Programa();
    }

    public void lanzarErrores() throws CompilException {
                if( exception == null || !exception.hayErrores() ) return;
            throw exception;
    }

    public TokenError agregarError(Token token, String msg ) {
        TokenError error = new TokenError( token, msg );
        exception.agregarError( error );
        return error;
    }

    public void sigToken(Token token) {
        tokens.add(token);
    }

    public void reset() {
        tokens.clear();
        programa.reset();
        exception = null;
    }

     public void setException(CompilException exception) {
        this.exception = exception;
    }

    public List<Token> getTokens() { return tokens; }
    public Programa getPrograma() { return programa; }

    public void agregarAutomata( Automata automata ) {
        programa.agregarAutomata( automata );
    }
    public void agregarArbolSintactico(NodoParseTree arbol) {
        programa.setParseTree( arbol );
    }

    public NodoParseTree getArbolSintactico() {
        return programa.getParseTree();
    }

    public AST getAst() {
        return programa.getAst();
    }

    public void agregarInstrucciones(Bloque bloqueRoot) {
        programa.agregarInstrucciones(bloqueRoot);
    }
}