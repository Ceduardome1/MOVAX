//Estructura para representar el agrupamiento de instrucciones.
package com.compiler.models;

import com.compiler.models.tokensLexicos.Expresion;

import java.util.LinkedList;
import java.util.List;

public class Bloque<Id> {

    private final Id id;
    private final List< Expresion > instrucciones;
    private Bloque sigNivel;

    public Bloque( Id id ) {
        instrucciones = new LinkedList<>();
        this.id = id;
        sigNivel = null;
    }

    public Id getId() {
        return id;
    }

    public List<Expresion> getInstrucciones() {
        return instrucciones;
    }

    public void agregarInstruccion( Expresion instruccion ) {
        instrucciones.add( instruccion );
    }

    public Bloque getSigNivel() {
        return sigNivel;
    }

    public void setSigNivel( Bloque sigNivel ) {
        this.sigNivel = sigNivel;
    }

}