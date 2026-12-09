package c;

import c.Expr.CExpr;
import c.Stmt.CStmt;
import java.util.List;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

/** Pipeline-Teil: Text -> ANTLR-Lexer -> ANTLR-Parser -> Parse-Tree -> AST-Builder -> AST. */
public class CAntlrParser {

  /**
   * ANTLR meldet Syntaxfehler standardmaessig nur auf stderr und versucht weiterzuparsen. Damit
   * sich beide Parser-Varianten gleich verhalten, werfen wir stattdessen eine Exception.
   */
  private static final BaseErrorListener THROWING =
      new BaseErrorListener() {
        @Override
        public void syntaxError(
            Recognizer<?, ?> recognizer,
            Object offendingSymbol,
            int line,
            int charPositionInLine,
            String msg,
            RecognitionException e) {
          throw new RuntimeException(
              "syntax error at " + line + ":" + charPositionInLine + ": " + msg);
        }
      };

  private static MiniCParser parser(String source) {
    var lexer = new MiniCLexer(CharStreams.fromString(source));
    lexer.removeErrorListeners();
    lexer.addErrorListener(THROWING);

    var parser = new MiniCParser(new CommonTokenStream(lexer));
    parser.removeErrorListeners();
    parser.addErrorListener(THROWING);
    return parser;
  }

  /** C-Expr: genau ein Ausdruck. */
  public CExpr parse(String source) {
    return (CExpr) new CAstBuilder().visit(parser(source).cexpr());
  }

  /** C-Var: Folge von Statements. */
  public List<CStmt> parseProgram(String source) {
    return new CVarAstBuilder().build(parser(source).program());
  }

  /** C-If: Folge von Statements inkl. bool, Vergleichen, if/while/for. */
  public List<CStmt> parseCif(String source) {
    return new CIfAstBuilder().build(parser(source).program());
  }
}
