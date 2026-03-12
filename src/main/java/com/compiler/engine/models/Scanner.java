package com.compiler.engine.models;

import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.models.exceptions.CompilExceptionType;
import com.compiler.engine.services.AutomataService;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.TokenError;
import com.compiler.models.tokensLexicos.TokenValor;
import com.compiler.models.tokensLexicos.types.DataType;
import com.compiler.models.tokensLexicos.types.EstadoType;
import com.compiler.models.tokensLexicos.types.FormatType;
import com.compiler.models.tokensLexicos.Simbol;
import com.compiler.models.tokensLexicos.types.TokenType;

import java.util.Map;


public class Scanner {

    private final Map<String, TokenType> palabrasReservadas = Map.ofEntries(
            Map.entry("auto", TokenType.AUTO),
            Map.entry("break", TokenType.BREAK),
            Map.entry("case", TokenType.CASE),
            Map.entry("char", TokenType.CHAR),
            Map.entry("const", TokenType.CONST),
            Map.entry("continue", TokenType.CONTINUE),
            Map.entry("default", TokenType.DEFAULT),
            Map.entry("do", TokenType.DO),
            Map.entry("double", TokenType.DOUBLE),
            Map.entry("else", TokenType.ELSE),
            Map.entry("enum", TokenType.ENUM),
            Map.entry("extern", TokenType.EXTERN),
            Map.entry("float", TokenType.FLOAT),
            Map.entry("for", TokenType.FOR),
            Map.entry("goto", TokenType.GOTO),
            Map.entry("if", TokenType.IF),
            Map.entry("int", TokenType.INT),
            Map.entry("long", TokenType.LONG),
            Map.entry("register", TokenType.REGISTER),
            Map.entry("return", TokenType.RETURN),
            Map.entry("short", TokenType.SHORT),
            Map.entry("signed", TokenType.SIGNED),
// Map.entry("sizeof", TokenType.SIZEOF),
            Map.entry("static", TokenType.STATIC),
            Map.entry("struct", TokenType.STRUCT),
            Map.entry("switch", TokenType.SWITCH),
            Map.entry("typedef", TokenType.TYPEDEF),
            Map.entry("union", TokenType.UNION),
            Map.entry("unsigned", TokenType.UNSIGNED),
            Map.entry("void", TokenType.VOID),
            Map.entry("volatile", TokenType.VOLATILE),
            Map.entry("while", TokenType.WHILE),
            Map.entry("_Packed", TokenType.PACKED),
            Map.entry("include", TokenType.INCLUDE)
    );

    private final AutomataService automata;
    private final ProgramService programa;
    private EstadoType estadoAct;
    private StringBuilder lexema;
    private char carAct;
    private char[] chars;
    private int iCar, lineaIn, columnaIn, lineaActual, columnaActual;

    public Scanner( ProgramService programa ) {
        this.programa = programa;
        this.automata = new AutomataService(programa);
    }

    //PRINCIPAL:
    public void scan( String codigoFuente ) throws CompilException {

        inicializar(codigoFuente);

        while (iCar < chars.length) {

            carAct = chars[iCar];

            if ( esCaracterFormato() || esPalabra() || esNumero()
<<<<<<< HEAD
                    || esOperador() || esPuntuacion()
                    || esCadena() || esComentario() )
=======
                    || esOperador() || esComentario()
                    || esPuntuacion() || esCadena() )
>>>>>>> 9bc3830 ("260312_Ajustes_Scanner")
                continue;
                agregarError(new Token( lineaIn, columnaIn, TokenType.UNKNOWN, String.valueOf(carAct)), "Token Desconocido");
                iCar++;
            //break;
        }

        agregarToken( TokenType.EOF );
    }

    public void LanzarErrores() throws CompilException {
        programa.lanzarErrores();
    }

    //RUTINAS:
    private void inicializar(String codigoFuente) {
        iCar = 0;
        lineaIn = columnaIn = lineaActual = columnaActual = 1;
        lexema = new StringBuilder();
        chars = codigoFuente.toCharArray();
        programa.reset();
        programa.setException(
                new CompilException( CompilExceptionType.LEXICO )
        );
    }

    private void sigCar() {
        iCar++;
        columnaActual++;
        automata.sigValor( carAct );
    }

    private void agregarToken(TokenType tipo) {
        agregarToken(new Token( lineaIn, columnaIn, tipo, lexema.toString() ));
    }

    private void agregarToken(Token token) {
        programa.sigToken(token);
        automata.sigToken( token );
        lexema.setLength(0);
        sicronizarContador();
    }

    private void agregarTokenAutomata(TokenType tipo){
        agregarTokenAutomata(
                new Token( lineaIn, columnaIn, tipo, lexema.toString() )
        );
    }
    private void agregarTokenAutomata(Token token) {
        automata.sigToken( token );
        lexema.setLength(0);
        sicronizarContador();
    }
    private void sicronizarContador() {
        lineaIn = lineaActual;
        columnaIn = columnaActual;
    }

    private void agregarError( String msg, TokenType tokenType ) {
        agregarError(
                new Token(
                        lineaIn, columnaIn, tokenType, lexema.toString()
                ), msg
        );
    }

    private void agregarError( Token token, String msg ) {
        TokenError error = programa.agregarError(token, msg);
        agregarToken(error);
    }

    private void agregarSimbolo(TokenType tipo, DataType dataType) {
        agregarToken( new Simbol(
<<<<<<< HEAD
                new Token( lineaIn, columnaIn, tipo, lexema.toString()), dataType)
=======
                new Token( lineaActual, columnaActual, tipo, lexema.toString()), dataType)
>>>>>>> 9bc3830 ("260312_Ajustes_Scanner")
        );
    }

    private void agregarValor(TokenType tipo, DataType dataType, FormatType formatType) {
        agregarToken( new TokenValor(
<<<<<<< HEAD
                        new Token( lineaIn, columnaIn, tipo, lexema.toString())
=======
                        new Token( lineaActual, columnaActual, tipo, lexema.toString())
>>>>>>> 9bc3830 ("260312_Ajustes_Scanner")
                        , dataType, formatType
                )
        );
    }

    private char traducirEscape(char c) {
        switch (c) {
            case 'n':
                return '\n';
            case 't':
                return '\t';
            case 'r':
                return '\r';
            case '0':
                return '\0';
            case '"':
                return '"';
            case '\\':
                return '\\';
            default:
                agregarError( new Token( lineaIn, columnaIn, TokenType.UNKNOWN, "\\" + c), "Escape inválido: \\" + c );
                return c; // recuperación
        }
    }

    private boolean hayMas() {
        return iCar + 1 < chars.length;
    }

    //REGEX:
    private boolean esCadena() {
<<<<<<< HEAD
            if (carAct != '"') return false;
        automata.setEstadoTypeAct(EstadoType.PUNTUACION);
        sigCar(); // saltar "
        sicronizarContador();
        carAct = chars[iCar];

                if( iCar < chars.length && carAct != '"') {
                    automata.sigEstado();
                        do {
                            automata.setEstadoTypeAct(EstadoType.CADENA);
                            if (carAct == '\\') {

                                if (!hayMas()) {
                                    agregarError("Escape incompleto", TokenType.STRING);
                                    break;
                                }

                                char escapado = traducirEscape(chars[iCar + 1]);
                                lexema.append(escapado);
                                sigCar();

                            } else lexema.append(carAct);

                            sigCar();
                            carAct = chars[iCar];
                        } while ( iCar < chars.length && carAct != '"' );
                }

            Token token = new Token( lineaIn, columnaIn, TokenType.STRING, lexema.toString() );
                if (iCar < chars.length && carAct == '"') {
                    automata.setEstadoTypeAct(EstadoType.PUNTUACION);
                    sigCar(); // cerrar "
                    automata.sigToken( token );
                    agregarToken( token );
=======
        if (carAct != '"') return false;
        int lineaIn = lineaActual, colIn = columnaActual;
        sigCar(); // saltar "
        carAct = chars[iCar];

                while ( iCar < chars.length && carAct != '"' ) {

                        if (carAct == '\\') {

                                if ( !hayMas() ) {
                                    agregarError("Escape incompleto", TokenType.STRING);
                                    break;
                                }

                            char escapado = traducirEscape(chars[iCar + 1]);
                            lexema.append(escapado);
                            sigCar();

                        } else lexema.append(carAct);

                    sigCar();
                    carAct = chars[iCar];
                }

            Token token = new Token( lineaIn, colIn, TokenType.STRING, lexema.toString() );
                if (iCar < chars.length && carAct == '"') {
                    agregarToken( token );
                    sigCar(); // cerrar "
>>>>>>> 9bc3830 ("260312_Ajustes_Scanner")
                } else
                    agregarError(token, "Cadena no cerrada");

        return true;
    }

    private boolean esPuntuacion() {

        if (carAct == '(') {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append(carAct);
            agregarToken( TokenType.LPAREN );
            sigCar();
            return true;
        }

        if (carAct == ')') {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append(carAct);
            agregarToken( TokenType.RPAREN);
            sigCar();
            return true;
        }

        if (carAct == '{') {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append(carAct);
            agregarToken( TokenType.LBRACE );
            sigCar();
            return true;
        }

        if (carAct == '}') {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append(carAct);
            agregarToken( TokenType.RBRACE );
            sigCar();
            return true;
        }

        if (carAct == '[') {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.LBRACKET );
            return true;
        }

        if (carAct == ']') {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.RBRACKET );
            return true;
        }
        if (carAct == ';') {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.SEMICOLON );
            return true;
        }
        if (carAct == ',') {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.COMMA );
            return true;
        }

        return false;
    }

    private boolean esComentario() throws CompilException {
        if (carAct == '/') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_ARITMETICO);
            lexema.append(carAct);
            sigCar();
            automata.sigEstado();

            if (iCar < chars.length && chars[iCar] == '=') {
                automata.setEstadoTypeAct(EstadoType.OPERADOR_ARITMETICO);
                lexema.append('=');
                sigCar();
                agregarToken(TokenType.DIV_ASSIGN); // /=
            } else if (iCar < chars.length && chars[iCar] == '/') {
                comentarioSimple();
            } else if (iCar < chars.length && chars[iCar] == '*') {
                if( !comentarioBlock() )
                    programa.lanzarErrores();
            } else
                agregarToken(TokenType.DIV); // /

            return true;
        }

        return false;
    }

<<<<<<< HEAD
    private void comentarioSimple(){
        automata.setEstadoTypeAct(EstadoType.PUNTUACION);
        lexema.append('/');
        sigCar();
        agregarTokenAutomata(TokenType.LINE_COMMENT); // //
            if (iCar < chars.length)
                    while ( carAct != '\n' ) {
                        iCar++;
                            if (iCar < chars.length)
                                carAct = chars[iCar];
                            else return;
                    }
    }

    private boolean comentarioBlock() {
            iCar++;
            lexema.append('*');
            Token token = new Token( lineaIn, columnaIn, TokenType.LBLOCK_COMMENT, lexema.toString() );

                while( iCar < chars.length ) {

                        if( chars[iCar] == '*')
                            if ( hayMas()
                                && chars[iCar+1] == '/' )
                            break;

                        iCar+=2;
                }

                if (iCar > chars.length ){
                    agregarError( token, "COMENTARIO SIN CERRAR!!!" );
                    return false;
                } else agregarTokenAutomata( token );

            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append('*');
=======
    private boolean esCaracterFormato() {
        if (Character.isWhitespace(carAct)) {
                if (carAct == '\n' || carAct == '\r')
                    sigLinea();
                else if( carAct == '\t' ) columnaActual += 4;
>>>>>>> 9bc3830 ("260312_Ajustes_Scanner")
            sigCar();
            lexema.append('/');
            sigCar();
            automata.sigEstado();
            agregarTokenAutomata(TokenType.RBLOCK_COMMENT);
            return true;
    }

    private boolean esCaracterFormato() {
        if (Character.isWhitespace(carAct)) {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
                if (carAct == '\n' || carAct == '\r')
                    sigLinea();
                else if( carAct == '\t' ) columnaActual += 4;
            iCar++;columnaActual++;
            sicronizarContador();
            return true;
        }
        return false;
    }

    private void sigLinea() {
        lineaActual++;
        columnaActual=1;
        sicronizarContador();
    }

    private boolean esPalabra() {

        if (!(Character.isLetter(carAct) || carAct == '_'))
            return false;

        automata.setEstadoTypeAct(EstadoType.CADENA);

        while (iCar < chars.length && (Character.isLetter(chars[iCar]) || Character.isDigit(chars[iCar]) || chars[iCar] == '_')) {
            lexema.append(chars[iCar]);
            sigCar();
        }

        String palabra = lexema.toString();

        if (palabrasReservadas.containsKey(palabra)) {
            agregarToken(palabrasReservadas.get(palabra));
            return true;
        }

        // Verificar si es una biblioteca (ej: stdio.h)
        if (iCar < chars.length - 2 &&
                chars[iCar] == '.' &&
                Character.isLetter(chars[iCar + 1])) {

            lexema.append('.');  // Añadir el punto
            sigCar();  // Saltar el punto
            // Consumir la extensión (ej: 'h' en stdio.h)
            while (iCar < chars.length &&
                    (Character.isLetter(chars[iCar]) || Character.isDigit(chars[iCar]))) {
                lexema.append(chars[iCar]);
                sigCar();
            }

            agregarToken(TokenType.LIB_ID);
        } else
            agregarToken(TokenType.IDENTIFIER);

        return true;
    }

    private boolean esNumero() {
//numeros binarios y hexadecimales
        if (chars[iCar] == '0' && hayMas()) {
        automata.setEstadoTypeAct(EstadoType.DIGITO);
            if (chars[iCar + 1] == 'b' || chars[iCar + 1] == 'B') {
                lexema.append('0');
                lexema.append(chars[iCar + 1]);
                sigCar();sigCar();

                while (iCar < chars.length && (chars[iCar] == '0' || chars[iCar] == '1')) {
                    lexema.append(chars[iCar]);
                    sigCar();
                }

                if (lexema.length() <= 2)
                    agregarError("Numero binario inválido", TokenType.NUMBER);
                else agregarValor(TokenType.NUMBER, DataType.ENTERO, FormatType.BINARIO);

                return true;
            }

            if (chars[iCar + 1] == 'x' || chars[iCar + 1] == 'X') {
                automata.setEstadoTypeAct(EstadoType.DIGITO);
                lexema.append('0');
                lexema.append(chars[iCar + 1]);
                sigCar();sigCar();

                while (iCar < chars.length &&
                        (Character.isDigit(chars[iCar]) ||
                                (chars[iCar] >= 'a' && chars[iCar] <= 'f') ||
                                (chars[iCar] >= 'A' && chars[iCar] <= 'F'))) {
                    lexema.append(chars[iCar]);
                    sigCar();
                }

                if (lexema.length() <= 2)
                    agregarError("Numero hexadecimal inválido", TokenType.NUMBER);
                else agregarValor(TokenType.NUMBER, DataType.ENTERO, FormatType.HEX);

                return true;
            }
        }

        //numeros octales
        if (chars[iCar] == '0' && hayMas() && chars[iCar + 1] >= '0' && chars[iCar + 1] <= '7') {
        automata.setEstadoTypeAct(EstadoType.DIGITO);
            lexema.append('0');
            sigCar();

            while (iCar < chars.length && chars[iCar] >= '0' && chars[iCar] <= '7') {
                lexema.append(chars[iCar]);
                sigCar();
            }

            agregarValor(TokenType.NUMBER, DataType.ENTERO, FormatType.OCTAL);
            return true;
        }


//numeros decimales
        if (Character.isDigit(carAct) || (carAct == '.' && hayMas() && Character.isDigit(chars[iCar + 1]))) {
            automata.setEstadoTypeAct(EstadoType.DIGITO);
            boolean esExp = false;
            boolean esFloat = false;

            while (iCar < chars.length) {
                char ch = chars[iCar];

                if (Character.isDigit(ch))
                    lexema.append(ch);

                else if (ch == '.' && !esFloat && !esExp) {
                    esFloat = true;
                    lexema.append(ch);
                } else if ((ch == 'e' || ch == 'E') && !esExp) {
                    esExp = true;
                    esFloat = true;
                    lexema.append(ch);

                    if (iCar + 1 < chars.length && (chars[iCar + 1] == '+' || chars[iCar + 1] == '-')) {
                        sigCar();
                        lexema.append(chars[iCar]);
                    }
                } else  break;

                sigCar();
            }

            String numero = lexema.toString();

            if (numero.matches(".*[eE][+-]?$") || numero.endsWith(".")) {
                agregarError("ERROR: Número inválido (" + numero + ")\n", TokenType.NUMBER);
            } else {
                if (esFloat)
                    agregarValor( TokenType.NUMBER, DataType.REAL, FormatType.DECIMAL );
                else
                    agregarValor( TokenType.NUMBER, DataType.ENTERO, FormatType.DECIMAL );
            }

            return true;
        }

        return false;
    }

    private boolean esOperador() {
        if (carAct == '=') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_ARITMETICO);
            lexema.append(carAct);
            sigCar();

            if (iCar < chars.length && chars[iCar] == '=') {
                automata.setEstadoTypeAct(EstadoType.OPERADOR_LOGICO);
                lexema.append('=');
                sigCar();
                automata.sigEstado();
                agregarToken(TokenType.EQ);
            } else agregarToken(TokenType.ASSIGN);

            return true;
        }

        if (carAct == '!') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_LOGICO);
            lexema.append(carAct);
            sigCar();

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                automata.sigEstado();
                agregarToken(TokenType.NE);
            } else agregarToken(TokenType.NOT);

            return false;
        }

        if (carAct == '<') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_RELACIONAL);
            lexema.append(carAct);
            sigCar();
            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                automata.sigEstado();
                agregarToken(TokenType.LE);
            } else agregarToken(TokenType.LT);
            return true;
        }

        if (carAct == '>') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_RELACIONAL);
            lexema.append(carAct);
            sigCar();
            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                automata.sigEstado();
                agregarToken(TokenType.GE);
            } else agregarToken(TokenType.GT);
            return true;
        }

        if (carAct == '+') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_ARITMETICO);
            lexema.append(carAct);
            sigCar();
                if (iCar < chars.length && chars[iCar] == '+') {
                    lexema.append('+');
                    sigCar();
                    automata.sigEstado();
                    agregarToken(TokenType.INC);   // ++
                } else if (iCar < chars.length && chars[iCar] == '=') {
                    lexema.append('=');
                    sigCar();
                    automata.sigEstado();
                    agregarToken(TokenType.PLUS_ASSIGN); // +=
                } else agregarToken(TokenType.PLUS); // +
            return true;
        }

        if (carAct == '-') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_ARITMETICO);
            lexema.append(carAct);
            sigCar();
                if (iCar < chars.length && chars[iCar] == '-') {
                    lexema.append('-');
                    sigCar();
                    automata.sigEstado();
                    agregarToken(TokenType.DEC);
                } else if (iCar < chars.length && chars[iCar] == '=') {
                    lexema.append('=');
                    sigCar();
                    automata.sigEstado();
                    agregarToken(TokenType.MINUS_ASSIGN);
                } else agregarToken(TokenType.MINUS);

            return true;
        }

        if (carAct == '*') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_ARITMETICO);
            lexema.append(carAct);
            sigCar();

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                automata.sigEstado();
                agregarToken(TokenType.MUL_ASSIGN);
            } else agregarToken(TokenType.ASTERISK);

            return true;
        }

        if (carAct == '%') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_ARITMETICO);
            lexema.append(carAct);
            sigCar();
            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                automata.sigEstado();
                agregarToken(TokenType.MOD_ASSIGN); // %=
            } else agregarToken(TokenType.MOD); // %
            return true;
        }

        if (carAct == '#') {
            automata.setEstadoTypeAct(EstadoType.PUNTUACION);
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.HASH );
            return true;
        }

        if (carAct == '&') {
            automata.setEstadoTypeAct(EstadoType.OPERADOR_LOGICO);
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.AND );
            return true;
        }

        return false;
    }


    /*SALIDA
    private void error(String msg) {
        System.out.println("Error léxico: " + msg);
    }


    public void writeScan() {
        for (Token token : this.tokens)
            System.out.println(token.getTokenType().name() + " | " + token.getLexema());
//formatLexerOutput(scannedResult);
//codeAreaLexico.replaceText(this.TokensString);
    }*/

}