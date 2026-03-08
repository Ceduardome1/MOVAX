package com.compiler.models;

public class Automata {

    private Estado estadoIn;
    private Estado estadoAct;

    public Estado getEstadoInicial() {
        return estadoIn;
    }

    public void setEstadoInicial(Estado estadoIn) {
        this.estadoIn = estadoIn;
        this.estadoAct = estadoIn;
    }

    public Estado getEstadoActual() {
        return estadoAct;
    }

    //RECORRIDO DEL AUTOMATA:
    private Estado.Arista estadoSig(){
        return null;
    }

    public Estado.Arista estadoAnt(){
        return null;
    }

}
