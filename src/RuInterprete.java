import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

public class RuInterprete {
    public static String ejecutar(String codigo) throws Exception {
        StringBuilder salidaAcumulada = new StringBuilder();

        // Lexer y parser de ANTLR
        CharStream input = CharStreams.fromString(codigo);
        RuLexer lexer = new RuLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        RuParser parser = new RuParser(tokens);

        ParseTree tree = parser.programa();

        MyVisitor visitor = new MyVisitor(texto -> salidaAcumulada.append(texto));

        visitor.visit(tree);

        if (salidaAcumulada.length() == 0) {
            return "Ejecución completada sin errores.";
        }

        return salidaAcumulada.toString();
    }
}
