package analisisLexico;

import com.compiler.engine.models.Parser;
import com.compiler.engine.models.Scanner;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.models.exceptions.ParserException;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.tokensLexicos.Token;

import java.util.LinkedList;
import java.util.List;

public class AppScanner {

    public static void main(String[] args) {
        String code = """
                            
            void bubbleSort(int nums[], int length);
            void quickSort(int nums[], int inicio, int fin);

            int main(){
                int Arr1[] = {2,1,3,0,5,4,9,3};
                int length = sizeof(Arr1) / sizeof(Arr1[0]);

                printf("\nBUBBLESORT\n\n");
                
                for (int i = 0; i < length; i++) 
                    printf("Elemento desordenado: %d: %d\n", i, Arr1[i]);

                bubbleSort(Arr1, length);

                for (int i = 0; i < length; i++) 
                    printf("Elemento ordenado: %d: %d\n", i, Arr1[i]);
                    
                int Arr2[] = {2,1,3,0,5,4,9,3};

                printf("\nQUICKSORT\n\n");
                
                for (int i = 0; i < length; i++) 
                    printf("Elemento desordenado: %d: %d\n", i, Arr2[i]);

                quickSort(Arr2, 0, length - 1);

                for (int i = 0; i < length; i++) 
                    printf("Elemento ordenado: %d: %d\n", i, Arr2[i]);
                
                
                return 0;
            }

            void bubbleSort(int nums[], int length){    
                
                for (int i = 0; i < length-1; i++)
                for (int j = 0; j < length-1; j++) {
                    if (nums[j] > nums[j+1]) {
                        int temp = nums[j];
                        nums[j] = nums[j+1];
                        nums[j+1] = temp;
                    }
                } 

            }
            """;

        ProgramService programService = new ProgramService();
        Scanner scanner = new Scanner( programService );
        List<Token> tokens = programService.getTokens();
            try{
                scanner.scan(code);
            } catch ( CompilException cE) {
                System.out.println("Errores:");
                System.out.println( cE );
            }
        System.out.println("Tokens:");
        System.out.println(tokens.toString().replace(",","\n\n"));

        //Parser prsr = new Parser( tokens );

        
       // prsr.parse();
        
      //  System.out.println(prsr.getArbolSintactico().imprimirArbol())
        ;

        
    }

}