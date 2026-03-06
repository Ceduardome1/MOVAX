package com.compiler.UI;

import com.compiler.Engine.compiler.escaner.Escaner;
import com.compiler.Engine.compiler.escaner.Token;
import com.compiler.Engine.compiler.parser.Parser;
import com.compiler.Engine.compiler.parser.exceptions.ParserException;

public class UserInterface {

    public static void main(String[] args) {
        Escaner esc = new Escaner("""
                                        
            int main(){
                
                int x = 12 + -(+3 * (-2 / -getSuma(x, *t)+1 )/y);

                int ***x = &x;

                print("X vale: %d", x);
                
                return 0;
            }

                """);
            esc.Scan();

            for (Token token : esc.Tokens) {
                System.out.println(token.getTokenType() + "         " + token.getLexema());
            }
            Parser prsr = new Parser(esc.Tokens);
            try {
                prsr.parse();
            } catch (ParserException e) {
                e.printStackTrace();
            }

            System.out.println("Arbol sintactico: \n");
            System.out.println(prsr.getArbolSintactico().imprimirArbol());
        
    }
}
