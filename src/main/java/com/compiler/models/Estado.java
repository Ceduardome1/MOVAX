//Nodo del automata de la expresion regular correspondiente.
package com.compiler.models;

import com.core.dsa.ListaDoble;
import java.io.Serializable;
import java.util.HashMap;
import java.util.HashSet;

public class Estado< Id extends Comparable, Valor >
        implements Comparable< Estado > {

    private final Id id;
    private final ListaDoble< Arista > orden;
    private final boolean aceptacion;
    private  ListaDoble< Arista > recorridoAct;

    public Estado(Id id ) {
        this(id, false);
    }

    public Estado(Id id, boolean aceptacion ) {
        this.id = id;
        this.orden = new ListaDoble<>();
        this.aceptacion = aceptacion;
        this.recorridoAct = null;
    }

    public Id getId() {
        return id;
    }

    //RECORRIDO
    public void iniciarRecorrido() {
        recorridoAct = new ListaDoble<>( orden );
    }

    public Arista avanzarRecorrido() {
            if (recorridoAct == null) return null;
        Arista arista = recorridoAct.removeFirst();
        return arista;
    }

    //ABSTRACTOS
    @Override
    public int compareTo(Estado o) {
        return o.id.compareTo(id);
    }

    //ARISTAS:
    public class Arista {

        private final Valor costo;
        private final Estado estadoDestino;

        public Arista(Valor costo, Estado estadoDestino ) {
            this.costo = costo;
            this.estadoDestino = estadoDestino;
        }

        public Valor getCosto() {
            return costo;
        }

        public Estado getEstadoDestino() {
            return estadoDestino;
        }

    }

}