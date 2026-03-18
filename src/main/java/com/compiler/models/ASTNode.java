package com.compiler.models;

import java.util.LinkedList;

import com.compiler.engine.models.NodoParseTree;
import com.compiler.models.tokensLexicos.Token;

public class ASTNode extends NodoParseTree {

    private LinkedList<ASTNode> hijos = new LinkedList<>();

    public ASTNode(Token token) {
        super(token);
    }

    public LinkedList<ASTNode> getHijosAST() {
        return hijos;
    }

    @Override
    public LinkedList<NodoParseTree> getHijos() {
        return (LinkedList<NodoParseTree>) (LinkedList<?>) hijos;
    }

    public void setHijos(LinkedList<ASTNode> hijos) {
        this.hijos = hijos;
    }

    public String imprimirArbol() {
        return imprimirArbol("", true);
    }

    private String imprimirArbol(String prefijo, boolean esUltimo) {
        StringBuilder sb = new StringBuilder();

        sb.append(prefijo);
        sb.append(esUltimo ? "`-- " : "|-- ");
        sb.append(getProdType() != null ? getProdType().name() : "");

        if (getToken() != null && getToken().getTokenType() != null) {
            sb.append(getToken().getLexema());
        }

        sb.append("\n");

        for (int i = 0; i < hijos.size(); i++) {
            boolean ultimoHijo = (i == hijos.size() - 1);
            String nuevoPrefijo = prefijo + (esUltimo ? "    " : "|   ");
            sb.append(hijos.get(i).imprimirArbol(nuevoPrefijo, ultimoHijo));
        }

        return sb.toString();
    }
}
