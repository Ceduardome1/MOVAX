package com.interaction.graficable;

import java.util.LinkedList;
import java.util.List;

import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.ProductionType;

public class NodoParseTree {

    private ProductionType prodType;
    private Token token;
    private List<NodoParseTree> hijos;

    public NodoParseTree( ProductionType prodType, Token token ) {
        this.prodType = prodType;
        this.token = token;
        this.hijos = new LinkedList<>();
    }

    public NodoParseTree(Token token) {
        this( null, token);
    }

    public NodoParseTree(ProductionType pT) {
        this( pT, null);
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
            sb.append(token.getLexema());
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

    public boolean esDespreciableParaAST() {
        // Solo despreciar tokens de puntuación; los nodos sin token (no terminales)
        // no deben descartarse, y los terminales con prodType null tampoco.
        if (this.token == null)
            return false;

        switch (this.token.getTokenType()) {
            case LBRACE: return true;
            case RBRACE: return true;
            case LPAREN: return true;
            case RPAREN: return true;
            case SEMICOLON: return true;
            case COMMA: return true;
            default: return false;
        }
    }
}
