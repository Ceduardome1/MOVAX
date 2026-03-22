//Centralizar las salidas del compilador.
package com.compiler.models;

import com.compiler.engine.models.NodoParseTree;
import com.core.dsa.ListaDoble;
import com.vm.logic.data.Segmento;

public class Programa {

    private Bloque instrucciones;
    private TablaSimbolos simbolos;
    private NodoParseTree parseTree;
    private AST ast;
    private Segmento data, code, pila;
    private final ListaDoble< Automata > regex;

    public Programa() {
        this.regex = new ListaDoble<>();
    }

    public void reset() {
        instrucciones = null;
        simbolos = null;
        parseTree = null;
        ast = null;
        data = code = pila = null;
        regex.limpiar();
    }

//SETTERS:
    public void setSimbolos(TablaSimbolos simbolos) {
        this.simbolos = simbolos;
    }
    public void setAst(AST ast) {
        this.ast = ast;
    }
    public void setInstrucciones(Bloque instrucciones) {this.instrucciones = instrucciones;}
    public void setParseTree(NodoParseTree parseTree) {
        this.parseTree = parseTree;
    }
    public void agregarAutomata( Automata automata) {
        regex.MeterFin( automata );
    }
    public void agregarInstrucciones(Bloque bloqueRoot ) {
        instrucciones = bloqueRoot;
    }
    public void setSegmentoDatos(Segmento segmento) {this.data = segmento;}
    public void setSegmentoCodigo(Segmento segmento) {this.code = segmento;}
    public void setSegmentoPila(Segmento segmento) {this.pila = segmento;}

    //GETTERS:
    public Bloque getInstrucciones() {
        return instrucciones;
    }
    public ListaDoble<Automata> getRegex() {
        return regex;
    }
    public TablaSimbolos getSimbolos() {
        return simbolos;
    }
    public NodoParseTree getParseTree() {
        return parseTree;
    }
    public AST getAst() {
        return ast;
    }
    public Segmento getSegmentoCodigo() {return code;}
    public Segmento getSegmentoPila() {return pila;}
    public Segmento getSegmentoDatos() {return data;}

}
