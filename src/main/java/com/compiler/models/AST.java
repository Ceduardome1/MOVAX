//Arbol Sintactico Abstracto Resumido
package com.compiler.models;

import java.util.LinkedList;
import java.util.List;

import com.compiler.engine.models.NodoParseTree;
import com.compiler.models.tokensLexicos.types.ProductionType;
import com.compiler.models.tokensLexicos.types.TokenType;

public class AST {

    private ASTNode root;
    
    public AST(NodoParseTree arbolSintactico) {
        this.root = toAST( arbolSintactico );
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

        if (hijos.isEmpty()) {
            if (n.getToken() == null) 
                return null;
            ASTNode leaf = new ASTNode(n.getToken());
            leaf.setProdType(n.getProdType());
            return leaf;
        }

        if (n.getProdType() == ProductionType.ASIGNACION) {
            ASTNode assignNode = null;
            for (ASTNode h : hijos) {
                if (esNodoAssign(h)) {
                    assignNode = h;
                    break;
                }
            }
            if (assignNode != null) {
                assignNode.getHijosAST().clear();
                for (ASTNode h : hijos) {
                    if (h != assignNode) 
                        assignNode.getHijosAST().add(h);
                }
                ASTNode asigAst = new ASTNode(n.getToken());
                asigAst.setProdType(n.getProdType());
                asigAst.getHijosAST().add(assignNode);
                return asigAst;
            }
        }

        // Manejo especial para declaraciones con inicializacion
        if (n.getProdType() == ProductionType.DECLARACION) {
            ASTNode initNode = null;
            for (ASTNode h : hijos) {
                if (h.getProdType() == ProductionType.INIT) {
                    initNode = h;
                    break;
                }
            }
            if (initNode != null) {
                ASTNode assignNode = null;
                ASTNode exprNode = null;
                for (ASTNode h : initNode.getHijosAST()) {
                    if (esNodoAssign(h)) {
                        assignNode = h;
                    } else if (exprNode == null) {
                        exprNode = h;
                    }
                }
                if (assignNode != null) {
                    assignNode.getHijosAST().clear();
                    ASTNode typeNode = null;
                    ASTNode varNode = null;
                    for (ASTNode h : hijos) {
                        if (typeNode == null && esTipoDato(h)) 
                            typeNode = h;
                        if (h.getToken() != null 
                            && h.getToken().getTokenType() == TokenType.IDENTIFIER) {
                            varNode = h;
                            break;
                        }
                    }
                    if (varNode != null) 
                        assignNode.getHijosAST().add(varNode);
                    if (exprNode != null) 
                        assignNode.getHijosAST().add(exprNode);
                    ASTNode declAst = new ASTNode(n.getToken());
                    declAst.setProdType(n.getProdType());
                    if (typeNode != null) 
                        declAst.getHijosAST().add(typeNode);
                    declAst.getHijosAST().add(assignNode);
                    return declAst;
                }
            }
        }

        ASTNode ast = new ASTNode(n.getToken());

        ast.setProdType(n.getProdType());
        ast.getHijosAST().addAll(hijos);

        return ast;
    }

    private static boolean esNodoAssign(ASTNode n) {
        return n.getToken() != null && n.getToken().getTokenType() == TokenType.ASSIGN;
    }
    
    private static boolean esTipoDato(ASTNode n) {
        if (n.getToken() == null || n.getToken().getTokenType() == null)
            return false;
        switch (n.getToken().getTokenType()) {
            case INT:
            case REAL:
            case CHAR:
            case STRING:
            case BOOL:
            case LONG:
            case DOUBLE:
                return true;
            default:
                return false;
        }
    }

    public ASTNode getRoot() {
        return root;
    }

    public void setRoot(ASTNode root) {
        this.root = root;
    }

}