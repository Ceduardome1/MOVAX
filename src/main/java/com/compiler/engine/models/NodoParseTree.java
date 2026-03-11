package com.compiler.engine.models;

import java.util.LinkedList;
import java.util.List;

import com.compiler.models.tokensLexicos.Token;

public class NodoParseTree {

    private ProductionType prodType;
    private Token token = null;
    private LinkedList<NodoParseTree> hijos = new LinkedList<>();

    public NodoParseTree(ProductionType prodType, Token token) {
        this.prodType = prodType;
        this.token = token;
        if (this.hijos == null) {
            this.hijos = new LinkedList<>();
        }
    }

    public NodoParseTree(Token token) {
        this.token = token;
    }

    public NodoParseTree(ProductionType pT) {
        this.prodType = pT;
    }

    // Agregar un hijo al nodo
    public void agregarHijo(NodoParseTree hijo) {
        if (hijo != null) {
            this.hijos.add(hijo);
            // VISTA.dibujarNodo(this, hijo);
        }
    }

    public String imprimirArbol() {
        return imprimirArbol("", true);
    }

    private String imprimirArbol(String prefijo, boolean esUltimo) {
        StringBuilder sb = new StringBuilder();

        // Imprimir el nodo actual
        sb.append(prefijo);
        sb.append(esUltimo ? "`-- " : "|-- ");
        sb.append(getProdType() != null ? getProdType().name() : "");

        // Agregar lexema si existe
        if (this.token != null && token.getTokenType() != null) {
            sb.append(" (").append(token.getLexema()).append(")");
        }

        sb.append("\n");

        // Imprimir los hijos
        for (int i = 0; i < hijos.size(); i++) {
            boolean ultimoHijo = (i == hijos.size() - 1);
            String nuevoPrefijo = prefijo + (esUltimo ? "    " : "|   ");
            sb.append(hijos.get(i).imprimirArbol(nuevoPrefijo, ultimoHijo));
        }

        return sb.toString();
    }


    public List<NodoParseTree> getHijos() {
        return hijos;
    }

    public boolean esTerminal() {
        return hijos.isEmpty();
    }

    public Token getToken() {
        return token;
    }

    public void setToken(Token token) {
        this.token = token;
    }

    public ProductionType getProdType() {
        return prodType;
    }

    public void setProdType(ProductionType prodType) {
        this.prodType = prodType;
    }
}
