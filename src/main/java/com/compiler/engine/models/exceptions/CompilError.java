//EXCEPCIONES DE CRITICIDAD ALTA, QUE DETIENEN LA COMPILACION, COMO ERRORES DE SINTAXIS, SEMANTICA, ETC
package com.compiler.engine.models.exceptions;

import java.util.LinkedList;
import java.util.List;

public class CompilError extends Exception {

    private final List<com.compiler.models.tokensLexicos.CompilError> errores;
    private String descripcion;
    private final CompilExceptionType tipo;

    public CompilError(CompilExceptionType tipo ) {
        errores = new LinkedList<com.compiler.models.tokensLexicos.CompilError>();
        this.tipo = tipo;
    }

    public void agregarError( com.compiler.models.tokensLexicos.CompilError error ) {
        errores.add( error );
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public CompilExceptionType getTipo() {
        return tipo;
    }

    public List<com.compiler.models.tokensLexicos.CompilError> getErrores() {
        return errores;
    }

    public String toString(){
        return String.format("Tipo: %s, Descripcion: %s\n Errores: %s", tipo, descripcion, errores );
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }

}