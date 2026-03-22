package com.compiler.engine.models;

import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.models.exceptions.CompilExceptionType;
import com.compiler.engine.services.GroupingService;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.AST;
import com.compiler.models.ASTNode;
import com.compiler.models.TablaSimbolos;
import com.compiler.models.tokensLexicos.Parametro;
import com.compiler.models.tokensLexicos.Simbol;
import com.compiler.models.tokensLexicos.SimbolFunction;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.DataType;
import com.compiler.models.tokensLexicos.types.ProductionType;
import com.compiler.models.tokensLexicos.types.TokenType;

public class SemanticAnalizer {

    private TablaSimbolos symbols = new TablaSimbolos();
    private AST ast;
    private final ProgramService programa;
    private final GroupingService groupingService;


    private DataType currentFunctionReturn;
    private Token currentFunctionNameToken;
    private List<Parametro> currentFunctionParams;
    private Stack<DataType> pilaDeTiposCalculo = new Stack<>();
    private int loopDepth = 0;

    public SemanticAnalizer(ProgramService programa) {
        this.programa = programa;
        this.groupingService = new GroupingService( programa );
    }

    public void analyze() throws CompilException {

        NodoParseTree arbolSintactico = programa.getArbolSintactico();
        this.ast = new AST( arbolSintactico );

            if (ast.getRoot() == null) {
                programa.setException(new CompilException(CompilExceptionType.SEMANTICO));
                Token dummy = new Token(0, 0, null, "<ast-vacio>");
                agregarError(dummy, "AST vacío: no hay nodos significativos para analizar.");
                return;
            }

        //Funciones definidas por el lenguaje
        //hasta la version beta solo es printf y sizeOf
        List<Parametro> printfParams = new LinkedList<>();
        printfParams.add(new Parametro("format", DataType.CADENA));
        symbols.InsertarSimbolo(
            new SimbolFunction(
                new Token(0, 0, TokenType.IDENTIFIER, "printf"),
                DataType.ENTERO,
                printfParams,
                true,
                true
            )
        );

        List<Parametro> sizeOfParams = new LinkedList<>();
        sizeOfParams.add(new Parametro("value", DataType.ENTERO));
        symbols.InsertarSimbolo(
            new SimbolFunction(
                new Token(0, 0, TokenType.IDENTIFIER, "sizeof"),
                DataType.ENTERO,
                sizeOfParams,
                true,
                true
            )
        );

        visit( ast.getRoot() );

        this.programa.lanzarErrores();

    }

    private void visit(ASTNode node) {

        if (node == null)
            return;

        if (node.getProdType() == null) {
            handleTerminalNode(node);
            return;
        }

        groupingService.evaluarToken( node );

        if (node.esDespreciableParaAST()) 
            return;

        switch ( node.getProdType() ) {

            case PROGRAMA:
                handlePrograma(node);
                break;

            case BLOQUE:
                handleBloque(node);
                break;

            case FUNCION: PARAMS:// params se procesan en FUNCION
                handleFuncion(node);
                break;

            case DECLARACION:
                handleDeclaracion(node);
                break;

            case ASIGNACION:
                handleAsignacion(node);
                break;

            case IF:
                handleIf(node);
                break;
            
            case FOR:
                handleFor(node);
                break;

            case WHILE:
                handleWhile(node);
                break;

            case RETURN:
                handleReturn(node);
                break;

            case LLAMADA:
                handleLlamada(node);
                break;

            case CALCULO:
                handleCalculo(node);
                break;

            case ARRAY_ACCESS:
                handleArrayAccess(node);
                break;
            default:
                for (ASTNode h : node.getHijosAST())
                    visit(h);
        }
    }

    
    private void handleWhile(ASTNode node) {
        if (node == null)
            return;

        Token whileToken = node.getToken();
        ASTNode conditionNode = findConditionNode(node);

        loopDepth++;

            for (ASTNode h : node.getHijosAST()) {
                if (h == null)
                    continue;

                if (h == conditionNode) {
                    continue;
                }

                visit(h);
            }

        loopDepth--;


        if (conditionNode == null)
            return;

        DataType conditionType = inferExpressionType(conditionNode);
        if (conditionType != null && conditionType != DataType.BOOLEANO) {
            Token errorToken = whileToken != null ? whileToken : findFirstToken(conditionNode);
            if (errorToken != null)
                agregarError(errorToken, "La condicion del while debe ser de tipo BOOLEANO");
        }
    }

    private void handleArrayAccess(ASTNode node) {
        if (node == null)
            return;

        inferLValueType(node);

        ASTNode indexNode = findArrayIndexNode(node);
        if (indexNode == null)
            return;
        DataType indexType = inferExpressionType(indexNode);
        if (indexType != null && indexType != DataType.ENTERO && indexType != DataType.LONG) {
            Token errorToken = findFirstToken(indexNode);
            if (errorToken != null)
                agregarError(errorToken, "El indice del arreglo debe ser entero");
        }
    }

    private void handleIf(ASTNode node) {
        if (node == null)
            return;

        Token ifToken = node.getToken();
        ASTNode conditionNode = findConditionNode(node);

        for (ASTNode h : node.getHijosAST()) {
            if (h == null)
                continue;

            if (h == conditionNode) {
                continue;
            }

            if (!h.esTerminal() || h.getProdType() == ProductionType.BLOQUE)
                visit(h);
        }

        if (conditionNode == null)
            return;

        DataType conditionType = inferExpressionType(conditionNode);
        if (conditionType != null && conditionType != DataType.BOOLEANO) {
            Token errorToken = ifToken != null ? ifToken : findFirstToken(conditionNode);
            if (errorToken != null)
                agregarError(errorToken, "La condicion del if debe ser de tipo BOOLEANO");
        }
    }

    private ASTNode findConditionNode(ASTNode node) {
        if (node == null)
            return null;

        for (ASTNode h : node.getHijosAST()) {
            if (h == null || h.getProdType() == ProductionType.BLOQUE)
                continue;

            Token token = h.getToken();
            if (token != null) {
                TokenType tokenType = token.getTokenType();
                if (tokenType == TokenType.IF || tokenType == TokenType.WHILE || tokenType == TokenType.ELSE)
                    continue;
            }

            return h;
        }

        return null;
    }

    private void handleFor(ASTNode node) {
        if (node == null) 
            return;

        symbols.pushScope();
        loopDepth++;

            for (ASTNode h : node.getHijosAST()) {
                if (h == null)
                    continue;

                if (h.esTerminal())
                    continue;

                switch (h.getProdType()) {
                    case DECLARACION:
                        handleDeclaracion(h);
                        break;
                    case ASIGNACION:
                        handleAsignacion(h);
                        break;
                    case CALCULO:
                        inferExpressionType(h);
                        break;
                    case FOR_INCREMENTO:
                        for (ASTNode inc : h.getHijosAST())
                            visit(inc);
                        break;
                    case BLOQUE:
                        visit(h);
                        break;
                    default:
                        visit(h);
                        break;
                }
            }
        loopDepth--;
        symbols.popScope();
    }

    private void handleTerminalNode(ASTNode node) {
        Token token = node.getToken();
        if (token == null || token.getTokenType() == null)
            return;

        if ((token.getTokenType() == TokenType.CONTINUE || token.getTokenType() == TokenType.BREAK) && loopDepth <= 0)
            agregarError(token, "La sentencia '" + token.getLexema() + "' solo puede usarse dentro de un ciclo");
    }

    private void handleCalculo(ASTNode node) {
        inferExpressionType(node);
    }

    private void handleReturn(ASTNode node) {
        if (node == null)
            return;

        Token returnToken = null;
        ASTNode exprNode = null;

        for (ASTNode h : node.getHijosAST()) {
            if (h.getToken() != null && h.getToken().getTokenType() == TokenType.RETURN) {
                returnToken = h.getToken();
            } else if (exprNode == null) {
                exprNode = h;
            }
        }

        if (currentFunctionReturn == null) {
            if (returnToken != null)
                agregarError(returnToken, "Sentencia return fuera de una funcion");
            return;
        }

        if (exprNode == null) {
            if (currentFunctionReturn != DataType.VOID) {
                Token errTok = returnToken != null ? returnToken : currentFunctionNameToken;
                if (errTok != null)
                    agregarError(errTok, "Se esperaba un valor de retorno de tipo " + currentFunctionReturn);
            }
            return;
        }

        DataType exprType = inferExpressionType(exprNode);
        if (exprType == null)
            return;

        if (currentFunctionReturn == DataType.VOID) {
            Token errTok = returnToken != null ? returnToken : exprNode.getToken();
            if (errTok != null)
                agregarError(errTok, "No se puede retornar un valor en una funcion void");
            return;
        }

        if (exprType == DataType.VOID) {
            Token errTok = returnToken != null ? returnToken : exprNode.getToken();
            if (errTok != null)
                agregarError(errTok, "No se puede retornar una expresion void");
            return;
        }

        if (!isAssignable(currentFunctionReturn, exprType)) {
            Token errTok = returnToken != null ? returnToken : exprNode.getToken();
            if (errTok != null)
                agregarError(errTok, "Tipos incompatibles en retorno: " + currentFunctionReturn + " = " + exprType);
        }
    }

    private void agregarError(Token token, String msg) {
        programa.agregarError(token, msg);
    }

    private Token findFirstToken(ASTNode node) {
        if (node == null)
            return null;

        if (node.getToken() != null)
            return node.getToken();

        for (ASTNode h : node.getHijosAST()) {
            Token token = findFirstToken(h);
            if (token != null)
                return token;
        }

        return null;
    }

    private ASTNode findArrayIndexNode(ASTNode node) {
        if (node == null || node.getProdType() != ProductionType.ARRAY_ACCESS)
            return null;

        for (ASTNode h : node.getHijosAST()) 
            if (h != null && h.getProdType() == ProductionType.CALCULO)
                return h;

        return null;
    }


    private void handleAsignacion(ASTNode node) {

        if (node == null)
            return;

        ASTNode assignNode = node;
        if (node.getProdType() == ProductionType.ASIGNACION) {
            if (node.getHijosAST().isEmpty())
                return;
            assignNode = node.getHijosAST().get(0);
        }

        if (assignNode.getToken() == null || assignNode.getToken().getTokenType() != TokenType.ASSIGN)
            return;

        if (assignNode.getHijosAST().size() < 2)
            return;

        ASTNode lhs = assignNode.getHijosAST().get(0);
        ASTNode rhs = assignNode.getHijosAST().get(1);

        DataType lhsType = inferLValueType(lhs);
        DataType rhsType = inferExpressionType(rhs);

        if (lhsType == null || rhsType == null)
            return;

        if (rhsType == DataType.VOID) {
            agregarError(assignNode.getToken(), "No se puede asignar una expresion void");
            return;
        }

        if (!isAssignable(lhsType, rhsType)) {
            agregarError(assignNode.getToken(), "Tipos incompatibles en asignacion: " + lhsType + " = " + rhsType);
            return;
        }

        markInitialized(lhs);
    }

    private void handlePrograma(ASTNode node){
        symbols.pushScope();
        for (ASTNode h : node.getHijosAST())
            visit(h);
        symbols.popScope();
    }

    private void handleBloque(ASTNode node){
        symbols.pushScope();
        for (ASTNode h : node.getHijosAST())
            visit(h);
        System.out.println(symbols.toString());
        symbols.popScope();
    }

    private void handleFuncion(ASTNode node){


        // extraer tipo + identificador
        Token tokenRet = node.getHijos().get(0).getToken();
        Token tokenId = node.getHijos().get(1).getToken();

        // set currentFunctionReturn y Name
        currentFunctionReturn = DataType.fromToken(tokenRet);
        currentFunctionNameToken = tokenId;

        // params + body
        ASTNode paramsNode = null;
        ASTNode bloqueNode = null;

        // recorrer hijos para encontrar params y bloque
        for (ASTNode h : node.getHijosAST()) {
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


         if (hasBody) {
            symbols.pushScope();
            if (paramsNode != null) {
                for (ASTNode h : paramsNode.getHijosAST()) {
                    Token tokenParamType = h.getHijosAST().get(0).getToken();
                    Token tokenParamId = h.getHijosAST().get(1).getToken();

                    if (tokenParamType != null && tokenParamType.getTokenType() == TokenType.VOID) {
                        agregarError(tokenParamType, "'void' no es un tipo de dato");
                        continue;
                    }

                    DataType paramType = DataType.fromToken(tokenParamType);
                    String paramName = tokenParamId.getLexema();

                    if (symbols.yaDeclarado(paramName)) {
                        agregarError(tokenParamId, "Variable '" + paramName + "' ya declarada");
                        continue;
                    }

                    Simbol paramSymbol = new Simbol(tokenParamId, paramType, Simbol.getTamaño(paramType) );
                    paramSymbol.setInitialized(true);
                    symbols.InsertarSimbolo(paramSymbol);
                }
            }

            for (ASTNode h : bloqueNode.getHijosAST())
                visit(h);
            symbols.popScope();
        }
    }

    private void handleDeclaracion(ASTNode node) {

        Token tokenTipo = node.getHijos().get(0).getToken();
        Token tokenVarId = node.getHijos().get(1).getToken();

        if (tokenVarId.getTokenType() == TokenType.ASSIGN) 
            tokenVarId = node.getHijosAST().get(1).getHijosAST().get(0).getToken();

        
        if (tokenTipo.getTokenType() == TokenType.VOID) {
            agregarError(tokenTipo, "'void' no es un tipo de dato");
            return;
        }

        boolean isArray = isArrayDecl(node);
        if (isArray && tokenTipo != null && tokenTipo.getTokenType() == TokenType.VOID) {
            agregarError(tokenTipo, "El tipo de dato 'void' no puede ser un arreglo");
            return;
        }

        DataType varType = DataType.fromToken(tokenTipo);
        if (isArray) 
            varType = varType.toArray();
        String varName = tokenVarId.getLexema();

        pilaDeTiposCalculo.push(varType);

        if (symbols.yaDeclarado(varName)) {
            agregarError(tokenVarId, "Variable '" + varName + "' ya declarada");
            return;
        }

        symbols.InsertarSimbolo(new Simbol(tokenVarId, varType, Simbol.getTamaño(varType)));

        // Validar inicializacion si existe (declaracion con asignacion)
        for (ASTNode h : node.getHijosAST()) {
            if (h.getToken() != null && h.getToken().getTokenType() == TokenType.ASSIGN) {
                handleAsignacion(h);
                break;
            }
        }
    }

    private void handleLlamada(ASTNode node) {
        if (node == null)
            return;

        ASTNode callNode = node;
        if (callNode.getProdType() != ProductionType.LLAMADA) 
            for (ASTNode h : callNode.getHijosAST()) 
                if (h.getProdType() == ProductionType.LLAMADA) {
                    callNode = h;
                    break;
                }

        inferCallType(callNode);
    }

    private List<Parametro> buildParams(ASTNode paramsNode) {

        List<Parametro> params = new LinkedList<>();
        if (paramsNode == null) 
            return params;
        
        for (ASTNode h : paramsNode.getHijosAST()) {
            Token tokenParamType = h.getHijosAST().get(0).getToken();
            Token tokenParamId = h.getHijosAST().get(1).getToken();

            DataType paramType = DataType.fromToken(tokenParamType);
            if (isArrayDecl(h))
                paramType = paramType.toArray();
            String paramName = tokenParamId.getLexema();

            params.add(new Parametro(paramName, paramType));
        }
        return params;
    }

    private DataType inferLValueType(ASTNode node) {
        if (node == null)
            return null;

        if (node.getProdType() == ProductionType.ARRAY_ACCESS) {
            if (node.getHijosAST().isEmpty())
                return null;

            ASTNode idNode = node.getHijosAST().get(0);
            Token idToken = idNode != null ? idNode.getToken() : null;
            if (idToken == null || idToken.getTokenType() != TokenType.IDENTIFIER)
                return null;

            Simbol simbolo = getSimbol(idToken.getLexema());
            if (simbolo == null) {
                agregarError(idToken, "Variable '" + idToken.getLexema() + "' no declarada");
                return null;
            }

            if (simbolo instanceof SimbolFunction) {
                agregarError(idToken, "No se puede asignar a una funcion");
                return null;
            }

            DataType arrayType = simbolo.getDataType();
            if (!isArrayType(arrayType)) {
                agregarError(idToken, "La variable '" + idToken.getLexema() + "' no es un arreglo");
                return null;
            }

            ASTNode indexNode = findArrayIndexNode(node);
            if (indexNode != null) {
                DataType indexType = inferExpressionType(indexNode);
                if (indexType != null && indexType != DataType.ENTERO && indexType != DataType.LONG) {
                    agregarError(idToken, "El indice del arreglo debe ser entero");
                }
            }

            return baseType(arrayType);
        }

        Token lhsToken = node.getToken();
        if (lhsToken == null || lhsToken.getTokenType() != TokenType.IDENTIFIER)
            return null;

        Simbol simbolo = getSimbol(lhsToken.getLexema());
        if (simbolo == null) {
            agregarError(lhsToken, "Variable '" + lhsToken.getLexema() + "' no declarada");
            return null;
        }

        if (simbolo instanceof SimbolFunction) {
            agregarError(lhsToken, "No se puede asignar a una funcion");
            return null;
        }

        DataType lhsType = simbolo.getDataType();
        if (isArrayType(lhsType)) {
            agregarError(lhsToken, "No se puede asignar directamente a un arreglo");
            return null;
        }

        return lhsType;
    }

    private DataType inferExpressionType(ASTNode node) {
        return inferExpressionType(node, false);
    }

    private DataType inferExpressionType(ASTNode node, boolean allowArrayReference) {
        if (node == null)
            return null;

        if (node.getProdType() == ProductionType.CALCULO && !node.getHijosAST().isEmpty())
            return inferExpressionType(node.getHijosAST().get(0), allowArrayReference);

        if (node.getProdType() == ProductionType.LLAMADA)
            return inferCallType(node);

        if (node.getProdType() == ProductionType.ARRAY_ACCESS)
            return inferLValueType(node);

        Token token = node.getToken();
        if (token == null || token.getTokenType() == null)
            return null;

        TokenType t = token.getTokenType();

        switch (t) {
            case NUMBER:
                if (token instanceof com.compiler.models.tokensLexicos.TokenValor) {
                    return ((com.compiler.models.tokensLexicos.TokenValor) token).getDataType();
                }
                if (token.getLexema() != null && token.getLexema().contains("."))
                    return DataType.REAL;
                return DataType.ENTERO;
            case STRING:
                return DataType.CADENA;
            case BOOL:
                return DataType.BOOLEANO;
            case IDENTIFIER:
                Simbol simbolo = getSimbol(token.getLexema());
                if (simbolo == null) {
                    agregarError(token, "Variable '" + token.getLexema() + "' no declarada");
                    return null;
                }
                if (simbolo instanceof SimbolFunction) {
                    agregarError(token, "Se esperaba una variable, no una funcion");
                    return null;
                }
                if (!simbolo.isInitialized()) {
                    agregarError(token, "Variable '" + token.getLexema() + "' no inicializada");
                    return null;
                }
                if (isArrayType(simbolo.getDataType())) {
                    if (!allowArrayReference) {
                        agregarError(token, "Uso invalido de arreglo sin indice");
                        return null;
                    }
                }
                return simbolo.getDataType();
            default:
                break;
        }

        if (t == TokenType.NOT) {
            if (node.getHijosAST().isEmpty())
                return null;

            DataType opType = inferExpressionType(node.getHijosAST().get(0), allowArrayReference);
            if (opType != null && opType != DataType.BOOLEANO) {
                agregarError(token, "Operador ! requiere tipo booleano");
                return null;
            }

            return DataType.BOOLEANO;
        }

        if (t.esComparador() || t == TokenType.LAND || t == TokenType.LOR) {
            for (ASTNode h : node.getHijosAST())
                inferExpressionType(h, allowArrayReference);
            return DataType.BOOLEANO;
        }

        if (t == TokenType.UNARY_MINUS || t == TokenType.UNARY_PLUS) {
            if (node.getHijosAST().isEmpty())
                return null;
            DataType opType = inferExpressionType(node.getHijosAST().get(0), allowArrayReference);
            if (opType != null && !isNumericType(opType)) {
                agregarError(token, "Operador unario requiere tipo numerico");
                return null;
            }
            return opType;
        }

        if (t == TokenType.UNARY_AMPERSAND)
            return DataType.PUNTERO;

        if (t == TokenType.UNARY_ASTERISK) {
            if (node.getHijosAST().isEmpty())
                return null;
            return inferExpressionType(node.getHijosAST().get(0), allowArrayReference);
        }

        if (t.esOperador()) {
            if (node.getHijosAST().size() < 2)
                return null;
            DataType left = inferExpressionType(node.getHijosAST().get(0), allowArrayReference);
            DataType right = inferExpressionType(node.getHijosAST().get(1), allowArrayReference);

            if (left == null || right == null)
                return null;

            if (!isNumericType(left) || !isNumericType(right)) {
                agregarError(token, "Operador requiere tipos numericos");
                return null;
            }

            if (t == TokenType.MOD && (!isIntegralType(left) || !isIntegralType(right))) {
                agregarError(token, "Operador % requiere enteros");
                return null;
            }

            return promoteNumeric(left, right);
        }

        return null;
    }

    private DataType inferCallType(ASTNode callNode) {
        if (callNode.getHijosAST().isEmpty())
            return null;

        ASTNode idNode = callNode.getHijosAST().get(0);
        Token idToken = idNode != null ? idNode.getToken() : null;
        if (idToken == null || idToken.getTokenType() != TokenType.IDENTIFIER)
            return null;

        Simbol simbolo = getSimbol(idToken.getLexema());
        if (!(simbolo instanceof SimbolFunction)) {
            agregarError(idToken, "Funcion '" + idToken.getLexema() + "' no declarada");
            return null;
        }

        SimbolFunction func = (SimbolFunction) simbolo;
        List<Parametro> params = func.getParams();
        String functionName = idToken.getLexema();

        List<ASTNode> args = new LinkedList<>();
        if (callNode.getHijosAST().size() > 1) {
            ASTNode argsNode = callNode.getHijosAST().get(1);
            if (argsNode != null && argsNode.getProdType() == ProductionType.ARGUMENTO) {
                args.addAll(argsNode.getHijosAST());
            }
        }

        if ("printf".equals(functionName)) {
            return validatePrintfCall(idToken, args, func);
        }

        if ("sizeof".equals(functionName)) {
            return validateSizeOfCall(idToken, args, func);
        }

        if (params.size() != args.size()) {
            agregarError(idToken, "Numero de argumentos invalido en llamada a '" + idToken.getLexema() + "', se esperaban " + params.size() + " pero se obtuvieron " + args.size());
        } else {
            for (int i = 0; i < params.size(); i++) {
                DataType expected = params.get(i).getTipo();
                DataType actual = inferArgumentType(args.get(i));

                if (actual != null && !isAssignable(expected, actual)) 
                    agregarError(idToken, "Tipo de argumento incompatible en llamada a '" + idToken.getLexema() + "'" + ", se esperaba " + expected.name() + ", pero se obtuvo " + actual.name());
            }
        }

        return func.getDataType();
    }

    private DataType validatePrintfCall(Token idToken, List<ASTNode> args, SimbolFunction func) {
        if (args.isEmpty()) {
            agregarError(idToken, "Numero de argumentos invalido en llamada a 'printf', se esperaban al menos 1 pero se obtuvieron 0");
            return func.getDataType();
        }

        DataType formatType = inferArgumentType(args.get(0));
        if (formatType != null && formatType != DataType.CADENA) {
            agregarError(idToken, "Tipo de argumento incompatible en llamada a 'printf', se esperaba CADENA, pero se obtuvo " + formatType.name());
        }

        for (int i = 1; i < args.size(); i++)
            inferArgumentType(args.get(i));

        return func.getDataType();
    }

    private DataType validateSizeOfCall(Token idToken, List<ASTNode> args, SimbolFunction func) {
        if (args.size() != 1) {
            agregarError(idToken, "Numero de argumentos invalido en llamada a 'sizeof', se esperaban 1 pero se obtuvieron " + args.size());
            return func.getDataType();
        }

        ASTNode arg = args.get(0);
        if (arg != null && arg.getToken() != null && arg.getToken().getTokenType() == TokenType.IDENTIFIER) {
            Simbol simbolo = getSimbol(arg.getToken().getLexema());
            if (simbolo == null) {
                agregarError(arg.getToken(), "Variable '" + arg.getToken().getLexema() + "' no declarada");
                return func.getDataType();
            }
            if (!(simbolo instanceof SimbolFunction))
                return func.getDataType();
        }

        inferArgumentType(arg);
        return func.getDataType();
    }

    private DataType inferArgumentType(ASTNode node) {
        if (node == null)
            return null;

        return inferExpressionType(node, true);
    }

    private Simbol getSimbol(String lexema) {
        TablaSimbolos tabla = symbols;
        while (tabla != null) {
            Simbol s = tabla.getTabla().get(lexema);
            if (s != null)
                return s;
            tabla = tabla.getTablaPadre();
        }
        return null;
    }

    private void markInitialized(ASTNode node) {
        if (node == null)
            return;

        if (node.getProdType() == ProductionType.ARRAY_ACCESS) {
            if (node.getHijosAST().isEmpty())
                return;
            node = node.getHijosAST().get(0);
        }

        Token token = node.getToken();
        if (token == null || token.getTokenType() != TokenType.IDENTIFIER)
            return;

        Simbol simbolo = getSimbol(token.getLexema());
        if (simbolo != null && !(simbolo instanceof SimbolFunction))
            simbolo.setInitialized(true);
    }

    private boolean isAssignable(DataType target, DataType source) {
        if (target == null || source == null)
            return false;
        if (target == source)
            return true;
        if (isArrayType(target) || isArrayType(source))
            return false;
        if (isNumericType(target) && isNumericType(source)) {
            return numericRank(source) <= numericRank(target);
        }
        return false;
    }

    private boolean isArrayType(DataType type) {
        if (type == null)
            return false;
        switch (type) {
            case INT_ARRAY:
            case CHAR_ARRAY:
            case STRING_ARRAY:
            case BOOL_ARRAY:
            case LONG_ARRAY:
            case DOUBLE_ARRAY:
                return true;
            default:
                return false;
        }
    }

    private DataType baseType(DataType arrayType) {
        if (arrayType == null)
            return null;
        switch (arrayType) {
            case INT_ARRAY: return DataType.ENTERO;
            case CHAR_ARRAY: return DataType.CARACTER;
            case STRING_ARRAY: return DataType.CADENA;
            case BOOL_ARRAY: return DataType.BOOLEANO;
            case LONG_ARRAY: return DataType.LONG;
            case DOUBLE_ARRAY: return DataType.DOUBLE;
            default: return arrayType;
        }
    }

    private boolean isNumericType(DataType type) {
        return type == DataType.ENTERO ||
               type == DataType.REAL ||
               type == DataType.CARACTER ||
               type == DataType.LONG ||
               type == DataType.DOUBLE;
    }

    private boolean isIntegralType(DataType type) {
        return type == DataType.ENTERO ||
               type == DataType.CARACTER ||
               type == DataType.LONG;
    }

    private int numericRank(DataType type) {
        switch (type) {
            case CARACTER: return 0;
            case ENTERO: return 1;
            case LONG: return 2;
            case REAL: return 3;
            case DOUBLE: return 4;
            default: return -1;
        }
    }

    private DataType promoteNumeric(DataType a, DataType b) {
        int rank = Math.max(numericRank(a), numericRank(b));
        switch (rank) {
            case 0: return DataType.CARACTER;
            case 1: return DataType.ENTERO;
            case 2: return DataType.LONG;
            case 3: return DataType.REAL;
            case 4: return DataType.DOUBLE;
            default: return DataType.ENTERO;
        }
    }

    private boolean isArrayDecl(ASTNode node) {
        for (NodoParseTree h : node.getHijos()) {
            Token t = h.getToken();
            if ((t != null && t.getTokenType() == TokenType.LBRACKET) || h.getProdType() == ProductionType.INIT_ARRAY) {
                return true;
            }
        }
        return false;
    }
}
