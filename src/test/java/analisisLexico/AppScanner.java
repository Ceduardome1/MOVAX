package analisisLexico;

import com.compiler.engine.models.Parser;
import com.compiler.engine.models.Scanner;
import com.compiler.engine.models.SemanticAnalizer;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.tokensLexicos.Token;

import java.util.List;

public class AppScanner {

    public static void main(String[] args) {
        String code = """
            int sum(int a, int b);
            void foo();               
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

        Parser prsr = new Parser( tokens , programService);
        prsr.parse();
        //System.out.println(prsr.getArbolSintactico().imprimirArbol());

        

        SemanticAnalizer sa = new SemanticAnalizer(programService);
        sa.analyze(prsr.getArbolSintactico());

        
    }

}
