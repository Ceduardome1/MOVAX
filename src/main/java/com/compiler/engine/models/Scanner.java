package com.compiler.engine.models;

import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.models.exceptions.CompilExceptionType;
import com.compiler.engine.services.AutomataService;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.TokenError;
import com.compiler.models.tokensLexicos.TokenValor;
import com.compiler.models.tokensLexicos.types.DataType;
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
    private StringBuilder lexema, scanned;
    private char carAct;
    private char[] chars;
    private int iCar, lineaActual, columnaActual;

    public Scanner( ProgramService programa ) {
        this.programa = programa;
        this.automata = new AutomataService(programa);
    }

    //PRINCIPAL:
    public void scan( String codigoFuente) throws CompilException {

        inicializar(codigoFuente);

        while (iCar < chars.length) {

            carAct = chars[iCar];

            if ( esCaracterFormato() || esPalabra() || esNumero()
                    || esOperador() || esComentario()
                    || esPuntuacion() || esCadena() )
                continue;

            if (iCar == chars.length)
                agregarToken( TokenType.EOF );
            else
                agregarError(new Token( lineaActual, columnaActual, TokenType.UNKNOWN, String.valueOf(carAct)), "Token Desconocido");
            break;
        }

        programa.lanzarErrores();
    }

    //RUTINAS:
    private void inicializar(String codigoFuente) {
        iCar = 0;
        lineaActual = columnaActual = 1;
        lexema = new StringBuilder();
        scanned = new StringBuilder();
        chars = codigoFuente.toCharArray();
        programa.reset();
        programa.setException(
                new CompilException(CompilExceptionType.LEXICO)
        );
    }

    private void sigCar() {
        iCar++;
        columnaActual++;
        //automata.sigArista( carAct );
    }

    private void agregarToken(TokenType tipo) {
        agregarToken(new Token( lineaActual, columnaActual, tipo, lexema.toString() ));
    }

    private void agregarToken(Token token) {
        programa.sigToken(token);
        //automata.sigToken( token );
        lexema.setLength(0);
    }

    private void agregarError( String msg, TokenType tokenType ) {
        agregarError(
                new Token(
                        lineaActual, columnaActual, tokenType, lexema.toString()
                ), msg
        );
    }

    private void agregarError( Token token, String msg ) {
        TokenError error = programa.agregarError(token, msg);
        agregarToken(error);
    }

    private void agregarSimbolo(TokenType tipo, DataType dataType) {
        agregarToken( new Simbol(
                new Token( lineaActual, columnaActual, tipo, lexema.toString()), dataType)
        );
    }

    private void agregarValor(TokenType tipo, DataType dataType, FormatType formatType) {
        agregarToken( new TokenValor(
                        new Token( lineaActual, columnaActual, tipo, lexema.toString())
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
                agregarError( new Token( lineaActual, columnaActual, TokenType.UNKNOWN, "\\" + c), "Escape inválido: \\" + c );
                return c; // recuperación
        }
    }

    private boolean hayMas() {
        return iCar + 1 < chars.length;
    }

    //REGEX:
    private boolean esCadena() {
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
                } else
                    agregarError(token, "Cadena no cerrada");

        return true;
    }

    private boolean esPuntuacion() {

        if (carAct == '(') {
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.LPAREN );
            return true;
        }

        if (carAct == ')') {
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.RPAREN);
            return true;
        }

        if (carAct == '{') {
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.LBRACE );
            return true;
        }

        if (carAct == '}') {
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.RBRACE );
            return true;
        }

        if (carAct == '[') {
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.LBRACKET );
            return true;
        }

        if (carAct == ']') {
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.RBRACKET );
            return true;
        }
        if (carAct == ';') {
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.SEMICOLON );
            return true;
        }
        if (carAct == ',') {
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.COMMA );
            return true;
        }

        return false;
    }

    private boolean esComentario() {
        if (carAct == '/') {
            lexema.append(carAct);
            sigCar();

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                agregarToken(TokenType.DIV_ASSIGN); // /=
            } else if (iCar < chars.length && chars[iCar] == '/') {
                lexema.append('/');
                sigCar();
                agregarToken(TokenType.LINE_COMMENT); // //
            } else if (iCar < chars.length && chars[iCar] == '*') {
                lexema.append('*');
                sigCar();
                agregarToken(TokenType.LBLOCK_COMMENT); // /*
            } else
                agregarToken(TokenType.DIV); // /

            return true;
        }

        return false;
    }

    private boolean esCaracterFormato() {
        if (Character.isWhitespace(carAct)) {
                if (carAct == '\n' || carAct == '\r')
                    sigLinea();
                else if( carAct == '\t' ) columnaActual += 4;
            sigCar();
            return true;
        }
        return false;
    }

    private void sigLinea() {
        lineaActual++;
        columnaActual=1;
    }

    private boolean esPalabra() {

        if (!(Character.isLetter(carAct) || carAct == '_'))
            return false;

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
                } else {
                    break;
                }
                sigCar();
            }

            String numero = lexema.toString();

            if (numero.matches(".*[eE][+-]?$") || numero.endsWith(".")) {
                agregarError("ERROR: Número inválido (" + numero + ")\n", TokenType.NUMBER);
            } else {
                if (esFloat)
                    agregarValor(TokenType.NUMBER, DataType.REAL, FormatType.DECIMAL);
                else
                    agregarValor(TokenType.NUMBER, DataType.ENTERO, FormatType.DECIMAL);
            }

            return true;
        }

        return false;
    }

    private boolean esOperador() {
        if (carAct == '=') {
            lexema.append(carAct);
            sigCar();

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                agregarToken(TokenType.EQ);
            } else agregarToken(TokenType.ASSIGN);

            scanned.append(lexema.toString()).append("\n");
            return true;
        }

        if (carAct == '!') {
            lexema.append(carAct);
            sigCar();

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                agregarToken(TokenType.NE);
            } else agregarToken(TokenType.NOT);

            return false;
        }

        if (carAct == '<') {
            lexema.append(carAct);
            sigCar();
            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                agregarToken(TokenType.LE);
            } else agregarToken(TokenType.LT);
            return true;
        }

        if (carAct == '>') {
            lexema.append(carAct);
            sigCar();
            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                agregarToken(TokenType.GE);
            } else agregarToken(TokenType.GT);
            return true;
        }

        if (carAct == '+') {
            lexema.append(carAct);
            sigCar();
                if (iCar < chars.length && chars[iCar] == '+') {
                    lexema.append('+');
                    sigCar();
                    agregarToken(TokenType.INC);   // ++
                } else if (iCar < chars.length && chars[iCar] == '=') {
                    lexema.append('=');
                    sigCar();
                    agregarToken(TokenType.PLUS_ASSIGN); // +=
                } else agregarToken(TokenType.PLUS); // +
            return true;
        }

        if (carAct == '-') {
            lexema.append(carAct);
            sigCar();
                if (iCar < chars.length && chars[iCar] == '-') {
                    lexema.append('-');
                    sigCar();
                    agregarToken(TokenType.DEC);
                } else if (iCar < chars.length && chars[iCar] == '=') {
                    lexema.append('=');
                    sigCar();
                    agregarToken(TokenType.MINUS_ASSIGN);
                } else agregarToken(TokenType.MINUS);

            return true;
        }

        if (carAct == '*') {
            lexema.append(carAct);
            sigCar();

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                agregarToken(TokenType.MUL_ASSIGN);
            } else if (iCar < chars.length && chars[iCar] == '/') {
                lexema.append('/');
                sigCar();
                agregarToken(TokenType.RBLOCK_COMMENT);
            } else agregarToken(TokenType.ASTERISK);
            return true;
        }

        if (carAct == '%') {
            lexema.append(carAct);
            sigCar();
            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                sigCar();
                agregarToken(TokenType.MOD_ASSIGN); // %=
            } else agregarToken(TokenType.MOD); // %
            return true;
        }

        if (carAct == '#') {
            lexema.append(carAct);
            sigCar();
            agregarToken( TokenType.HASH );
            return true;
        }

        if (carAct == '&') {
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