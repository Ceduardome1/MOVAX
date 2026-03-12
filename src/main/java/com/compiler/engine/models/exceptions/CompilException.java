//EXCEPCIONES DE CRITICIDAD BAJA, SE PUEDEN RECUPERAR, PERO SE DEBE INFORMAR AL USUARIO DE LOS ERRORES ENCONTRADOS
package com.compiler.engine.models.exceptions;

import com.compiler.models.tokensLexicos.TokenError;

import java.util.LinkedList;
import java.util.List;

public class CompilException extends Exception {

    private final List<TokenError> errores;
    private String descripcion;
    private final CompilExceptionType tipo;

    public CompilException( CompilExceptionType tipo ) {
        errores = new LinkedList<TokenError>();
        this.tipo = tipo;
    }

    public void agregarError( TokenError error ) {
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

    public List<TokenError> getErrores() {
        return errores;
    }

    public String toString(){
        return String.format("Tipo: %s, Descripcion: %s\n Errores: %s", tipo, descripcion, errores );
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }

}