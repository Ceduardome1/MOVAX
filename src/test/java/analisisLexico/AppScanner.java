package analisisLexico;

import com.compiler.engine.models.Scanner;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.tokensLexicos.Token;

import java.util.List;

public class AppScanner {

    public static ProgramService scan( String code ) throws CompilException {
        ProgramService programService = new ProgramService();
        Scanner scanner = new Scanner( programService );
        scanner.scan( code );
        return programService;
    }

    public static void main(String[] args) {
        
        String code = "int main() {\n" +
                "    int a = -005*-5;\n" +
                "    int b = 0x10;\n" +
                "    int sum = a + b;\n" +
                "    return 0;\n" +
                "}";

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
