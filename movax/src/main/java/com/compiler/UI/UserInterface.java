package com.compiler.UI;

import com.compiler.Engine.compiler.escaner.Escaner;
import com.compiler.Engine.compiler.escaner.Token;
import com.compiler.Engine.compiler.parser.Parser;
import com.compiler.Engine.compiler.parser.exceptions.ParserException;

public class UserInterface {

    public static void main(String[] args) {
        Escaner esc = new Escaner("""
                            
            void bubbleSort(int nums[], int length);
            void quickSort(int nums[], int inicio, int fin);

            int main(){
                int Arr1[] = {2,1,3,0,5,4,9,3};
                int length = sizeof(Arr1) / sizeof(Arr1[0]);

                if(a > b)
                    printf("AAA");

                printf("\nBUBBLESORT\n\n");
                
                for (int i = 0; i < length; i++) 
                    printf("Elemento desordenado: %d: %d\n", i, Arr1[i]);

                bubbleSort(Arr1, length);

                for (int i = 0; i < length; i++) {
                    printf("Elemento ordenado: %d: %d\n", i, Arr1[i]);
                    printf("Hello World");
                }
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
