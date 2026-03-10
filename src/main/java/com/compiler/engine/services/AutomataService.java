package com.compiler.engine.services;

import com.compiler.models.Automata;
import com.compiler.models.Estado;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.EstadoType;
import com.core.dsa.Par;

public class AutomataService {

    private final ProgramService programa;
    private Estado< Integer, Par<EstadoType, Character> >
            estadoIn, estadoAct, estadoSig;
    private EstadoType estadoTypeAct;
    private Integer idEstadoAct;

    public AutomataService( ProgramService programa ) {
        this.programa = programa;
        reiniciarAutomata();
    }

    private void reiniciarAutomata() {
        idEstadoAct = 0;
        estadoTypeAct = null;
        estadoAct = new Estado<>(idEstadoAct, false);
        estadoIn = estadoSig = estadoAct;
    }

    public void sigArista(char carAct) {
        Par arista = new Par<>(estadoTypeAct, carAct);
        estadoAct.agregarArista(estadoSig, arista);
        estadoAct = estadoSig;
    }

    public void sigEstado() {
        sigEstado(false);
    }

    public void sigEstado(boolean aceptacion) {
        estadoSig = new Estado<>(idEstadoAct, aceptacion);
        //estadoAct.setVecino( aristaAct, estadoSig);
        estadoAct = estadoSig;
    }

    public void sigToken(Token token) {
        programa.agregarAutomata(
                new Automata( token, estadoIn )
        );
        reiniciarAutomata();
    }

}
