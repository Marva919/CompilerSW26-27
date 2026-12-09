package c;

import c.Expr.CExpr;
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
          throw new RuntimeException("syntax error at " + line + ":" + charPositionInLine + ": " + msg);
        }
      };

  public CExpr parse(String source) {
    var lexer = new CExprLexer(CharStreams.fromString(source));
    lexer.removeErrorListeners();
    lexer.addErrorListener(THROWING);

    var parser = new CExprParser(new CommonTokenStream(lexer));
    parser.removeErrorListeners();
    parser.addErrorListener(THROWING);

    return new CAstBuilder().visit(parser.cexpr());
  }
}
