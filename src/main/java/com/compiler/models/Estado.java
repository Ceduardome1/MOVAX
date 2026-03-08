//Nodo del automata de la expresion regular correspondiente.
package com.compiler.models;

import com.core.dsa.ListaDoble;

import java.util.HashSet;

public class Estado< Id extends Comparable, Valor >
        implements Comparable< Estado > {

    private final Id id;
    private final HashSet<Valor> aristas;
    private final ListaDoble<Arista> recorrido;
    private final boolean aceptacion;

    public Estado(Id id) {
        this(id, false);
    }

    public Estado(Id id, boolean aceptacion) {
        this.id = id;
        this.recorrido = new ListaDoble<>();
        aristas = new HashSet<>();
        this.aceptacion = aceptacion;
    }

    public Id getId() {
        return id;
    }

    //CREACION
    public void agregarArista(Estado estadoDestino, Valor valor) {
            if( aristas.add( valor ) ) //BUSCA EL HASH de la combinacion VALOR + ID
                recorrido.MeterFin( new Arista(estadoDestino, valor) );
    }

    //RECORRIDO
    public void reiniciarRecorrido() {
        recorrido.reiniciarRecorrido();
    }

    public Valor avanzarRecorrido() {
        Arista arista = recorrido.avanzarRecorrido();
            if( arista == null ) return null;
        return arista.avanzarRecorrido();
    }

    //ABSTRACTOS
    @Override
    public int compareTo(Estado o) {
        return o.id.compareTo(id);
    }

    //ARISTA:
    public class Arista {

        private final ListaDoble< Valor > valores;
        private final Estado estadoDestino;

        public Arista( Estado estadoDestino, Valor valor ) {
            this.valores = new ListaDoble< Valor >();
            valores.MeterFin( valor );
            this.estadoDestino = estadoDestino;
        }

        public Estado getEstadoDestino() {
            return estadoDestino;
        }

        public ListaDoble<Valor> getValores() {
            return valores;
        }

        public Valor avanzarRecorrido() {
            return valores.avanzarRecorrido();
        }

        public Valor retrocederRecorrido() {
             return valores.retrocederRecorrido();
        }

    }

}