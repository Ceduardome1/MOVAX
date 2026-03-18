package com.compiler.engine.models;

import java.util.LinkedList;
import java.util.List;

import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.models.exceptions.CompilExceptionType;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.AST;
import com.compiler.models.TablaSimbolos;
import com.compiler.models.tokensLexicos.Simbol;
import com.compiler.models.tokensLexicos.SimbolFunction;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.DataType;
import com.compiler.models.tokensLexicos.types.TokenType;

public class SemanticAnalizer {
    private TablaSimbolos symbols = new TablaSimbolos();
    private AST ast;
    private DataType currentFunctionReturn;
    private Token currentFunctionNameToken;
    private List<Parametro> currentFunctionParams;
    private final ProgramService programa;

    public SemanticAnalizer(ProgramService programa) {
        this.programa = programa;
    }

    public void analyze( ) {
        NodoParseTree arbolSintactico = programa.getArbolSintactico();
        this.ast = new AST(arbolSintactico);

        symbols.pushScope(); // global
        visit(ast.getRoot());
        symbols.popScope();

        programa.setException( new CompilException(CompilExceptionType.SEMANTICO) );
    }

    private void visit(NodoParseTree node) {
        if (node == null)
            return;

        if (node.esDespreciableParaAST())
            return;

        switch (node.getProdType()) {

            case PROGRAMA:
                for (NodoParseTree h : node.getHijos())
                    visit(h);
                return;

            case BLOQUE:
                symbols.pushScope();
                for (NodoParseTree h : node.getHijos())
                    visit(h);
                symbols.popScope();
                return;

            case FUNCION:

                // extraer tipo + identificador
                Token tokenRet = node.getHijos().get(0).getToken();
                Token tokenId = node.getHijos().get(1).getToken();

                // set currentFunctionReturn y Name
                currentFunctionReturn = DataType.fromToken(tokenRet);
                currentFunctionNameToken = tokenId;

                // params + body
                NodoParseTree paramsNode = null;
                NodoParseTree bloqueNode = null;

                // recorrer hijos para encontrar params y bloque
                for (NodoParseTree h : node.getHijos()) {
                    if (h.getProdType() == ProductionType.PARAMS) 
                        paramsNode = h;

                    else if (h.getProdType() == ProductionType.BLOQUE) 
                        bloqueNode = h;
                    
                }

                // construir currentFunctionParams
                currentFunctionParams = buildParams(paramsNode);

                // validar firma + insertar simbolo (declaracion o definicion segun tenga bloque o no)
                boolean hasBody = bloqueNode != null;
                SimbolFunction newFunc = new SimbolFunction(
                    currentFunctionNameToken,
                    currentFunctionReturn,
                    currentFunctionParams,
                    true,
                    hasBody
                );

                // validar redeclaraciones/definiciones
                Simbol existing = symbols.getTabla().get(tokenId.getLexema());

                // si no existe, insertar directamente
                if (existing == null) 
                    symbols.InsertarSimbolo(newFunc);
                
                // si existe, validar que sea funcion y que tenga firma compatible
                else if (existing instanceof SimbolFunction) {

                    // si ya existe una función con ese nombre, validar firma
                    SimbolFunction existingFunc = (SimbolFunction) existing;

                    // si la firma no es compatible, reportar error
                    if (!existingFunc.sameSignature(currentFunctionReturn, currentFunctionParams))
                        agregarError(tokenId, "Firma de función no compatible con declaración previa");
                    
                    // si la firma es compatible, permitir redeclaracion, pero validar definicion
                    if (hasBody) {
                        if (existingFunc.isDefined()) 
                            agregarError(tokenId, "Función ya definida previamente");
                        else 
                            existingFunc.setDefined(true); // actualizar a definida
                        
                    } else {
                        agregarError(tokenId, "Declaración redundante de función con firma ya declarada");
                    }
                } else {
                    // ya existe un simbolo no función con ese nombre: error de redeclaracion
                    agregarError(tokenId, "Error semántico: Ya existe un símbolo no función con ese nombre");
                }

                if (hasBody) 
                    visit(bloqueNode);
                
                return;

            case PARAMS:
                // params se procesan en FUNCION
                return;

            case DECLARACION:
                // extraer tipo + identificador

                Token tokenTipo = node.getHijos().get(0).getToken();
                Token tokenVarId = node.getHijos().get(1).getToken();

                DataType varType = DataType.fromToken(tokenTipo);
                String varName = tokenVarId.getLexema();

                if (symbols.yaDeclarado(varName)) {
                    agregarError(tokenVarId, "Variable '" + varName + "' ya declarada");
                    return;
                }

                // insertar simbolo
                symbols.InsertarSimbolo(new Simbol(tokenVarId, varType));

                return;

            case ASIGNACION:
                // validar variable
                return;

            case IF:
            case FOR:
                // inferType(cond) == BOOLEANO ?
                return;

            case RETURN:
                // comparar con currentFunctionReturn
                // si hay
                return;

            default:
                for (NodoParseTree h : node.getHijos())
                    visit(h);
        }
    }

    private List<Parametro> buildParams(NodoParseTree paramsNode) {

        List<Parametro> params = new LinkedList<>();
        if (paramsNode == null) 
            return params;
        
        for (NodoParseTree h : paramsNode.getHijos()) {
            Token tokenParamType = h.getHijos().get(0).getToken();
            Token tokenParamId = h.getHijos().get(1).getToken();

            DataType paramType = DataType.fromToken(tokenParamType);
            String paramName = tokenParamId.getLexema();

            params.add(new Parametro(paramName, paramType));
        }
        return params;
    }

    private void agregarError(Token token, String msg) {
        programa.agregarError(token, msg);
    }
}
