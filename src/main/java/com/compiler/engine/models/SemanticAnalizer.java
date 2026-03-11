package com.compiler.engine.models;

import java.util.List;

import com.compiler.models.TablaSimbolos;
import com.compiler.models.tokensLexicos.Simbol;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.DataType;

public class SemanticAnalizer {
    private TablaSimbolos symbols = new TablaSimbolos();
    private DataType currentFunctionReturn;
    private String currentFunctionName;
    private List<Parametro> currentFunctionParams;

    public void analyze(NodoParseTree root) {
        symbols.pushScope(); // global
        visit(root);
        symbols.popScope();
    }

    private void visit(NodoParseTree node) {
        if (node == null) return;

        switch (node.getNombre()) {
            case "PROGRAMA":
                for (NodoParseTree h : node.getHijos()) 
                    visit(h);
                break;

            case "BLOQUE":
                symbols.pushScope();
                for (NodoParseTree h : node.getHijos()) visit(h);
                symbols.popScope();
                break;

            case "FUNCION":
                // 1) extraer tipo + identificador
                Token tokenRet = node.getHijos().get(0).getToken();
                Token tokenId = node.getHijos().get(1).getToken();
                                
                // 2) set currentFunctionReturn
                currentFunctionReturn = DataType.fromToken(tokenRet);

                // 3) insertar en tabla
                symbols.InsertarSimbolo(new Simbol(tokenId, currentFunctionReturn));

                // 4) insertar parámetros (si los hay)

                
                break;

            case "PARAMS":
                

            case "DECLARACION":
                // extraer tipo + identificador
                // validar duplicados en mismo scope
                break;

            case "ASIGNACION":
                // validar variable
                // tipoLHS vs inferType(RHS)
                break;

            case "IF":
            case "FOR":
                // inferType(cond) == BOOLEANO ?
                break;

            case "RETURN":
                // comparar con currentFunctionReturn
                break;

            default:
                for (NodoParseTree h : node.getHijos()) 
                    visit(h);
        }
    }

    private DataType inferType(NodoParseTree expr) {
        // resolver por token/nombre y operadores
        return DataType.ENTERO; // ejemplo
    }
}

class Parametro {
    String nombre;
    DataType tipo;

    public Parametro(String nombre, DataType tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }
}

