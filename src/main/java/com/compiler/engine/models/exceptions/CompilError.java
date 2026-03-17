//EXCEPCIONES DE CRITICIDAD ALTA, QUE DETIENEN LA COMPILACION, COMO ERRORES DE SINTAXIS, SEMANTICA, ETC
package com.compiler.engine.models.exceptions;

import com.compiler.models.tokensLexicos.Token;

public class CompilError extends Exception {

    private final String descripcion;
    private final Token tokenError;
    private final CompilExceptionType tipo;

    public CompilError( CompilExceptionType tipo, Token tokenError, String descripcion ) {
        this.descripcion = descripcion;
        this.tokenError = tokenError;
        this.tipo = tipo;
    }

    public String toString(){
        return String.format("Tipo: %s, Descripcion: %s\nCausa: %s", tipo, descripcion, tokenError.toString() );
    }

}