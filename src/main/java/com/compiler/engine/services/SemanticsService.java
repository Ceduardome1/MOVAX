package com.compiler.engine.services;

import com.compiler.engine.models.NodoParseTree;
import com.compiler.models.AST;
import com.compiler.models.Bloque;

public class SemanticsService {

    void runAnalysis(NodoParseTree parseTree) {

        recorrerParseTree(parseTree);

        // 1. Obtener el AST del bloque principal
        AST mainAST = toAST(parseTree);

        // 2. Recorrer el AST bloque por bloque, verificando semántica
        
        

        // 3. Si encuentra un error, reportarlo
        // 4. Si no encuentra errores, indicar que el análisis semántico fue exitoso
    }


    void checkSemantics() {

    }

    private AST checkBloque(Bloque subTree) {
        return null;

    }

    
    private AST toAST(NodoParseTree nodo) {

        //Recorrer el nodo y sus hijos, construyendo el AST correspondiente


        return null;
    }
    
    private void recorrerParseTree(NodoParseTree nodo) {
        if (nodo == null) return;

        if (nodo.esTerminal()) {
            System.out.println("Terminal: " + nodo.getToken().getTokenType() + " -> " + nodo.getToken().getLexema());
            return;
        }

        System.out.println("No terminal: " + nodo.getToken().getTokenType());

        for (NodoParseTree hijo : nodo.getHijos()) {
            recorrerParseTree(hijo);
        }
    }



}
