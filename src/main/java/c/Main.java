package c;

import java.util.List;
import java.util.Scanner; 

import c.Expr.CExpr;
import c.Sema.NameResolverCif;
import c.Sema.NameResolverCvar;
import c.Sema.SemaInfo;
import c.Sema.TypeCheckerCif;
import c.Stmt.CStmt;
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

  /** C-Var: Text -> ANTLR -> AST -> Nameresolver (Sidetable) -> Interpreter -> Value */
  static CValue runCvar(String source) {
    List<CStmt> program = new CAntlrParser().parseProgram(source);
    SemaInfo sema = new NameResolverCvar().resolve(program);
    return new InterpreterCvar().eval(program, sema);
  }

  /** C-If: Text -> ANTLR -> AST -> Nameresolver -> Typechecker -> Interpreter -> Value */
  static CValue runCif(String source) {
    List<CStmt> program = new CAntlrParser().parseCif(source);
    SemaInfo sema = new NameResolverCif().resolve(program);
    new TypeCheckerCif().check(program, sema);
    return new InterpreterCif().eval(program, sema);
  }

  public static void main(String[] args) {
    if (args.length > 0) {
      System.out.println(runCif(String.join(" ", args)));
      return;
    }
    Scanner in = new Scanner(System.in);
    System.out.print("C> ");
    while (in.hasNextLine()) {
      String line = in.nextLine();
      if (line.isBlank()) break;
      try {
        System.out.println(runCif(line));
      } catch (RuntimeException e) {
        System.out.println("error: " + e.getMessage());
      }
      System.out.print("C> ");
    }
  }
}
