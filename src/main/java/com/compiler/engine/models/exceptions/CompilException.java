//EXCEPCIONES DE CRITICIDAD BAJA, SE PUEDEN RECUPERAR, PERO SE DEBE INFORMAR AL USUARIO DE LOS ERRORES ENCONTRADOS
package com.compiler.engine.models.exceptions;

import com.compiler.models.tokensLexicos.CompilError;

import java.util.LinkedList;
import java.util.List;

public class CompilException extends Exception {

    private final List<CompilError> errores;
    private String descripcion;
    private final CompilExceptionType tipo;

    public CompilException( CompilExceptionType tipo ) {
        errores = new LinkedList< CompilError >();
        this.tipo = tipo;
    }

    public void agregarError( CompilError error ) {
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

    public List< CompilError> getErrores() {
        return errores;
    }

    public String toString(){
        return String.format("Tipo: %s, Descripcion: %s\n Errores: %s", tipo, descripcion, errores );
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }

}