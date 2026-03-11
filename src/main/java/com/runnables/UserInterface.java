/*package com.runnables;

import com.compiler.engine.models.Scanner;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.engine.models.Parser;
import com.compiler.engine.models.exceptions.ParserException;
public class UserInterface {

    public static void main(String[] args) {
        Scanner esc = new Scanner("""
                                        
            int main(){
                
                int x = 12 + -(+3 * (-2 / -getSuma(x, *t)+1 )/y);

                int ***x = &x;

                print("X vale: %d", x);
                
                return 0;
            }

                """);
            esc.Scan();

            for (Token token : esc.tokens) {
                System.out.println(token.getTokenType() + "         " + token.getLexema());
            }
            Parser prsr = new Parser(esc.tokens);
            try {
                prsr.parse();
            } catch (ParserException e) {
                e.printStackTrace();
            }

            System.out.println("Arbol sintactico: \n");
            System.out.println(prsr.getArbolSintactico().imprimirArbol());
        
    }
}
*/