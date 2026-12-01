package lispy_antlr4;

import lispy_antlr4.Value.Value;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.util.Scanner;

public class Main {

    static Value run(String source) {
        var input = CharStreams.fromString(source);
        var lexer = new LispyLexer(input);
        var tokens = new CommonTokenStream(lexer);

        var parser = new LispyParser(tokens);
        var tree = parser.lexpr();

        return (Value) new LispyAstBuilderLexpr().visit(tree);
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            System.out.println(run(String.join(" ", args)));
            return;
        }
        Scanner in = new Scanner(System.in);
        System.out.print("lint> ");
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isBlank()) break;
            try {
                System.out.println(run(line));
            } catch (RuntimeException e) {
                System.out.println("error: " + e.getMessage());
            }
            System.out.print("lint> ");
        }
    }
}

