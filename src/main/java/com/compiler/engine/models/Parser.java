package com.compiler.engine.models;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.Stack;

import com.compiler.engine.models.exceptions.CompilError;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.TokenType;


public class Parser {

    private CompilException exception;
    private List<Token> tokens = new LinkedList<>();
    private boolean ParserError = false;
    private TokenType tipoToken;
    private Integer iterator = 0;
    private NodoParseTree arbolSintactico;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // "El método" con mayuscula
   public void parse() throws CompilError {
        PROGRAMA();
    }

    //UTILIDADES:
    private NodoParseTree eat(TokenType tok) {
        if (this.ParserError) return null;

        if (iterator >= this.tokens.size() || iterator < 0)
            return null;

        if (this.tipoToken.equals(tok)) {
            String lexema = "";
            if (iterator < tokens.size())
                lexema = tokens.get(iterator).getLexema();

            // Crear nodo con tipo, valor y lexema
            Token tokenActual = this.tokens.get(iterator);

            NodoParseTree nodo = new NodoParseTree(tokenActual);


            System.out.println(" Token consumido: " + this.tipoToken + " (lexema: '" + lexema + "') en línea " + 0);
            Avanzar();
            return nodo;
        } else {
            this.ParserError = true;
            System.err.println("Parser: Error sintáctico en línea " + 0 +
                            ". Se esperaba " + tok.name() + " pero se encontró " + this.tipoToken.name());
            return null;
        }
    }

    private void Avanzar() {
        iterator++;

        if (iterator < tokens.size())
            this.tipoToken = tokens.get(iterator).getTokenType();
        else
            System.out.println("Sin errores de Parser");
    }

    private boolean esInicioDeExpresion() {
        if (iterator == 0) return true;

        TokenType prev = tokens.get(iterator - 1).getTokenType();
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
               tipo == TokenType.UNARY_PLUS;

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
            t == TokenType.SHORT;
    }

    private boolean esTipo(TokenType t) {
        return
            t == TokenType.INT    ||
            t == TokenType.CHAR   ||
            t == TokenType.DOUBLE ||
            t == TokenType.FLOAT  ||
            t == TokenType.LONG   ||
            t == TokenType.SHORT;
    }

    private boolean esOperando(TokenType t) {
        return
            t == TokenType.NUMBER       ||
            t == TokenType.REAL         ||
            t == TokenType.IDENTIFIER   ||
            esFuncion(t);

    }


    private boolean esFuncion(TokenType t) {
        return
            t == TokenType.IDENTIFIER &&
            tokens.get(iterator+1).getTokenType() == TokenType.LPAREN;
    }


    private boolean esElementoArray(TokenType t) {
        return
            t == TokenType.IDENTIFIER &&
            tokens.get(iterator+1).getTokenType() == TokenType.LBRACKET;
    }

    public NodoParseTree getArbolSintactico() {
        return this.arbolSintactico;
    }


    //PRODUCCIONES:
    private NodoParseTree PROGRAMA() throws CompilError {

        // Crear nodo raíz del árbol
        NodoParseTree nodoPadre = new NodoParseTree(ProductionType.PROGRAMA);
        
        this.arbolSintactico = nodoPadre;

        // agarrar el primer token del escaneado
        this.tipoToken = this.tokens.get(iterator).getTokenType();

        // Declaración de funciones
        while (esReturnable(this.tipoToken))
            nodoPadre.agregarHijo(FUNCION());

        return nodoPadre;
    }

    private NodoParseTree FUNCION()  throws CompilError {

        NodoParseTree funcionNodo = new NodoParseTree(ProductionType.FUNCION);

        funcionNodo.agregarHijo(eat(this.tipoToken));
        funcionNodo.agregarHijo(eat(TokenType.IDENTIFIER)); // Puede ser 'main'

        funcionNodo.agregarHijo(eat(TokenType.LPAREN));
        funcionNodo.agregarHijo(PARAMS());
        funcionNodo.agregarHijo(eat(TokenType.RPAREN));

        if (this.tipoToken == TokenType.LBRACE) {
            funcionNodo.agregarHijo(BLOQUE());            
        } else {
            funcionNodo.agregarHijo(eat(TokenType.SEMICOLON));
        }

        return funcionNodo;

    }

    private NodoParseTree BLOQUE() throws CompilError {

        if (tipoToken == TokenType.LBRACE) {
            NodoParseTree bloqueNodo = new NodoParseTree(ProductionType.BLOQUE);

            bloqueNodo.agregarHijo(eat(TokenType.LBRACE));
            bloqueNodo.agregarHijo(LISTA_INSTRUCCIONES());
            bloqueNodo.agregarHijo(eat(TokenType.RBRACE));        
            
            return bloqueNodo;

        } else {
            NodoParseTree bloqueNodo = new NodoParseTree(ProductionType.BLOQUE);

            bloqueNodo.agregarHijo(INSTRUCCION());
        
            return bloqueNodo;
        }

    }


    private NodoParseTree INSTRUCCION() throws CompilError {

        NodoParseTree nodo = new NodoParseTree(ProductionType.INSTRUCCION);

        // Caso <->
        if (tipoToken == TokenType.RBRACE || tipoToken == TokenType.EOF)
            return null;

        if (esTipo(tipoToken)) {
            nodo.agregarHijo(DECLARACION());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else if (tipoToken == TokenType.LBRACE) {
            nodo.agregarHijo(BLOQUE());
        }
        else if (esFuncion(tipoToken)) {
            nodo.agregarHijo(CALL());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else if (tipoToken == TokenType.IDENTIFIER) {
            nodo.agregarHijo(ASIGNACION());
        }
        else if (tipoToken == TokenType.FOR) {
            nodo.agregarHijo(FOR());
        }
        else if (tipoToken == TokenType.IF) {
            nodo.agregarHijo(IF());
        }
        else if (tipoToken == TokenType.RETURN) {
            nodo.agregarHijo(RETURN());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else {
            this.ParserError = true;
            System.exit(0);
            return null;
        }

        return nodo;
    }

    private NodoParseTree LISTA_INSTRUCCIONES() throws CompilError {

        NodoParseTree lista = new NodoParseTree(ProductionType.LISTA_INSTRUCCION);

        while (tipoToken != TokenType.RBRACE && tipoToken != TokenType.EOF) {
            NodoParseTree stmt = INSTRUCCION();
            if (stmt != null)
                lista.agregarHijo(stmt);
        }

        return lista;
    }

    private NodoParseTree RETURN() throws CompilError {
        NodoParseTree returnNodo = new NodoParseTree(ProductionType.RETURN);

        returnNodo.agregarHijo(eat(TokenType.RETURN));
        if (tipoToken == TokenType.SEMICOLON)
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
        if (this.tipoToken == TokenType.ELSE) {

            ifNodo.agregarHijo(eat(TokenType.ELSE));
            ifNodo.agregarHijo(BLOQUE());
            
        }

        return ifNodo;
    }
    private NodoParseTree FOR() throws CompilError {
        
        NodoParseTree forNodo = new NodoParseTree(ProductionType.FOR);

        forNodo.agregarHijo(eat(TokenType.FOR));
        forNodo.agregarHijo(eat(TokenType.LPAREN));
        
        // 1. Declaración

        if (esTipo(tipoToken)) {
            forNodo.agregarHijo(DECLARACION());
        } else if (tipoToken != TokenType.SEMICOLON) {
            forNodo.agregarHijo(ASIGNACION());
        } else {
            forNodo.agregarHijo(null);
        }

        forNodo.agregarHijo(eat(TokenType.SEMICOLON));

        forNodo.agregarHijo(CALCULO());
        
        forNodo.agregarHijo(eat(TokenType.SEMICOLON));
        
        NodoParseTree incremento = new NodoParseTree(ProductionType.FOR_INCREMENTO);
        
        if (this.tipoToken == TokenType.IDENTIFIER) {
            if (esElementoArray(this.tipoToken)) {
                incremento.agregarHijo(ARRAY_ACCESS());
            } else {
                incremento.agregarHijo(eat(TokenType.IDENTIFIER));
            }
            
            if (this.tipoToken == TokenType.INC || this.tipoToken == TokenType.DEC) {
                incremento.agregarHijo(eat(this.tipoToken));
            } else if (this.tipoToken == TokenType.ASSIGN) {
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
        if (esElementoArray(this.tipoToken))  // Asignación a arreglo arreglo[a] = CALCULO();
            asigNodo.agregarHijo(ARRAY_ACCESS());
        else 
            asigNodo.agregarHijo(eat(TokenType.IDENTIFIER)); 

        asigNodo.agregarHijo(eat(TokenType.ASSIGN));
        try {
            asigNodo.agregarHijo(CALCULO());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        asigNodo.agregarHijo(eat(TokenType.SEMICOLON));

        return asigNodo;
    }

    private NodoParseTree DECLARACION() throws CompilError {

        NodoParseTree decl = new NodoParseTree(ProductionType.DECLARACION);

        decl.agregarHijo(eat(this.tipoToken));

        while (this.tipoToken == TokenType.ASTERISK) {
            decl.agregarHijo(eat(TokenType.ASTERISK));
        }

        NodoParseTree id = eat(TokenType.IDENTIFIER);
        decl.agregarHijo(id);

        if (this.tipoToken == TokenType.LBRACKET) {

            decl.agregarHijo(eat(TokenType.LBRACKET));

            if (this.tipoToken != TokenType.RBRACKET)
                decl.agregarHijo(CALCULO(TokenType.RBRACKET));

            decl.agregarHijo(eat(TokenType.RBRACKET));

            if (this.tipoToken == TokenType.ASSIGN) {
                eat(TokenType.ASSIGN);
                decl.agregarHijo(INIT_ARRAY());
            }
        }

        else if (this.tipoToken == TokenType.ASSIGN) {

            NodoParseTree init = new NodoParseTree(ProductionType.INIT);
            init.agregarHijo(eat(TokenType.ASSIGN));
            init.agregarHijo(CALCULO(TokenType.SEMICOLON));

            decl.agregarHijo(init);
        }

        return decl;
    }
    private NodoParseTree INIT_ARRAY() throws CompilError {

        NodoParseTree initNode = new NodoParseTree(ProductionType.INIT_ARRAY);

        initNode.agregarHijo(eat(TokenType.LBRACE));

        if (this.tipoToken != TokenType.RBRACE) {

            initNode.agregarHijo(CALCULO(TokenType.COMMA, TokenType.RBRACE));

            while (this.tipoToken == TokenType.COMMA) {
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
        
        while (this.tipoToken != TokenType.SEMICOLON &&
        this.tipoToken != TokenType.EOF &&
        !(limitesSet.contains(this.tipoToken) && nivelParentesis == 0)) {
            
            // Procesar operadores unarios de punteros (prefijos)
            if (this.tipoToken == TokenType.ASTERISK && esInicioDeExpresion()) {
                NodoParseTree operadorUnario = eat(this.tipoToken);
                operadorUnario.getToken().setTokenType(TokenType.UNARY_ASTERISK);
                operadores.push(operadorUnario);
                continue;
                // Si no es unario, se procesa como operador binario (multiplicación)
            }

            if (this.tipoToken == TokenType.MINUS && esInicioDeExpresion()) {
                NodoParseTree operadorUnario = eat(TokenType.MINUS);
                operadorUnario.getToken().setTokenType(TokenType.UNARY_MINUS);
                operadores.push(operadorUnario);
                continue;
            }

            if (this.tipoToken == TokenType.PLUS && esInicioDeExpresion()) {
                NodoParseTree operadorUnario = eat(TokenType.PLUS);
                operadorUnario.getToken().setTokenType(TokenType.UNARY_PLUS);
                operadores.push(operadorUnario);
                continue;
            }
           
            if (this.tipoToken == TokenType.AND && esInicioDeExpresion()) {
                NodoParseTree operadorUnario = eat(TokenType.UNARY_AMPERSAND);
                operadorUnario.getToken().setTokenType(TokenType.UNARY_AMPERSAND);
                operadores.push(operadorUnario);
                continue;
            }

            // Procesar operador flecha (->)
            if (this.tipoToken == TokenType.ARROW) {
                while (!operadores.isEmpty() && 
                    !operadores.peek().getToken().getTokenType().name().equals("LPAREN") &&
                    getPrecedenciaDeNodo(operadores.peek()) <= this.tipoToken.getPrecedencia()) {
                    construirSubArbol(operandos, operadores);
                }
                operadores.push(eat(TokenType.ARROW));
                continue;
            }
            
            // Procesar operandos
            if (esOperando(this.tipoToken) || this.tipoToken == TokenType.STRING) {
                
                if (esFuncion(this.tipoToken)) {
                    operandos.push(CALL());
                } 
                else if (esElementoArray(this.tipoToken)) {
                    operandos.push(ARRAY_ACCESS());    
                } 
                else {
                    operandos.push(eat(this.tipoToken));
                }
                
                // Procesar operadores unarios que están en la pila
               while (!operadores.isEmpty() && esOperadorUnario(operadores.peek())) {

                    NodoParseTree op = operadores.pop();

                    if (operandos.isEmpty()) {
                        this.ParserError = true;
                        break;
                    }

                    NodoParseTree val = operandos.pop();
                    op.agregarHijo(val);
                    operandos.push(op);
                }
            }
            // Procesar TODOS los operadores binarios
            else if (this.tipoToken.esOperador()) {
                
                while (!operadores.isEmpty() && 
                    !operadores.peek().getToken().getTokenType().name().equals("LPAREN") &&
                    !esOperadorUnario(operadores.peek()) &&
                    getPrecedenciaDeNodo(operadores.peek()) <= this.tipoToken.getPrecedencia()) {
                    
                    construirSubArbol(operandos, operadores);
                }
                
                operadores.push(eat(this.tipoToken));
            }
            // Paréntesis izquierdo
            else if (this.tipoToken == TokenType.LPAREN) {
                operadores.push(eat(TokenType.LPAREN));
                nivelParentesis++;
            }
            // Paréntesis derecho
            else if (this.tipoToken == TokenType.RPAREN) {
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
            else if (this.tipoToken == TokenType.COMMA) {
                if (limitesSet.contains(TokenType.COMMA)) 
                    break;
                
                this.ParserError = true;
                break;
            }
            else {
                break;
            }
        }

        // Procesar operadores restantes
        while (!operadores.isEmpty()) {
            if (operadores.peek().getToken().getTokenType().name().equals("LPAREN")) {
                this.ParserError = true;
                break;
            }
            
            if (esOperadorUnario(operadores.peek())) {
                if (operandos.isEmpty()) {
                    this.ParserError = true;
                    break;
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
    private void construirSubArbol(Stack<NodoParseTree> operandos, Stack<NodoParseTree> operadores) {

        if (operadores.isEmpty()) {
            this.ParserError = true;
            return;
        }
        
        NodoParseTree operador = operadores.pop();
        
        // Verificar si es operador unario
        if (esOperadorUnario(operador)) {
            if (operandos.isEmpty()) {
                this.ParserError = true;
                return;
            }
            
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
            this.ParserError = true;
            return;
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
        
        nodoLlamada.agregarHijo(eat(TokenType.IDENTIFIER));
        nodoLlamada.agregarHijo(eat(TokenType.LPAREN));
        
        // Procesar argumentos usando CALCULO
        if (this.tipoToken != TokenType.RPAREN) {
            NodoParseTree argumentos = new NodoParseTree(ProductionType.ARGUMENTO);
            
            // Primer argumento
            argumentos.agregarHijo(CALCULO(TokenType.COMMA, TokenType.RPAREN));
            
            // Argumentos adicionales
            while (this.tipoToken == TokenType.COMMA) {
                eat(TokenType.COMMA);
                argumentos.agregarHijo(CALCULO(TokenType.COMMA, TokenType.RPAREN));
            }
            
            nodoLlamada.agregarHijo(argumentos);
        }
        
        nodoLlamada.agregarHijo(eat(TokenType.RPAREN));
        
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
        if (this.tipoToken != TokenType.HASH)
            return null;

        // Creamos un nodo contenedor para los imports
        NodoParseTree listaImports = new NodoParseTree(ProductionType.IMPORTS);

        // Mientras el token actual sea #, seguimos extrayendo imports
        while (this.tipoToken == TokenType.HASH && !this.ParserError) {
            NodoParseTree nodoHijo = new NodoParseTree(ProductionType.IMPORT);
            
            nodoHijo.agregarHijo(eat(TokenType.HASH));
            nodoHijo.agregarHijo(eat(TokenType.INCLUDE));
            nodoHijo.agregarHijo(eat(TokenType.LT));
            nodoHijo.agregarHijo(eat(TokenType.LIB_ID));
            nodoHijo.agregarHijo(eat(TokenType.GT));
            
            listaImports.agregarHijo(nodoHijo);
            
            // Actualizar el token actual para la siguiente vuelta del while
            if (iterator < tokens.size()) {
                this.tipoToken = tokens.get(iterator).getTokenType();
            } else {
                break;
            }
        }

        return listaImports;
    }
    
    private NodoParseTree PARAMS() throws CompilError {

        NodoParseTree params = new NodoParseTree(ProductionType.PARAMS);

        if (!esTipo(this.tipoToken))
            return params;  

        do {
            NodoParseTree param = new NodoParseTree(ProductionType.PARAM);

            param.agregarHijo(eat(this.tipoToken));
            param.agregarHijo(eat(TokenType.IDENTIFIER));

            if (this.tipoToken == TokenType.LBRACKET) {
                param.agregarHijo(eat(TokenType.LBRACKET));

                if (this.tipoToken == TokenType.NUMBER)
                    param.agregarHijo(eat(TokenType.NUMBER));
                
                param.agregarHijo(eat(TokenType.RBRACKET));
            }

            params.agregarHijo(param);

            if (this.tipoToken == TokenType.COMMA)
                eat(TokenType.COMMA);
            else
                break;

        } while (esTipo(this.tipoToken));

        return params;
    }

}
