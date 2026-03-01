package com.compiler.UI;

import com.compiler.Engine.compiler.escaner.Escaner;
import com.compiler.Engine.compiler.escaner.Token;
import com.compiler.Engine.compiler.parser.Parser;
import com.compiler.Engine.compiler.parser.exceptions.ParserException;

public class UserInterface {

    public static void main(String[] args) {
        Escaner esc = new Escaner("""
                
                int sumaArreglo(int arr[], int size);
                void llenarArreglo(int arr[], int size);
                void imprimirArreglo(int arr[], int size);
                int buscarMayor(int arr[], int size);

                int main() {

                    int numeros[SIZE];
                    int suma;
                    int mayor;
                    *p = &x + 5;
                    
                    llenarArreglo(numeros, SIZE);

                    printf("Contenido del arreglo:\n");
                    imprimirArreglo(numeros, SIZE);

                    suma = sumaArreglo(numeros, SIZE);
                    printf("Suma total: %d\n", suma);

                    mayor = buscarMayor(numeros, SIZE);

                    if (mayor > 50) {
                        printf("El mayor es grande: %d\n", mayor);
                        int r;
                    } else {
                        printf("El mayor es pequeno: %d\n", mayor);
                    }

                    return 0;
                }

                void llenarArreglo(int arr[], int size) {
                    int i;

                    for (i = 0; i < size; i++) {
                        arr[i] = (i + 1) * 10;
                    }
                }

                void imprimirArreglo(int arr[], int size) {
                    int i;

                    for (i = 0; i < size; i++) {
                        printf("arr[%d] = %d\n", i, arr[i]);
                    }
                }

                int sumaArreglo(int arr[], int size) {
                    int i;
                    int suma = 0;

                    for (i = 0; i < size; i++) {
                        suma = suma + arr[i];
                    }

                    return suma;
                }

                int buscarMayor(int arr[], int size) {
                    int i;
                    int mayor = arr[0];

                    for (i = 1; i < size; i++) {
                        if (arr[i] > mayor) {
                            mayor = arr[i];
                        }
                    }

                    return mayor;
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
