package c;

import java.util.List;
import java.util.Scanner; 

import c.Expr.CExpr;
import c.Value.CValue;

/** Pipeline: Text -> Lexer -> Token -> Parser -> AST -> Interpreter -> Value */
public class Main {

  static CValue run(String source) {
    List<CToken> tokens = new CLexerLint().scan(source);
    CExpr ast = new CParserLint().parse(tokens);
    return new CInterpreterLexpr().eval(ast);
  }

  /** Gleiche Pipeline, aber mit ANTLR-Lexer/-Parser und AST-Builder statt RD-Parser. */
  static CValue runAntlr(String source) {
    CExpr ast = new CAntlrParser().parse(source);
    return new CInterpreterLexpr().eval(ast);
  }

  public static void main(String[] args) {
    if (args.length > 0) {
      System.out.println(run(String.join(" ", args)));
      return;
    }
    Scanner in = new Scanner(System.in);
    System.out.print("C> ");
    while (in.hasNextLine()) {
      String line = in.nextLine();
      if (line.isBlank()) break;
      try {
        System.out.println(run(line));
      } catch (RuntimeException e) {
        System.out.println("error: " + e.getMessage());
      }
      System.out.print("C> ");
    }
  }
}
