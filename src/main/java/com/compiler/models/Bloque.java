//Estructura para representar el agrupamiento de instrucciones.
package com.compiler.models;

import com.compiler.models.tokensIntermedios.Etiqueta;
import com.core.dsa.ListaDoble;

public class Bloque {

    private final ListaDoble< Expresion > instrucciones;
    private final Etiqueta etiqueta;
    private Bloque bloquePadre;

    public Bloque( Etiqueta etiqueta ) {
        this.etiqueta = etiqueta;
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