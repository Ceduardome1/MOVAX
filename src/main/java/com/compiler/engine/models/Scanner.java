package com.compiler.engine.models;

import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.models.exceptions.CompilExceptionType;
import com.compiler.engine.services.AutomataService;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.tokensLexicos.Token;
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

    private final AutomataService automataService;
    private final ProgramService programa;
    private StringBuilder lexema, scanned;
    private char carAct;
    private char[] chars;
    private int iCar = 0;

    public Scanner(AutomataService automataService, ProgramService programa) {
        this.automataService = automataService;
        this.programa = programa;
    }

    //RUTINAS:
    private void inicializar(String codigoFuente) {
        iCar = 0;
        lexema = new StringBuilder();
        scanned = new StringBuilder();
        chars = codigoFuente.toCharArray();
        programa.reset();
        programa.setException(
                new CompilException(CompilExceptionType.LEXICO)
        );
    }

    private void agregarToken(TokenType tipo) {
        agregarToken(new Token(tipo, lexema.toString()));
    }

    private void agregarToken(Token token) {
        programa.addToken(token);
        lexema.setLength(0);
    }

    private void agregarError(String msg, TokenType tokenType) {
        agregarError(new Token(tokenType, lexema.toString()), msg);
    }

    private void agregarError(Token token, String msg) {
        programa.agregarError(token, msg);
        agregarToken(token);
    }

    private void agregarSimbolo(TokenType tipo, DataType dataType) {
        agregarToken(new Simbol(
                new Token(tipo, lexema.toString()), dataType)
        );
    }

    private void agregarValor(TokenType tipo, DataType dataType, FormatType formatType) {
        agregarToken(new TokenValor(
                        new Token(tipo, lexema.toString())
                        , dataType, formatType
                )
        );
    }

    private boolean hayMas() {
        return iCar + 1 < chars.length;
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
                agregarError(new Token(TokenType.UNKNOWN, "\\" + c), "Escape inválido: \\" + c);
                return c; // recuperación
        }
    }

    //PRINCIPAL:
    public void scan( String codigoFuente) throws CompilException {

        inicializar(codigoFuente);

        while (iCar < chars.length) {

            carAct = chars[iCar];

            if (esSaltoLinea() || esPalabra() || esNumero()
                    || esOperador() || esComentario()
                    || esPuntuacion() || esCadena())
                continue;

            if (iCar == chars.length)
                agregarToken(new Token(TokenType.EOF, ""));
            else
                agregarError(new Token(TokenType.UNKNOWN, String.valueOf(carAct)), "Token Desconocido");
            break;
        }

        programa.lanzarErrores();
    }


    //REGEX:
    private boolean esCadena() {
        if (carAct != '"') return false;
        iCar++; // saltar "

        while (iCar < chars.length && chars[iCar] != '"') {

            if (chars[iCar] == '\\') {

                if (iCar + 1 >= chars.length) {
                    agregarError("Escape incompleto", TokenType.STRING);
                    break;
                }

                char escapado = traducirEscape(chars[iCar + 1]);
                lexema.append(escapado);
                iCar += 2;

            } else {
                lexema.append(chars[iCar]);
                iCar++;
            }
        }

        if (iCar < chars.length && chars[iCar] == '"') {
            iCar++; // cerrar "
            agregarToken(TokenType.STRING);
        } else
            agregarError("Cadena no cerrada", TokenType.STRING);

        return true;
    }

    private boolean esPuntuacion() {

        if (carAct == '(') {
            agregarToken(new Token(TokenType.LPAREN, "("));
            iCar++;
            return true;
        }

        if (carAct == ')') {
            agregarToken(new Token(TokenType.RPAREN, ")"));
            iCar++;
            return true;
        }

        if (carAct == '{') {
            agregarToken(new Token(TokenType.LBRACE, "{"));
            iCar++;
            return true;
        }

        if (carAct == '}') {
            agregarToken(new Token(TokenType.RBRACE, "}"));
            iCar++;
            return true;
        }

        if (carAct == '[') {
            agregarToken(new Token(TokenType.LBRACKET, "["));
            iCar++;
            return true;
        }

        if (carAct == ']') {
            agregarToken(new Token(TokenType.RBRACKET, "]"));
            iCar++;
            return true;
        }
        if (carAct == ';') {
            agregarToken(new Token(TokenType.SEMICOLON, ";"));
            iCar++;
            return true;
        }
        if (carAct == ',') {
            agregarToken(new Token(TokenType.COMMA, ","));
            iCar++;
            return true;
        }

        return false;
    }

    private boolean esComentario() {
        if (carAct == '/') {
            lexema.append(carAct);
            iCar++;

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                agregarToken(TokenType.DIV_ASSIGN); // /=
                iCar++;
            } else if (iCar < chars.length && chars[iCar] == '/') {
                lexema.append('/');
                agregarToken(TokenType.LINE_COMMENT); // //
                iCar++;
            } else if (iCar < chars.length && chars[iCar] == '*') {
                lexema.append('*');
                agregarToken(TokenType.LBLOCK_COMMENT); // /*
                iCar++;
            } else {
                agregarToken(TokenType.DIV); // /
            }

            return true;
        }

        return false;
    }

    private boolean esSaltoLinea() {
        if (Character.isWhitespace(carAct)) {
            if (carAct == '\n' || carAct == '\r') {
                programa.sigLinea();
            }
            iCar++;
            return true;
        }
        return false;
    }

    private boolean esPalabra() {

        if (!(Character.isLetter(carAct) || carAct == '_'))
            return false;

        while (iCar < chars.length && (Character.isLetter(chars[iCar]) || Character.isDigit(chars[iCar]) || chars[iCar] == '_')) {
            lexema.append(chars[iCar]);
            iCar++;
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
            iCar++;  // Saltar el punto
            // Consumir la extensión (ej: 'h' en stdio.h)
            while (iCar < chars.length &&
                    (Character.isLetter(chars[iCar]) || Character.isDigit(chars[iCar]))) {
                lexema.append(chars[iCar]);
                iCar++;
            }

            agregarToken(TokenType.LIB_ID);
        } else
            agregarToken(TokenType.IDENTIFIER);

        return true;
    }

    private boolean esNumero() {
//numeros binarios y hexadecimales
        if (chars[iCar] == '0' && hayMas()) {

            lexema.append('0');

            if (chars[iCar + 1] == 'b' || chars[iCar + 1] == 'B') {
                lexema.append(chars[iCar + 1]);
                iCar += 2;

                while (iCar < chars.length && (chars[iCar] == '0' || chars[iCar] == '1')) {
                    lexema.append(chars[iCar]);
                    iCar++;
                }

                if (lexema.length() <= 2)
                    agregarError("Numero binario inválido", TokenType.NUMBER);
                else agregarValor(TokenType.NUMBER, DataType.ENTERO, FormatType.BINARIO);

                return true;
            }

            if (chars[iCar + 1] == 'x' || chars[iCar + 1] == 'X') {
                lexema.append(chars[iCar + 1]);
                iCar += 2;

                while (iCar < chars.length &&
                        (Character.isDigit(chars[iCar]) ||
                                (chars[iCar] >= 'a' && chars[iCar] <= 'f') ||
                                (chars[iCar] >= 'A' && chars[iCar] <= 'F'))) {
                    lexema.append(chars[iCar]);
                    iCar++;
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
            iCar++;

            while (iCar < chars.length && chars[iCar] >= '0' && chars[iCar] <= '7') {
                lexema.append(chars[iCar]);
                iCar++;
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
                        iCar++;
                        lexema.append(chars[iCar]);
                    }
                } else {
                    break;
                }
                iCar++;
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
            iCar++;

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                iCar++;
                agregarToken(TokenType.EQ);
            } else agregarToken(TokenType.ASSIGN);

            scanned.append(lexema.toString()).append("\n");
            return true;
        }

        if (carAct == '!') {
            lexema.append(carAct);
            iCar++;

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                iCar++;
                agregarToken(TokenType.NE);
            } else agregarToken(TokenType.NOT);

            return false;
        }

        if (carAct == '<') {
            lexema.append(carAct);
            iCar++;
            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                agregarToken(TokenType.LE);
                iCar++;
            } else agregarToken(TokenType.LT);
            return true;
        }

        if (carAct == '>') {
            lexema.append(carAct);
            iCar++;
            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                agregarToken(TokenType.GE);
                iCar++;
            } else agregarToken(TokenType.GT);
            return true;
        }

        if (carAct == '+') {
            lexema.append(carAct);
            iCar++;
                if (iCar < chars.length && chars[iCar] == '+') {
                    lexema.append('+');
                    agregarToken(TokenType.INC);   // ++
                    iCar++;
                } else if (iCar < chars.length && chars[iCar] == '=') {
                    lexema.append('=');
                    agregarToken(TokenType.PLUS_ASSIGN); // +=
                    iCar++;
                } else agregarToken(TokenType.PLUS); // +
            return true;
        }

        if (carAct == '-') {
            lexema.append(carAct);
            iCar++;
                if (iCar < chars.length && chars[iCar] == '-') {
                    lexema.append('-');
                    agregarToken(TokenType.DEC);
                    iCar++;
                } else if (iCar < chars.length && chars[iCar] == '=') {
                    lexema.append('=');
                    agregarToken(TokenType.MINUS_ASSIGN);
                    iCar++;
                } else agregarToken(TokenType.MINUS);

            return true;
        }

        if (carAct == '*') {
            lexema.append(carAct);
            iCar++;

            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                agregarToken(TokenType.MUL_ASSIGN);
                iCar++;
            } else if (iCar < chars.length && chars[iCar] == '/') {
                lexema.append('/');
                agregarToken(TokenType.RBLOCK_COMMENT);
                iCar++;
            } else agregarToken(TokenType.ASTERISK);
            return true;
        }

        if (carAct == '%') {
            lexema.append(carAct);
            iCar++;
            if (iCar < chars.length && chars[iCar] == '=') {
                lexema.append('=');
                agregarToken(TokenType.MOD_ASSIGN); // %=
                iCar++;
            } else agregarToken(TokenType.MOD); // %
            return true;
        }

        if (carAct == '#') {
            agregarToken(new Token(TokenType.HASH, "#"));
            iCar++;
            return true;
        }

        if (carAct == '&') {
            agregarToken(new Token(TokenType.AMPERSAND, "&"));
            iCar++;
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