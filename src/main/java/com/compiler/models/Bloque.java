//Estructura para representar el agrupamiento de instrucciones.
package com.compiler.models;

import com.core.dsa.ListaDoble;

public class Bloque {

    private final ListaDoble< Expresion > instrucciones;
    private Bloque bloquePadre;

    public Bloque() {
        instrucciones = new ListaDoble< Expresion >();
        bloquePadre = null;
    }

    public void setBloquePadre( Bloque bloquePadre ) {
        this.bloquePadre = bloquePadre;
    }
    public ListaDoble<Expresion> getInstrucciones() {
        return instrucciones;
    }
    public void agregarInstruccion( Expresion instruccion ) {
        instrucciones.MeterFin( instruccion );
    }

    public Bloque getBloquePadre() {
        return bloquePadre;
    }
}