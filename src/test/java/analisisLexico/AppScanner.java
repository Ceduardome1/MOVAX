package analisisLexico;

import com.compiler.engine.models.Scanner;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.tokensLexicos.Token;

import java.util.List;

public class AppScanner {

    private static String code = """
            /**/
            void bubbleSort(int nums[], int length);
            void quickSort(int nums[], int inicio, int fin);

            int main(){
                int X = 2;
                X = sum(3);
                for(int i = 0; i<10; i++){
                    printf("hello world");
                    int r = 23;
                    
                }
                
                return 0;
            }

            int sum(int a, int b){
                return a + b;
            }

            void foo(){
                return;
            }

            """;

    public static ProgramService scan( String code ) throws CompilException {
        ProgramService programService = new ProgramService();
        Scanner scanner = new Scanner( programService );
        scanner.scan( code );
        return programService;
    }

    public static void main(String[] args) {
        List<Token> tokens=null;
            try{
                tokens = scan(code).getTokens();
            } catch ( CompilException cE) {
                System.out.println("Errores:");
                System.out.println( cE );
            }
        System.out.println("Tokens:");
        System.out.println(tokens.toString().replace(",","\n\n"));
    }

}
