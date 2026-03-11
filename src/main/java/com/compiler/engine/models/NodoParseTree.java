package com.compiler.engine.models;

import java.util.LinkedList;
import java.util.List;

import com.compiler.models.tokensLexicos.Token;

public class NodoParseTree {

    private String nombre = "";
    private Token token = null;
    private LinkedList<NodoParseTree> hijos = new LinkedList<>();

    public NodoParseTree(String nombre, Token token) {
        this.nombre = nombre;
        this.token = token;
        if (this.hijos == null) {
            this.hijos = new LinkedList<>();
        }
    }

    public NodoParseTree(String nombre) {
        this.nombre = nombre;
    }

    public NodoParseTree(Token token) {
        this.token = token;
        if (this.nombre == null || this.nombre.isEmpty()) {
            this.nombre = token != null ? token.getTokenType().name() : "";
        }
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
        sb.append(getEtiquetaNodo());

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

    private String getEtiquetaNodo() {
        if (nombre != null && !nombre.isEmpty()) {
            return nombre;
        }
        if (token != null && token.getTokenType() != null) {
            return token.getTokenType().name();
        }
        return "<nodo>";
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("NodoParseTree{");
        if (token != null) {
            sb.append("tipo='").append(token.getTokenType().name()).append('\'');
            if (token.getLexema() != null && !token.getLexema().isEmpty()) {
                sb.append(", lexema='").append(token.getLexema()).append('\'');
            }
            sb.append(", linea=").append(token.getLinea());
            sb.append(", columna=").append(token.getColumna());
        } else {
            sb.append("nombre='").append(nombre).append('\'');
        }
        sb.append(", hijos=").append(hijos.size());
        sb.append('}');
        return sb.toString();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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
}
