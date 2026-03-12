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

    public void setHijos(LinkedList<ASTNode> hijos) {
        this.hijos = hijos;
    }
}
