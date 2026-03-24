package com.compiler.engine.models;
import java.util.ListIterator;
import java.util.Set;
import java.util.Stack;

import com.compiler.engine.models.exceptions.CompilError;
import com.compiler.engine.models.exceptions.CompilExceptionType;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.ProductionType;
import com.compiler.models.tokensLexicos.types.TokenType;
import com.interaction.graficable.NodoParseTree;


public class Parser {

    private ProgramService programa;
    private TokenType tipoTokenAct;
    private Token tokenAct, tokenAnt;
    private ListIterator< Token > tokenIterator;
    private NodoParseTree arbolSintactico;

    public Parser( ProgramService programa ) {
        this.programa = programa;
    }

    // "El método" con mayuscula
   public void parse() throws CompilError {
        inicializar();
        PROGRAMA();

            if (tokenAct == null || tokenAct.getTokenType() != TokenType.EOF) {
                throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Fin inesperado, se esperaba token EOF"
                );
            }

        programa.agregarArbolSintactico(  arbolSintactico );
    }

    //UTILIDADES:
    private void inicializar() {
        tokenIterator = programa.getTokens().listIterator();
        tokenAnt = null;
        avanzar();
    }

    private NodoParseTree eat(TokenType tok) throws CompilError {

        if (this.tokenAct == null)
            return null;

        if ( !tipoTokenAct.equals(tok) )
            throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Se esperaba " + tok + " pero se encontró " + this.tipoTokenAct
            );

        Token tokenActual = this.tokenAct;

        NodoParseTree nodo = new NodoParseTree(tokenActual);
//System.out.println("Consumido token: " + tokenActual );
        avanzar();
        return nodo;

    }

    private TokenType peekTypeSig() {
        if (this.tokenIterator == null || !this.tokenIterator.hasNext())
            return TokenType.EOF;

        Token siguiente = this.tokenIterator.next();
        this.tokenIterator.previous();
        return siguiente.getTokenType();
    }

    private Token getTokenErrorContext() {
        if (this.tokenAct != null)
            return this.tokenAct;
        if (this.tokenAnt != null)
            return this.tokenAnt;
        return new Token(-1, -1, TokenType.UNKNOWN, "");
    }

    private void avanzar() {
        if (this.tokenIterator != null && this.tokenIterator.hasNext()) {
            this.tokenAnt = this.tokenAct;
            this.tokenAct = this.tokenIterator.next();
            this.tipoTokenAct = this.tokenAct.getTokenType();
            return;
        }

        this.tokenAct = null;
        this.tipoTokenAct = TokenType.EOF;
    }

    private boolean esInicioDeExpresion() {
        if (this.tokenAnt == null) return true;

        TokenType prev = this.tokenAnt.getTokenType();
        return prev.esOperador()
            || prev == TokenType.LPAREN
            || prev == TokenType.COMMA
            || prev == TokenType.ASSIGN
            || prev == TokenType.LBRACKET;
    }

    // Método auxiliar para verificar si un nodo es operador unario
    private boolean esOperadorUnario(NodoParseTree nodo) {

        TokenType tipo = nodo.getToken().getTokenType();

        return tipo == TokenType.UNARY_ASTERISK ||
               tipo == TokenType.UNARY_MINUS ||
               tipo == TokenType.UNARY_AMPERSAND ||
               tipo == TokenType.UNARY_PLUS ||
               tipo == TokenType.NOT;

    }

    // Método auxiliar para obtener precedencia de un nodo
    private int getPrecedenciaDeNodo(NodoParseTree nodo) {
        try {
            TokenType tipo = TokenType.valueOf(nodo.getToken().getTokenType().name());
            return tipo.getPrecedencia();
        } catch (IllegalArgumentException e) {
            return -1;
        }
    }

    private boolean esReturnable(TokenType t) {
        return
            t == TokenType.VOID   ||
            t == TokenType.INT    ||
            t == TokenType.CHAR   ||
            t == TokenType.DOUBLE ||
            t == TokenType.FLOAT  ||
            t == TokenType.LONG   ||
            t == TokenType.SHORT  ||
            t == TokenType.BOOL;
    }

    private boolean esTipo(TokenType t) {
        return
            t == TokenType.INT    ||
            t == TokenType.CHAR   ||
            t == TokenType.DOUBLE ||
            t == TokenType.FLOAT  ||
            t == TokenType.LONG   ||
            t == TokenType.SHORT  ||
            t == TokenType.BOOL;
    }

    private boolean esOperando(TokenType t) {
        return
            t == TokenType.NUMBER       ||
            t == TokenType.REAL         ||
            t == TokenType.BOOL         ||
            t == TokenType.IDENTIFIER   ||
            esFuncion(t);

    }


    private boolean esFuncion(TokenType t) {
        return
            t == TokenType.IDENTIFIER &&
            peekTypeSig() == TokenType.LPAREN;
    }

    private boolean esElementoArray(TokenType t) {
        return
            t == TokenType.IDENTIFIER &&
            peekTypeSig() == TokenType.LBRACKET;
    }

    public NodoParseTree getArbolSintactico() {
        return this.arbolSintactico;
    }


    //PRODUCCIONES:
    private NodoParseTree PROGRAMA() throws CompilError {

        // Crear nodo raíz del árbol
        NodoParseTree nodoPadre = new NodoParseTree(ProductionType.PROGRAMA);
        
        arbolSintactico = nodoPadre;

        // Declaración de funciones
            while ( esReturnable(this.tipoTokenAct) )
                nodoPadre.agregarHijo( FUNCION() );

        return nodoPadre;
    }

    private NodoParseTree FUNCION()  throws CompilError {
//System.out.println("Procesando función, token actual: " + tipoTokenAct);

        NodoParseTree funcionNodo = new NodoParseTree(ProductionType.FUNCION);

        funcionNodo.agregarHijo(eat(this.tipoTokenAct));
        funcionNodo.agregarHijo(eat(TokenType.IDENTIFIER)); // Puede ser 'main'

        funcionNodo.agregarHijo(eat(TokenType.LPAREN));
        funcionNodo.agregarHijo( PARAMS() );
        funcionNodo.agregarHijo( eat(TokenType.RPAREN) );

            if (this.tipoTokenAct == TokenType.LBRACE)
                funcionNodo.agregarHijo( BLOQUE() );
            else funcionNodo.agregarHijo( eat(TokenType.SEMICOLON) );

        return funcionNodo;

    }

    private NodoParseTree BLOQUE() throws CompilError {

        if (tipoTokenAct == TokenType.LBRACE) {
            NodoParseTree bloqueNodo = new NodoParseTree(ProductionType.BLOQUE);

            bloqueNodo.agregarHijo(eat(TokenType.LBRACE));
            bloqueNodo.agregarHijo(LISTA_INSTRUCCIONES());
            bloqueNodo.agregarHijo(eat(TokenType.RBRACE));        
            
            return bloqueNodo;

        } else {
            NodoParseTree bloqueNodo = new NodoParseTree(ProductionType.BLOQUE);
            bloqueNodo.agregarHijo( INSTRUCCION() );
            return bloqueNodo;
        }

    }


    private NodoParseTree INSTRUCCION() throws CompilError {

        NodoParseTree nodo = new NodoParseTree(ProductionType.INSTRUCCION);

        if (tipoTokenAct == TokenType.RBRACE || tipoTokenAct == TokenType.EOF)
            return null;

        if (esTipo(tipoTokenAct)) {
            nodo.agregarHijo(DECLARACION());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else if (tipoTokenAct == TokenType.LBRACE) {
            nodo.agregarHijo(BLOQUE());
        }
        else if (esFuncion(tipoTokenAct)) {
            nodo.agregarHijo(CALL());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else if (tipoTokenAct == TokenType.IDENTIFIER) {
            nodo.agregarHijo(ASIGNACION());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else if (tipoTokenAct == TokenType.FOR) {
            nodo.agregarHijo(FOR());
        }
        else if (tipoTokenAct == TokenType.WHILE) {
            nodo.agregarHijo(WHILE());
        }
        else if (tipoTokenAct == TokenType.IF) {
            nodo.agregarHijo(IF());
        }
        else if (tipoTokenAct == TokenType.RETURN) {
            nodo.agregarHijo(RETURN());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else if (tipoTokenAct == TokenType.CONTINUE) {
            nodo.agregarHijo(eat(TokenType.CONTINUE));
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else if (tipoTokenAct == TokenType.BREAK) {
            nodo.agregarHijo(eat(TokenType.BREAK));
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else {
            throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Token inesperado: " + tipoTokenAct
            );
        }

        return nodo;
    }

    private NodoParseTree LISTA_INSTRUCCIONES() throws CompilError {

        NodoParseTree lista = new NodoParseTree(ProductionType.LISTA_INSTRUCCION);

            while (tipoTokenAct != TokenType.RBRACE && tipoTokenAct != TokenType.EOF) {
                NodoParseTree stmt = INSTRUCCION();
                if (stmt != null)
                    lista.agregarHijo(stmt);
            }

        return lista;
    }

    private NodoParseTree RETURN() throws CompilError {
        NodoParseTree returnNodo = new NodoParseTree(ProductionType.RETURN);

        returnNodo.agregarHijo(eat(TokenType.RETURN));
        if (tipoTokenAct == TokenType.SEMICOLON)
            return returnNodo;
        
        returnNodo.agregarHijo(CALCULO());
        return returnNodo;
    }

    private NodoParseTree IF() throws CompilError {

        NodoParseTree ifNodo = new NodoParseTree(ProductionType.IF);

        ifNodo.agregarHijo(eat(TokenType.IF));
        
        ifNodo.agregarHijo(eat(TokenType.LPAREN));

        ifNodo.agregarHijo(CALCULO());

        ifNodo.agregarHijo(eat(TokenType.RPAREN));

        ifNodo.agregarHijo(BLOQUE());

        // ELSE opcional
        if (this.tipoTokenAct == TokenType.ELSE) {

            ifNodo.agregarHijo(eat(TokenType.ELSE));
            ifNodo.agregarHijo(BLOQUE());
            
        }

        return ifNodo;
    }

    private NodoParseTree WHILE() throws CompilError {
        NodoParseTree whileNodo = new NodoParseTree(ProductionType.WHILE);

        whileNodo.agregarHijo(eat(TokenType.WHILE));
        
        whileNodo.agregarHijo(eat(TokenType.LPAREN));
        whileNodo.agregarHijo(CALCULO(TokenType.RPAREN));
        whileNodo.agregarHijo(eat(TokenType.RPAREN));

        whileNodo.agregarHijo(BLOQUE());

        return whileNodo;
    }

    private NodoParseTree FOR() throws CompilError {
        
        NodoParseTree forNodo = new NodoParseTree(ProductionType.FOR);

        forNodo.agregarHijo(eat(TokenType.FOR));
        forNodo.agregarHijo(eat(TokenType.LPAREN));
        
        // 1. Declaración

        if (esTipo(tipoTokenAct)) {
            forNodo.agregarHijo(DECLARACION());
        } else if (tipoTokenAct != TokenType.SEMICOLON) {
            forNodo.agregarHijo(ASIGNACION());
        } else {
            forNodo.agregarHijo(null);
        }

        forNodo.agregarHijo(eat(TokenType.SEMICOLON));

        forNodo.agregarHijo(CALCULO());
        
        forNodo.agregarHijo(eat(TokenType.SEMICOLON));
        
        NodoParseTree incremento = new NodoParseTree(ProductionType.FOR_INCREMENTO);
        
        if (this.tipoTokenAct == TokenType.IDENTIFIER) {
            if (esElementoArray(this.tipoTokenAct)) {
                incremento.agregarHijo(ARRAY_ACCESS());
            } else {
                incremento.agregarHijo(eat(TokenType.IDENTIFIER));
            }
            
            if (this.tipoTokenAct == TokenType.INC || this.tipoTokenAct == TokenType.DEC) {
                incremento.agregarHijo(eat(this.tipoTokenAct));
            } else if (this.tipoTokenAct == TokenType.ASSIGN) {
                incremento.agregarHijo(eat(TokenType.ASSIGN));
                incremento.agregarHijo(CALCULO());
            }
        }
        
        forNodo.agregarHijo(incremento);
        forNodo.agregarHijo(eat(TokenType.RPAREN));
        
        forNodo.agregarHijo(BLOQUE());
                
        return forNodo;
    }
            
    private NodoParseTree ASIGNACION() throws CompilError {
        
        NodoParseTree asigNodo = new NodoParseTree(ProductionType.ASIGNACION);

        // asignación a arreglo
        if (esElementoArray(this.tipoTokenAct))  // Asignación a arreglo arreglo[a] = CALCULO();
            asigNodo.agregarHijo(ARRAY_ACCESS());
        else 
            asigNodo.agregarHijo(eat(TokenType.IDENTIFIER)); 

        asigNodo.agregarHijo(eat(TokenType.ASSIGN));
        try {
            asigNodo.agregarHijo(CALCULO());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return asigNodo;
    }

    private NodoParseTree DECLARACION() throws CompilError {

        NodoParseTree decl = new NodoParseTree(ProductionType.DECLARACION);

        decl.agregarHijo(eat(this.tipoTokenAct));

        while (this.tipoTokenAct == TokenType.ASTERISK) {
            decl.agregarHijo(eat(TokenType.ASTERISK));
        }

        NodoParseTree id = eat(TokenType.IDENTIFIER);
        decl.agregarHijo(id);

        if (this.tipoTokenAct == TokenType.LBRACKET) {

            decl.agregarHijo(eat(TokenType.LBRACKET));

            if (this.tipoTokenAct != TokenType.RBRACKET)
                decl.agregarHijo(CALCULO(TokenType.RBRACKET));

            decl.agregarHijo(eat(TokenType.RBRACKET));

            if (this.tipoTokenAct == TokenType.ASSIGN) {
                eat(TokenType.ASSIGN);
                decl.agregarHijo(INIT_ARRAY());
            }
        }

        else if (this.tipoTokenAct == TokenType.ASSIGN) {
            NodoParseTree init = new NodoParseTree(ProductionType.INIT);
            init.agregarHijo(eat(TokenType.ASSIGN));

            if (this.tipoTokenAct == TokenType.SEMICOLON) {
                throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Se esperaba una expresion despues de '='"
                );
            }

            init.agregarHijo(CALCULO(TokenType.SEMICOLON));

            decl.agregarHijo(init);
        }

        return decl;
    }
    private NodoParseTree INIT_ARRAY() throws CompilError {

        NodoParseTree initNode = new NodoParseTree(ProductionType.INIT_ARRAY);

        initNode.agregarHijo(eat(TokenType.LBRACE));

        if (this.tipoTokenAct != TokenType.RBRACE) {

            initNode.agregarHijo(CALCULO(TokenType.COMMA, TokenType.RBRACE));

            while (this.tipoTokenAct == TokenType.COMMA) {
                initNode.agregarHijo(eat(TokenType.COMMA));
                initNode.agregarHijo(CALCULO(TokenType.COMMA, TokenType.RBRACE));
            }
        }

        initNode.agregarHijo(eat(TokenType.RBRACE));
        return initNode;
    }

    private NodoParseTree CALCULO(TokenType... limites) throws CompilError {

        Set<TokenType> limitesSet = Set.of(limites);        
        NodoParseTree nodoCalculo = new NodoParseTree(ProductionType.CALCULO);
        Stack<NodoParseTree> operandos = new Stack<>();
        Stack<NodoParseTree> operadores = new Stack<>();
        int nivelParentesis = 0;
        boolean esperaOperador = false;
        
        while (this.tipoTokenAct != TokenType.SEMICOLON &&
        this.tipoTokenAct != TokenType.EOF &&
        !(limitesSet.contains(this.tipoTokenAct) && nivelParentesis == 0)) {
            
            // Procesar operadores unarios de punteros (prefijos)
            if (this.tipoTokenAct == TokenType.ASTERISK && esInicioDeExpresion()) {
                NodoParseTree operadorUnario = eat(this.tipoTokenAct);
                operadorUnario.getToken().setTokenType(TokenType.UNARY_ASTERISK);
                operadores.push(operadorUnario);
                continue;
                // Si no es unario, se procesa como operador binario (multiplicación)
            }

            if (this.tipoTokenAct == TokenType.MINUS && esInicioDeExpresion()) {
                NodoParseTree operadorUnario = eat(TokenType.MINUS);
                operadorUnario.getToken().setTokenType(TokenType.UNARY_MINUS);
                operadores.push(operadorUnario);
                continue;
            }

            if (this.tipoTokenAct == TokenType.PLUS && esInicioDeExpresion()) {
                NodoParseTree operadorUnario = eat(TokenType.PLUS);
                operadorUnario.getToken().setTokenType(TokenType.UNARY_PLUS);
                operadores.push(operadorUnario);
                continue;
            }
           
            if (this.tipoTokenAct == TokenType.AND && esInicioDeExpresion()) {
                NodoParseTree operadorUnario = eat(TokenType.AND);
                operadorUnario.getToken().setTokenType(TokenType.UNARY_AMPERSAND);
                operadores.push(operadorUnario);
                continue;
            }

            // Procesar operador flecha (->)
            if (this.tipoTokenAct == TokenType.ARROW) {
                while (!operadores.isEmpty() && 
                    !operadores.peek().getToken().getTokenType().name().equals("LPAREN") &&
                    getPrecedenciaDeNodo(operadores.peek()) <= this.tipoTokenAct.getPrecedencia()) {
                    construirSubArbol(operandos, operadores);
                }
                operadores.push(eat(TokenType.ARROW));
                continue;
            }
            
            // Procesar operandos
            if (esOperando(this.tipoTokenAct) || this.tipoTokenAct == TokenType.STRING) {
                if (esperaOperador) 
                    throw new CompilError(CompilExceptionType.SINTACTICO, tokenAct, "Se esperaba un operador o ';' antes de '" + tokenAct.getLexema() + "'");
                
                
                if (esFuncion(tipoTokenAct)) {
                    NodoParseTree callNode = CALL();

                    if (callNode == null) 
                        throw new CompilError(CompilExceptionType.SINTACTICO, tokenAct,"Error sintáctico en llamada a función");
                    
                    operandos.push(callNode);
                } 
                else if (esElementoArray(this.tipoTokenAct)) {
                    operandos.push(ARRAY_ACCESS());    
                } 
                else {
                    operandos.push(eat(this.tipoTokenAct));
                }
                esperaOperador = true;
                
                // Procesar operadores unarios que están en la pila
               while (!operadores.isEmpty() && esOperadorUnario(operadores.peek())) {

                    NodoParseTree op = operadores.pop();

                    if (operandos.isEmpty())
                        throw new CompilError(
                            CompilExceptionType.SINTACTICO,
                            getTokenErrorContext(),
                            "Error de sintaxis: operador unario sin operando"
                        );

                    NodoParseTree val = operandos.pop();
                    op.agregarHijo(val);
                    operandos.push(op);
                }
            }
            // Procesar TODOS los operadores binarios
            else if (this.tipoTokenAct.esOperador()) {
                
                while (!operadores.isEmpty() && 
                    !operadores.peek().getToken().getTokenType().name().equals("LPAREN") &&
                    !esOperadorUnario(operadores.peek()) &&
                    getPrecedenciaDeNodo(operadores.peek()) <= this.tipoTokenAct.getPrecedencia()) {
                    
                    construirSubArbol(operandos, operadores);
                }
                
                operadores.push(eat(tipoTokenAct));
                esperaOperador = false;
            }
            // Paréntesis izquierdo
            else if (tipoTokenAct == TokenType.LPAREN) {
                if (esperaOperador) 
                    throw new CompilError(CompilExceptionType.SINTACTICO, tokenAct, "Parser: Se esperaba un operador antes de '" + tokenAct.getLexema() + "'");
                
                operadores.push(eat(TokenType.LPAREN));
                nivelParentesis++;
            }
            // Paréntesis derecho
            else if (this.tipoTokenAct == TokenType.RPAREN) {
                if (nivelParentesis > 0) {
                    
                    while (!operadores.isEmpty() && 
                        !operadores.peek().getToken().getTokenType().name().equals("LPAREN")) {
                        construirSubArbol(operandos, operadores);
                    }
                    
                    if (!operadores.isEmpty() && 
                        operadores.peek().getToken().getTokenType().name().equals("LPAREN")) {
                        operadores.pop();
                        nivelParentesis--;
                    }
                    
                    eat(TokenType.RPAREN);
                    
                    // Procesar operadores unarios después de paréntesis
                    while (!operadores.isEmpty() && esOperadorUnario(operadores.peek())) {
                        NodoParseTree operadorUnario = operadores.pop();
                        NodoParseTree operando = operandos.pop();
                        operadorUnario.agregarHijo(operando);
                        operandos.push(operadorUnario);
                    }
                } 
                else if (limitesSet.contains(TokenType.RPAREN)) {
                    break;
                }
                else {
                    break;
                }
            }
            // Coma
            else if (this.tipoTokenAct == TokenType.COMMA) {
                if (limitesSet.contains(TokenType.COMMA)) 
                    break;
                
                throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Coma inesperada en expresión"
                );

            }
            else {
                break;
            }
        }

        // Procesar operadores restantes
        while (!operadores.isEmpty()) {
            if (operadores.peek().getToken().getTokenType().name().equals("LPAREN")) {
                throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Paréntesis sin cerrar en expresión"
                );
            }
            
            if (esOperadorUnario(operadores.peek())) {
                if (operandos.isEmpty()) {
                    throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Operador unario sin operando"
                );
                }
                NodoParseTree operadorUnario = operadores.pop();
                NodoParseTree operando = operandos.pop();
                operadorUnario.agregarHijo(operando);
                operandos.push(operadorUnario);
            } else {
                construirSubArbol(operandos, operadores);
            }
        }

        if (!operandos.isEmpty()) 
            nodoCalculo.agregarHijo(operandos.pop());
        
        return nodoCalculo;
    }


    // Sobrecarga para mantener compatibilidad
    private NodoParseTree CALCULO() throws CompilError {
        return CALCULO(TokenType.SEMICOLON);
    }
    private void construirSubArbol(Stack<NodoParseTree> operandos, Stack<NodoParseTree> operadores) throws CompilError {

        if (operadores.isEmpty())
            throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Pila de operadores vacía al intentar construir subárbol"
            );
        
        NodoParseTree operador = operadores.pop();
        
        // Verificar si es operador unario
        if (esOperadorUnario(operador)) {
            if (operandos.isEmpty())
                throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Operador unario sin operando"
                );
            
            NodoParseTree operando = operandos.pop();
            operador.agregarHijo(operando);
            /*
            System.out.println("    ✓ Subárbol unario creado: " + operador.getTipo() + 
                            "(" + operando.getTipo() + ")");
            */
            operandos.push(operador);
            return;
        }
        
        // Operador binario
        if (operandos.size() < 2) {
            throw new CompilError(
                    CompilExceptionType.SINTACTICO,
                    getTokenErrorContext(),
                    "Operador binario sin suficientes operandos"
                );
        }
        
        NodoParseTree derecho = operandos.pop();
        NodoParseTree izquierdo = operandos.pop();
    
        // El operador es la raíz, con los operandos como hijos
        operador.agregarHijo(izquierdo);
        operador.agregarHijo(derecho);
        /*
        System.out.println("    ✓ Subárbol binario creado: " + operador.getTipo() + 
                        "(" + izquierdo.getTipo() + ", " + derecho.getTipo() + ")");
        */
        // Empujar el subárbol completo de vuelta a operandos
        operandos.push(operador);
    }

    // llamada a funciones
    private NodoParseTree CALL() throws CompilError {
        NodoParseTree nodoLlamada = new NodoParseTree(ProductionType.LLAMADA);

        try {
            NodoParseTree idNode = eat(TokenType.IDENTIFIER);
            if (idNode == null)
                return nodoLlamada;
            nodoLlamada.agregarHijo(idNode);

            NodoParseTree lparen = eat(TokenType.LPAREN);
            if (lparen == null)
                return nodoLlamada;
            nodoLlamada.agregarHijo(lparen);
            
            // Procesar argumentos usando CALCULO
            if (this.tipoTokenAct != TokenType.RPAREN) {
                NodoParseTree argumentos = new NodoParseTree(ProductionType.ARGUMENTO);
                
                // Primer argumento
                NodoParseTree firstArg = CALCULO(TokenType.COMMA, TokenType.RPAREN);
                argumentos.agregarHijo(firstArg);
                
                // Argumentos adicionales
                while (this.tipoTokenAct == TokenType.COMMA) {
                    eat(TokenType.COMMA);
                    NodoParseTree arg = CALCULO(TokenType.COMMA, TokenType.RPAREN);
                    argumentos.agregarHijo(arg);
                }
                
                nodoLlamada.agregarHijo(argumentos);
            }
            
            NodoParseTree rparen = eat(TokenType.RPAREN);
            if (rparen == null)
                return nodoLlamada;
            nodoLlamada.agregarHijo(rparen);
        } catch (StackOverflowError e) {
            throw new CompilError(CompilExceptionType.SINTACTICO, tokenAct, "Error sintáctico. Llamada recursiva excesiva");
        }
        return nodoLlamada;
    }

    private NodoParseTree ARRAY_ACCESS() throws CompilError {
        NodoParseTree nodoAccessoArray = new NodoParseTree(ProductionType.ARRAY_ACCESS);

        nodoAccessoArray.agregarHijo(eat(TokenType.IDENTIFIER));
        nodoAccessoArray.agregarHijo(eat(TokenType.LBRACKET));
        nodoAccessoArray.agregarHijo(CALCULO(TokenType.RBRACKET));        
        nodoAccessoArray.agregarHijo(eat(TokenType.RBRACKET));
        
        return nodoAccessoArray;
    }

    @SuppressWarnings("unused")
    private NodoParseTree IMPORTS() throws CompilError {
        // Si no empieza con #, no hay imports que procesar
        if (this.tipoTokenAct != TokenType.HASH)
            return null;

        // Creamos un nodo contenedor para los imports
        NodoParseTree listaImports = new NodoParseTree(ProductionType.IMPORTS);

        // Mientras el token actual sea #, seguimos extrayendo imports
        while (this.tipoTokenAct == TokenType.HASH ) {
            NodoParseTree nodoHijo = new NodoParseTree(ProductionType.IMPORT);
            
            nodoHijo.agregarHijo(eat(TokenType.HASH));
            nodoHijo.agregarHijo(eat(TokenType.INCLUDE));
            nodoHijo.agregarHijo(eat(TokenType.LT));
            nodoHijo.agregarHijo(eat(TokenType.LIB_ID));
            nodoHijo.agregarHijo(eat(TokenType.GT));
            
            listaImports.agregarHijo(nodoHijo);
            
            if (this.tipoTokenAct == TokenType.EOF) {
                break;
            }
        }

        return listaImports;
    }
    
    private NodoParseTree PARAMS() throws CompilError {

        NodoParseTree params = new NodoParseTree(ProductionType.PARAMS);

        if (!esTipo(this.tipoTokenAct))
            return params;  

        do {
            NodoParseTree param = new NodoParseTree(ProductionType.PARAM);

            param.agregarHijo(eat(this.tipoTokenAct));
            param.agregarHijo(eat(TokenType.IDENTIFIER));

            if (this.tipoTokenAct == TokenType.LBRACKET) {
                param.agregarHijo(eat(TokenType.LBRACKET));

                if (this.tipoTokenAct == TokenType.NUMBER)
                    param.agregarHijo(eat(TokenType.NUMBER));
                
                param.agregarHijo(eat(TokenType.RBRACKET));
            }

            params.agregarHijo(param);

            if (this.tipoTokenAct == TokenType.COMMA)
                eat(TokenType.COMMA);
            else
                break;

        } while (esTipo(this.tipoTokenAct));

        return params;
    }

}
