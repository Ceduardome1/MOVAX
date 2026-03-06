package com.compiler.Engine.compiler.parser;
import com.compiler.Engine.compiler.escaner.Token;
import com.compiler.Engine.compiler.escaner.TokenType;
import com.compiler.Engine.compiler.parser.exceptions.ExpressionException;
import com.compiler.Engine.compiler.parser.exceptions.ParserException;

import java.util.LinkedList;
import java.util.Set;
import java.util.Stack;


public class Parser {

    private LinkedList<Token> tokens = new LinkedList<>();
    private boolean ParserError = false;
    private int lineaActual = 1;
    private TokenType Tok;
    private static int iterator = 0;
    private NodoParseTree arbolSintactico;

    public Parser(LinkedList<Token> tokens) {
        this.tokens = tokens;
    }

    // "El método" con mayuscula
   public void parse() throws ParserException {
        PROGRAMA();
        
        if (!this.ParserError && iterator < tokens.size()) 
            System.err.println("Advertencia: tokens restantes despues del análisis");
        
        
        if (this.ParserError) {
            throw new ParserException("Error de sintaxis");
        }
    }
    private NodoParseTree PROGRAMA() throws ExpressionException {

        // Crear nodo raíz del árbol
        NodoParseTree nodoPadre = new NodoParseTree("PROGRAMA");
        
        this.arbolSintactico = nodoPadre;

        // agarrar el primer token del escaneado
        this.Tok = this.tokens.get(iterator).getTokenType();

        // Declaración de funciones
        while (esReturnable(this.Tok)) 
            nodoPadre.agregarHijo(FUNCION());

        return nodoPadre;
    }

    private NodoParseTree FUNCION()  {

        NodoParseTree funcionNodo = new NodoParseTree("FUNCION");

        funcionNodo.agregarHijo(eat(this.Tok));
        funcionNodo.agregarHijo(eat(TokenType.IDENTIFIER)); // Puede ser 'main'

        funcionNodo.agregarHijo(eat(TokenType.LPAREN));
        funcionNodo.agregarHijo(PARAMS());
        funcionNodo.agregarHijo(eat(TokenType.RPAREN));

        if (this.Tok == TokenType.LBRACE) {
            funcionNodo.agregarHijo(eat(TokenType.LBRACE));
            funcionNodo.agregarHijo(LISTA_INSTRUCCIONES());
            funcionNodo.agregarHijo(eat(TokenType.RBRACE));            
        } else {
            funcionNodo.agregarHijo(eat(TokenType.SEMICOLON));
        }

        return funcionNodo;

    }
    private NodoParseTree INSTRUCCION() {

        NodoParseTree nodo = new NodoParseTree("INSTRUCCION");

        // Caso <->
        if (Tok == TokenType.RBRACE || Tok == TokenType.EOF)
            return new NodoParseTree("<->");

        if (esTipo(Tok)) {
            nodo.agregarHijo(DECLARACION());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else if (Tok == TokenType.LBRACE) {
            nodo.agregarHijo(BLOQUE());
        }
        else if (esFuncion(Tok)) {
            nodo.agregarHijo(CALL());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else if (Tok == TokenType.IDENTIFIER) {
            nodo.agregarHijo(ASIGNACION());
        }
        else if (Tok == TokenType.FOR) {
            nodo.agregarHijo(FOR());
        }
        else if (Tok == TokenType.IF) {
            nodo.agregarHijo(IF());
        }
        else if (Tok == TokenType.RETURN) {
            nodo.agregarHijo(RETURN());
            nodo.agregarHijo(eat(TokenType.SEMICOLON));
        }
        else {
            System.err.println("Token inesperado en INSTRUCCION: " + this.Tok);
            this.ParserError = true;
            System.exit(0);
            return null;
        }

        return nodo;
    }

    private NodoParseTree LISTA_INSTRUCCIONES() {

        NodoParseTree lista = new NodoParseTree("LISTA_INSTRUCCIONES");

        while (Tok != TokenType.RBRACE && Tok != TokenType.EOF) {
            NodoParseTree stmt = INSTRUCCION();
            if (stmt != null)
                lista.agregarHijo(stmt);
        }

        return lista;
    }

    private NodoParseTree BLOQUE() {

        NodoParseTree bloqueNodo = new NodoParseTree("BLOQUE");

        bloqueNodo.agregarHijo(eat(TokenType.LBRACE));
        bloqueNodo.agregarHijo(LISTA_INSTRUCCIONES());
        bloqueNodo.agregarHijo(eat(TokenType.RBRACE));

        return bloqueNodo;
    }

    private NodoParseTree RETURN() {
        NodoParseTree returnNodo = new NodoParseTree("RETURN");

        returnNodo.agregarHijo(eat(TokenType.RETURN));
        if (Tok == TokenType.SEMICOLON) 
            return returnNodo;
        
        returnNodo.agregarHijo(CALCULO());
        return returnNodo;
    }

    private NodoParseTree IF() {

        NodoParseTree ifNodo = new NodoParseTree("IF");

        ifNodo.agregarHijo(eat(TokenType.IF));
        ifNodo.agregarHijo(eat(TokenType.LPAREN));

        ifNodo.agregarHijo(CALCULO());

        ifNodo.agregarHijo(eat(TokenType.RPAREN));

        NodoParseTree cuerpoIf = new NodoParseTree("IF_BODY");

        if (Tok == TokenType.LBRACE)
            cuerpoIf.agregarHijo(LISTA_INSTRUCCIONES());
        else
            cuerpoIf.agregarHijo(INSTRUCCION());

        ifNodo.agregarHijo(cuerpoIf);

        // ELSE opcional
        if (this.Tok == TokenType.ELSE) {

            ifNodo.agregarHijo(eat(TokenType.ELSE));

            NodoParseTree cuerpoElse = new NodoParseTree("ELSE_BODY");

            if (Tok == TokenType.LBRACE)
                cuerpoElse.agregarHijo(LISTA_INSTRUCCIONES());
            else
                cuerpoElse.agregarHijo(INSTRUCCION());
    
            ifNodo.agregarHijo(cuerpoElse);
        }

        return ifNodo;
    }
    private NodoParseTree FOR() {
        
        NodoParseTree forNodo = new NodoParseTree("FOR");

        forNodo.agregarHijo(eat(TokenType.FOR));
        forNodo.agregarHijo(eat(TokenType.LPAREN));
        
        // 1. Declaración

        if (esTipo(Tok)) {
            forNodo.agregarHijo(DECLARACION());
        } else if (Tok != TokenType.SEMICOLON) {
            forNodo.agregarHijo(ASIGNACION());
        } else {
            forNodo.agregarHijo(new NodoParseTree("<->"));
        }

        forNodo.agregarHijo(eat(TokenType.SEMICOLON));

        forNodo.agregarHijo(CALCULO());
        
        forNodo.agregarHijo(eat(TokenType.SEMICOLON));
        
        NodoParseTree incremento = new NodoParseTree("INCREMENTO");
        
        if (this.Tok == TokenType.IDENTIFIER) {
            if (esElementoArray(this.Tok)) {
                incremento.agregarHijo(ARRAY_ACCESS());
            } else {
                incremento.agregarHijo(eat(TokenType.IDENTIFIER));
            }
            
            if (this.Tok == TokenType.INC || this.Tok == TokenType.DEC) {
                incremento.agregarHijo(eat(this.Tok));
            } else if (this.Tok == TokenType.ASSIGN) {
                incremento.agregarHijo(eat(TokenType.ASSIGN));
                incremento.agregarHijo(CALCULO());
            }
        }
        
        forNodo.agregarHijo(incremento);
        forNodo.agregarHijo(eat(TokenType.RPAREN));
        
        //forNodo.agregarHijo(eat(TokenType.LBRACE));
        
        NodoParseTree cuerpo = new NodoParseTree("FOR_BODY");
        
        if(Tok == TokenType.LBRACE)
            cuerpo.agregarHijo(LISTA_INSTRUCCIONES());
        else
            cuerpo.agregarHijo(INSTRUCCION());

        forNodo.agregarHijo(cuerpo);
        
        //forNodo.agregarHijo(eat(TokenType.RBRACE));
        
        return forNodo;
    }
            
    private NodoParseTree ASIGNACION() {
        
        NodoParseTree asigNodo = new NodoParseTree("ASIGNACION");

        // asignación a arreglo
        if (esElementoArray(this.Tok))  // Asignación a arreglo arreglo[a] = CALCULO();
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

    private NodoParseTree DECLARACION() {

        NodoParseTree decl = new NodoParseTree("DECLARACION");

        decl.agregarHijo(eat(this.Tok));

        while (this.Tok == TokenType.ASTERISK) {
            decl.agregarHijo(eat(TokenType.ASTERISK));
        }

        NodoParseTree id = eat(TokenType.IDENTIFIER);
        decl.agregarHijo(id);

        if (this.Tok == TokenType.LBRACKET) {

            decl.agregarHijo(eat(TokenType.LBRACKET));

            if (this.Tok != TokenType.RBRACKET)
                decl.agregarHijo(CALCULO(TokenType.RBRACKET));

            decl.agregarHijo(eat(TokenType.RBRACKET));

            if (this.Tok == TokenType.ASSIGN) {
                eat(TokenType.ASSIGN);
                decl.agregarHijo(INIT_ARRAY());
            }
        }

        else if (this.Tok == TokenType.ASSIGN) {

            NodoParseTree init = new NodoParseTree("INIT");
            init.agregarHijo(eat(TokenType.ASSIGN));
            init.agregarHijo(CALCULO(TokenType.SEMICOLON));

            decl.agregarHijo(init);
        }

        return decl;
    }
    private NodoParseTree INIT_ARRAY()  {

        NodoParseTree initNode = new NodoParseTree("INIT_ARRAY");

        initNode.agregarHijo(eat(TokenType.LBRACE));

        if (this.Tok != TokenType.RBRACE) {

            initNode.agregarHijo(CALCULO(TokenType.COMMA, TokenType.RBRACE));

            while (this.Tok == TokenType.COMMA) {
                initNode.agregarHijo(eat(TokenType.COMMA));
                initNode.agregarHijo(CALCULO(TokenType.COMMA, TokenType.RBRACE));
            }
        }

        initNode.agregarHijo(eat(TokenType.RBRACE));
        return initNode;
    }

    private NodoParseTree CALCULO(TokenType... limites) {

        Set<TokenType> limitesSet = Set.of(limites);        
        NodoParseTree nodoCalculo = new NodoParseTree("CALCULO");
        Stack<NodoParseTree> operandos = new Stack<>();
        Stack<NodoParseTree> operadores = new Stack<>();
        int nivelParentesis = 0;
        
        while (this.Tok != TokenType.SEMICOLON && 
        this.Tok != TokenType.EOF &&
        !(limitesSet.contains(this.Tok) && nivelParentesis == 0)) {
            
            // Procesar operadores unarios de punteros (prefijos)
            if (this.Tok == TokenType.ASTERISK && esInicioDeExpresion(operandos, operadores)) {
                NodoParseTree operadorUnario = eat(this.Tok);
                operadorUnario.setTipo("UNARY_" + operadorUnario.getTipo());
                operadores.push(operadorUnario);
                continue;
                // Si no es unario, se procesa como operador binario (multiplicación)
            }

            if (this.Tok == TokenType.MINUS && esInicioDeExpresion(operandos, operadores)) {
                NodoParseTree operadorUnario = eat(TokenType.MINUS);
                operadorUnario.setTipo("UNARY_MINUS");
                operadores.push(operadorUnario);
                continue;
            }

            if (this.Tok == TokenType.PLUS && esInicioDeExpresion(operandos, operadores)) {
                NodoParseTree operadorUnario = eat(TokenType.PLUS);
                operadorUnario.setTipo("UNARY_PLUS");
                operadores.push(operadorUnario);
                continue;
            }



            if (this.Tok == TokenType.AMPERSAND) {
                NodoParseTree operadorUnario = eat(TokenType.AMPERSAND);
                operadores.push(operadorUnario);
                continue;
            }
            
            // Procesar operador flecha (->)
            if (this.Tok == TokenType.ARROW) {
                while (!operadores.isEmpty() && 
                    !operadores.peek().getTipo().equals("LPAREN") &&
                    getPrecedenciaDeNodo(operadores.peek()) <= this.Tok.getPrecedencia()) {
                    construirSubArbol(operandos, operadores);
                }
                operadores.push(eat(TokenType.ARROW));
                continue;
            }
            
            // Procesar operandos
            if (esOperando(this.Tok) || this.Tok == TokenType.STRING) {
                
                if (esFuncion(this.Tok)) {
                    operandos.push(CALL());
                } 
                else if (esElementoArray(this.Tok)) {
                    operandos.push(ARRAY_ACCESS());    
                } 
                else {
                    operandos.push(eat(this.Tok));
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
            else if (this.Tok.esOperador()) {
                
                while (!operadores.isEmpty() && 
                    !operadores.peek().getTipo().equals("LPAREN") &&
                    !esOperadorUnario(operadores.peek()) &&
                    getPrecedenciaDeNodo(operadores.peek()) <= this.Tok.getPrecedencia()) {
                    
                    construirSubArbol(operandos, operadores);
                }
                
                operadores.push(eat(this.Tok));
            }
            // Paréntesis izquierdo
            else if (this.Tok == TokenType.LPAREN) {
                operadores.push(eat(TokenType.LPAREN));
                nivelParentesis++;
            }
            // Paréntesis derecho
            else if (this.Tok == TokenType.RPAREN) {
                if (nivelParentesis > 0) {
                    
                    while (!operadores.isEmpty() && 
                        !operadores.peek().getTipo().equals("LPAREN")) {
                        construirSubArbol(operandos, operadores);
                    }
                    
                    if (!operadores.isEmpty() && 
                        operadores.peek().getTipo().equals("LPAREN")) {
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
            else if (this.Tok == TokenType.COMMA) {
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
            if (operadores.peek().getTipo().equals("LPAREN")) {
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

    private boolean esInicioDeExpresion(Stack<NodoParseTree> operandos, Stack<NodoParseTree> operadores) {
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
        String tipo = nodo.getTipo();
        return tipo.equals("UNARY_ASTERISK") || 
        tipo.equals("UNARY_MINUS") || 
        tipo.equals("AMPERSAND") ||
        tipo.equals("UNARY_PLUS");
    }

    // Método auxiliar para obtener precedencia de un nodo
    private int getPrecedenciaDeNodo(NodoParseTree nodo) {
        try {
            TokenType tipo = TokenType.valueOf(nodo.getTipo());
            return tipo.getPrecedencia();
        } catch (IllegalArgumentException e) {
            return -1;
        }
    }


    // Sobrecarga para mantener compatibilidad
    private NodoParseTree CALCULO() {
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
    private NodoParseTree CALL() {  
        NodoParseTree nodoLlamada = new NodoParseTree("LLAMADA");
        
        nodoLlamada.agregarHijo(eat(TokenType.IDENTIFIER));
        nodoLlamada.agregarHijo(eat(TokenType.LPAREN));
        
        // Procesar argumentos usando CALCULO
        if (this.Tok != TokenType.RPAREN) {
            NodoParseTree argumentos = new NodoParseTree("ARGUMENTOS");
            
            // Primer argumento
            argumentos.agregarHijo(CALCULO(TokenType.COMMA, TokenType.RPAREN));
            
            // Argumentos adicionales
            while (this.Tok == TokenType.COMMA) {
                eat(TokenType.COMMA);
                argumentos.agregarHijo(CALCULO(TokenType.COMMA, TokenType.RPAREN));
            }
            
            nodoLlamada.agregarHijo(argumentos);
        }
        
        nodoLlamada.agregarHijo(eat(TokenType.RPAREN));
        
        return nodoLlamada;
    }

    private NodoParseTree ARRAY_ACCESS() {
        NodoParseTree nodoAccessoArray = new NodoParseTree("ARRAY_ACCESS");

        nodoAccessoArray.agregarHijo(eat(TokenType.IDENTIFIER));
        nodoAccessoArray.agregarHijo(eat(TokenType.LBRACKET));
        nodoAccessoArray.agregarHijo(CALCULO(TokenType.RBRACKET));        
        nodoAccessoArray.agregarHijo(eat(TokenType.RBRACKET));
        
        return nodoAccessoArray;
    }

    @SuppressWarnings("unused")
    private NodoParseTree IMPORTS() {
        // Si no empieza con #, no hay imports que procesar
        if (this.Tok != TokenType.HASH) 
            return null;

        // Creamos un nodo contenedor para los imports
        NodoParseTree listaImports = new NodoParseTree("IMPORTS");

        // Mientras el token actual sea #, seguimos extrayendo imports
        while (this.Tok == TokenType.HASH && !this.ParserError) {
            NodoParseTree nodoHijo = new NodoParseTree("IMPORT");
            
            nodoHijo.agregarHijo(eat(TokenType.HASH));
            nodoHijo.agregarHijo(eat(TokenType.INCLUDE));
            nodoHijo.agregarHijo(eat(TokenType.LT));
            nodoHijo.agregarHijo(eat(TokenType.LIB_ID));
            nodoHijo.agregarHijo(eat(TokenType.GT));
            
            listaImports.agregarHijo(nodoHijo);
            
            // Actualizar el token actual para la siguiente vuelta del while
            if (iterator < tokens.size()) {
                this.Tok = tokens.get(iterator).getTokenType();
            } else {
                break;
            }
        }

        return listaImports;
    }
    
    private NodoParseTree PARAMS() {

        NodoParseTree params = new NodoParseTree("PARAMS");

        if (!esTipo(this.Tok))
            return params;  

        do {
            NodoParseTree param = new NodoParseTree("PARAM");

            param.agregarHijo(eat(this.Tok));
            param.agregarHijo(eat(TokenType.IDENTIFIER));

            if (this.Tok == TokenType.LBRACKET) {
                param.agregarHijo(eat(TokenType.LBRACKET));

                if (this.Tok == TokenType.NUMBER) 
                    param.agregarHijo(eat(TokenType.NUMBER));
                
                param.agregarHijo(eat(TokenType.RBRACKET));
            }

            params.agregarHijo(param);

            if (this.Tok == TokenType.COMMA)
                eat(TokenType.COMMA);
            else
                break;

        } while (esTipo(this.Tok));

        return params;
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
    
    private NodoParseTree eat(TokenType tok) {
        if (this.ParserError) return null;

        if (iterator >= this.tokens.size() || iterator < 0) 
            return null;
        
        if (this.Tok.equals(tok)) {
            String lexema = "";
            if (iterator < tokens.size()) 
                lexema = tokens.get(iterator).getLexema();
                        
            // Crear nodo con tipo, valor y lexema
            NodoParseTree nodo = new NodoParseTree(this.Tok.name(), null, lexema, lineaActual);
            
            System.out.println("✓ Token consumido: " + this.Tok + " (lexema: '" + lexema + "') en línea " + lineaActual);
            Avanzar();
            return nodo;
        } else {
            this.ParserError = true;
            System.err.println("Parser: Error sintáctico en línea " + lineaActual + 
                            ". Se esperaba " + tok.name() + " pero se encontró " + this.Tok.name());            
            return null;
        }
    }

    private void Avanzar() {
        iterator++;    

        if (iterator < tokens.size()) 
            this.Tok = tokens.get(iterator).getTokenType();
        else 
            System.out.println("Sin errores de Parser");
    }

    public boolean isParserError() {
        return ParserError;
    }

    public void setParserError(boolean parserError) {
        this.ParserError = parserError;
    }

    public NodoParseTree getArbolSintactico() {
        return this.arbolSintactico;
    }
}
