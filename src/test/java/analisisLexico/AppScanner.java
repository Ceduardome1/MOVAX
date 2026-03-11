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
        String code = "int main() {\n" +
                "    int a = -5*-5;\n" +
                "    int b = 10;\n" +
                "    int sum = a + b;\n" +
                "    return sum;\n" +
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
        System.out.println("Tokens:");
        System.out.println(tokens.toString().replace(",","\n\n"));

        Parser prsr = new Parser(tokens);

        
        prsr.parse();
        
        System.out.println(prsr.getArbolSintactico().imprimirArbol())
        ;

        
    }

}