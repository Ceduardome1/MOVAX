//Arbol Sintactico Abstracto Resumido
package com.compiler.models;

import java.util.LinkedList;
import java.util.List;

import com.compiler.engine.models.NodoParseTree;

public class AST {

    private ASTNode root;
    
    public AST(NodoParseTree arbolSintactico) {
        this.root = toAST(arbolSintactico);        
    }

    private ASTNode toAST(NodoParseTree n) {
        if (n == null) 
            return null;
        if (n.getToken() != null && n.esDespreciableParaAST()) 
            return null;

        List<ASTNode> hijos = new LinkedList<>();

        for (NodoParseTree h : n.getHijos()) {
            ASTNode ah = toAST(h);
            if (ah != null) 
                hijos.add(ah);
        }

        if (hijos.size() == 1) 
            return hijos.get(0);
        
        if (hijos.isEmpty()) 
            return null;
    

        ASTNode ast = new ASTNode(n.getToken());

        ast.setProdType(n.getProdType());
        ast.getHijosAST().addAll(hijos);
        
        return ast;
    }

    public ASTNode getRoot() {
        return root;
    }

    public void setRoot(ASTNode root) {
        this.root = root;
    }

}
