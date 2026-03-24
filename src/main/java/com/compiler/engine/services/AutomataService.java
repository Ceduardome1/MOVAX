package com.compiler.engine.services;

import com.interaction.graficable.Automata;
import com.interaction.graficable.Estado;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.TokenError;
import com.compiler.models.tokensLexicos.types.EstadoType;
import com.core.dsa.Par;

public class AutomataService {

    private final ProgramService programa;
    private Estado< Integer, Par<EstadoType, Character> >
            estadoIn, estadoAct, estadoSig;
    private Estado.Arista aristaAct;
    private EstadoType estadoTypeAct;
    private Integer idEstadoAct;

    public AutomataService( ProgramService programa ) {
        this.programa = programa;
        reiniciarAutomata();
    }

    private void reiniciarAutomata() {
        idEstadoAct = 0;
        estadoTypeAct = null;
        aristaAct = null;
        estadoAct = new Estado<>(idEstadoAct, false);
        estadoIn = estadoSig = estadoAct;
        aristaAct = estadoAct.new Arista( estadoSig );
    }

    public void sigValor( char carAct ) {
        Par peso= new Par<>( estadoTypeAct, carAct );
        aristaAct.agregarValor( peso );
    }

    public void sigEstado() {
        estadoSig = new Estado<>(idEstadoAct);
        aristaAct.setDestino(estadoSig);
        estadoAct = estadoSig;
        aristaAct = estadoAct.new Arista( estadoSig );
        estadoAct.agregarArista( aristaAct );
    }

    public void sigToken(Token token) {
        programa.agregarAutomata(
                new Automata( token, estadoIn )
        );
            if( token instanceof TokenError) sigEstado();
        estadoAct.setAceptacion(true);
        reiniciarAutomata();
    }

    //GET/SET:
    public void setEstadoTypeAct(EstadoType estadoTypeAct) {
        this.estadoTypeAct = estadoTypeAct;
    }
}
