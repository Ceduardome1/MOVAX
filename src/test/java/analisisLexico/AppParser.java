package analisisLexico;

import com.compiler.engine.models.Parser;
import com.compiler.engine.models.exceptions.CompilError;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.services.ProgramService;
import com.compiler.models.tokensLexicos.Token;

import java.util.List;

public class AppParser {

    public static void main(String[] args) {
        ProgramService programService = null;
         List<Token> tokens=null;
            try{
                programService = AppScanner.scan();
                tokens =  programService.getTokens();
    //System.out.println("Tokens:");
    //System.out.println(tokens.toString().replace(",","\n\n"));

                Parser parser = new Parser( programService );
                parser.parse();
                String arbol = programService.getPrograma().getParseTree().imprimirArbol();
                System.out.println(arbol);

            } catch ( CompilException cE) {
                System.out.println("Errores:");
                System.out.println( cE );
            }
            catch ( CompilError cE) {
                System.out.println("Errores:");
                System.out.println(cE);
            }

    }

}
