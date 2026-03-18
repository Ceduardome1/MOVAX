package analisisLexico;

import com.compiler.engine.models.Parser;
import com.compiler.engine.models.SemanticAnalizer;
import com.compiler.engine.models.exceptions.CompilError;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.services.ProgramService;
import com.compiler.engine.services.SemanticsService;
import com.compiler.models.AST;
import com.compiler.models.tokensLexicos.Token;

import java.util.List;

public class AppSemantico {

    private static final String separador = "*************************************************************";
    private static final String code = """
            /**/
           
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

    public static ProgramService analize() throws CompilError, CompilException {
        ProgramService programa = AppParser.parse( code );
        SemanticAnalizer semantics = new SemanticAnalizer(programa);
        semantics.analyze();
        return programa;
    }

    public static void main(String[] args) {

         ProgramService programService = null;
         List<Token> tokens=null;
            try{

                programService = analize();

                tokens =  programService.getTokens();
                System.out.println("Tokens: \n" + tokens);
                System.out.println(separador);
                programService.lanzarErrores();

                Parser parser = new Parser( programService );
                parser.parse();
                String arbol = programService.getPrograma().getParseTree().imprimirArbol();
                System.out.println(arbol);
                System.out.println(separador);

                AST  ast = programService.getAst();
                System.out.println(ast);
                System.out.println(separador);

            } catch ( CompilException cE) {
                System.out.println("Errores Recuperables:");
                System.out.println( cE );
            }
            catch ( CompilError cE) {
                System.out.println("Errores Criticos:");
                System.out.println(cE);
            }

    }

}
