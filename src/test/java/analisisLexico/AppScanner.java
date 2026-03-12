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

        String code = "int main() {\n" +
                "    int a = -005*-5;\n" +
                "    int b = 0x10;\n" +
                "    int sum = a + b;\n" +
                "    return 0;\n" +
                "}";

        ProgramService programService = new ProgramService();
        Scanner scanner = new Scanner( programService );
        List<Token> tokens = programService.getTokens();
            try{
                scanner.scan(code);
            } catch ( CompilException cE) {
                System.out.println("Errores:");
                System.out.println( cE );
            }
            finally {
                System.out.println("Tokens:");
                System.out.println(tokens.toString().replace(",","\n\n"));
            }

        Parser prsr = new Parser( tokens , programService);
        prsr.parse();
        //System.out.println(prsr.getArbolSintactico().imprimirArbol());

        

        SemanticAnalizer sa = new SemanticAnalizer(programService);
        sa.analyze(prsr.getArbolSintactico());

        
    }

}
