//Nodo del automata de la expresion regular correspondiente.
package com.interaction.graficable;
import com.core.dsa.ListaDoble;

public class Estado< Id extends Comparable, Valor >
        implements Comparable< Estado > {

    private final Id id;
    private final ListaDoble<Arista> recorrido;
    private boolean aceptacion;

    public Estado(Id id) {
        this(id, false);
    }

    public Estado(Id id, boolean aceptacion) {
        this.id = id;
        this.recorrido = new ListaDoble<>();
        this.aceptacion = aceptacion;
    }

    public Id getId() {
        return id;
    }

    //CREACION
    public void agregarArista( Arista arista ) {
        recorrido.MeterFin( arista );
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

    public void setAceptacion(boolean aceptacion) {
        this.aceptacion = aceptacion;
    }

    //ARISTA:
    public class Arista {

        private final ListaDoble< Valor > valores;
        private Estado estadoDestino;

        public Arista( Estado estadoDestino ) {
            this.valores = new ListaDoble< Valor >();
            this.estadoDestino = estadoDestino;
        }

        public Estado getEstadoDestino() {
            return estadoDestino;
        }

        public void setDestino(Estado estadoDestino) {
            this.estadoDestino = estadoDestino;
        }

        public void agregarValor( Valor valor ) {
            valores.MeterFin( valor );
        }

        public Valor avanzarRecorrido() {
            return valores.avanzarRecorrido();
        }

        public Valor retrocederRecorrido() {
             return valores.retrocederRecorrido();
        }

    }

}