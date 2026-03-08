package com.compiler.engine.services;

import com.compiler.models.tokensLexicos.CompilError;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.models.Programa;
import com.compiler.models.tokensLexicos.Token;

import java.util.LinkedList;
import java.util.List;

public class ProgramService {

    private int lineaActual = 1;
    private int columnaActual = 1;

    private CompilException exception;
    private final List<Token>  tokens;
    private final Programa programa;

    public ProgramService() {
        this.tokens = new LinkedList<Token>();
        this.programa = new Programa();
        inicializar();
    }

    private void inicializar(){
        lineaActual = 1;
        columnaActual = 1;
    }

    public void sigLinea(){
        lineaActual++;
        columnaActual = 1;
    }

    public void lanzarErrores() throws CompilException {
                if( exception == null || !exception.hayErrores() ) return;
            throw exception;
    }

    public void agregarError( Token token, String msg ) {
        CompilError error = new CompilError( token, msg, lineaActual, columnaActual );
        exception.agregarError( error );
    }

    public void addToken(Token token) {
        tokens.add(token);
    }

    public void reset() {
        inicializar();
        tokens.clear();
    }

     public void setException(CompilException exception) {
        this.exception = exception;
    }

    public List<Token> getTokens() { return tokens; }
    public Programa getPrograma() { return programa; }

}