//Centralizar las salidas del compilador.
package com.compiler.models;

import com.compiler.engine.models.NodoParseTree;
import com.compiler.engine.models.exceptions.CompilException;
import com.core.dsa.ListaDoble;

public class Programa {

    private Bloque instrucciones;
    private ListaDoble< Automata > regex;
    private TablaSimbolos simbolos;
    private NodoParseTree parseTree;
    private AST ast;

    public Bloque getInstrucciones() {
        return instrucciones;
    }

    public void setInstrucciones(Bloque instrucciones) {
        this.instrucciones = instrucciones;
    }

    public ListaDoble<Automata> getRegex() {
        return regex;
    }

    public void setRegex(ListaDoble<Automata> regex) {
        this.regex = regex;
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

}
