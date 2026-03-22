//Centralizar las salidas del compilador.
package com.compiler.models;

import com.compiler.engine.models.NodoParseTree;
import com.core.dsa.ListaDoble;

public class Programa {

    private Bloque instrucciones;
    private final ListaDoble< Automata > regex;
    private TablaSimbolos simbolos;
    private NodoParseTree parseTree;
    private AST ast;

    public Programa() {
        this.regex = new ListaDoble<>();
    }

    public Bloque getInstrucciones() {
        return instrucciones;
    }

    public void setInstrucciones(Bloque instrucciones) {
        this.instrucciones = instrucciones;
    }

    public ListaDoble<Automata> getRegex() {
        return regex;
    }

    public TablaSimbolos getSimbolos() {
        return simbolos;
    }

    public void setSimbolos(TablaSimbolos simbolos) {
        this.simbolos = simbolos;
    }

    public NodoParseTree getParseTree() {
        return parseTree;
    }

    public void setParseTree(NodoParseTree parseTree) {
        this.parseTree = parseTree;
    }

    public AST getAst() {
        return ast;
    }

    public void setAst(AST ast) {
        this.ast = ast;
    }

    public void agregarAutomata( Automata automata) {
        regex.MeterFin( automata );
    }

    public void reset() {
        instrucciones = null;
        simbolos = null;
        parseTree = null;
        ast = null;
        regex.limpiar();
    }

    public void agregarInstrucciones(Bloque bloqueRoot ) {
        instrucciones = bloqueRoot;
    }

}
