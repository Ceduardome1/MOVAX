package analisisLexico;

import com.compiler.engine.models.Parser;
import com.compiler.engine.models.SemanticAnalizer;
import com.compiler.engine.models.exceptions.CompilError;
import com.compiler.engine.models.exceptions.CompilException;
import com.compiler.engine.services.ProgramService;
import com.interaction.graficable.AST;
import com.compiler.models.tokensLexicos.Token;

import java.util.List;

public class AppSemantico {

    private static final String separador = "*************************************************************";
    private static final String code = """
            void foo() {
                return;
            }   

            int main() {
                int x = (5 + 3) * (2 - 1);    
                if(x) {
                    printf("hello");
                }
            }

            """;

    public static ProgramService analize( String code ) throws CompilError, CompilException {
        ProgramService programa = AppParser.parse( code );
        SemanticAnalizer semantics = new SemanticAnalizer(programa);
        semantics.analyze();
        return programa;
    }

    public static void main(String[] args) {

         ProgramService programService = null;
         List<Token> tokens=null;
            try{

                programService = analize( code );

                tokens =  programService.getTokens();
                System.out.println("Tokens: \n" + tokens);
                System.out.println(separador);
                programService.lanzarErrores();

                Parser parser = new Parser( programService );
                parser.parse();
                String arbol = programService.getPrograma().getParseTree().imprimirArbol();
                System.out.println(arbol);
                System.out.println(separador);

                AST ast = programService.getAst();
                System.out.println(ast.getRoot().imprimirArbol());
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
