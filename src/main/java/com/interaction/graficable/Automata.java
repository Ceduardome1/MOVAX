package com.interaction.graficable;

import com.compiler.models.tokensLexicos.Token;

public class Automata {

    private final Estado estadoIn;
    private Estado estadoAct;

    public Automata(Token token, Estado estadoIn) {
        this.estadoIn = estadoIn;
        this.estadoAct = estadoIn;
    }

    public Estado getEstadoInicial() {
        return estadoIn;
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
