package c;

import c.Expr.*;
import org.antlr.v4.runtime.tree.ParseTree;

/**
 * C-Expr: Baut aus dem ANTLR-Parse-Tree (Grammatik MiniC.g4, Einstieg {@code cexpr}) einen AST.
 *
 * <p>Generischer Typ: {@code CNode} – gemeinsamer Obertyp von {@code CExpr} und (ab C-Var) {@code
 * CStmt}. Damit kann {@link CVarAstBuilder} von dieser Klasse erben und zusaetzlich Statements
 * liefern. Fuer Ausdruecke nutzen wir den Helfer {@link #expr(ParseTree)}.
 *
 * <p>Nicht ueberschrieben werden {@code visitTermExpr}, {@code visitUnaryExpr} und {@code
 * visitAtomExpr}: Diese Alternativen haben genau ein Kind, und die Default-Implementierung {@code
 * visitChildren} liefert dann genau das Ergebnis dieses Kindes durch. Ueberschrieben werden muss
 * dagegen {@code visitParenExpr}: Hier ist das letzte Kind das Terminal ')' und der Default wuerde
 * {@code null} liefern.
 */
public class CAstBuilder extends MiniCBaseVisitor<CNode> {

  /** Besucht einen Teilbaum, der einen Ausdruck darstellt. */
  protected CExpr expr(ParseTree tree) {
    if (visit(tree) instanceof CExpr e) return e;
    throw new RuntimeException("expression expected: " + tree.getText());
  }

  @Override
  public CNode visitCexpr(MiniCParser.CexprContext ctx) {
    return expr(ctx.expr());
  }

  @Override
  public CNode visitAddExpr(MiniCParser.AddExprContext ctx) {
    return new CAddExpr(expr(ctx.expr()), expr(ctx.term()));
  }

  @Override
  public CNode visitSubExpr(MiniCParser.SubExprContext ctx) {
    return new CSubExpr(expr(ctx.expr()), expr(ctx.term()));
  }

  @Override
  public CNode visitMulExpr(MiniCParser.MulExprContext ctx) {
    return new CMulExpr(expr(ctx.term()), expr(ctx.unary()));
  }

  @Override
  public CNode visitDivExpr(MiniCParser.DivExprContext ctx) {
    return new CDivExpr(expr(ctx.term()), expr(ctx.unary()));
  }

  @Override
  public CNode visitNegExpr(MiniCParser.NegExprContext ctx) {
    return new CUniSubExpr(expr(ctx.unary()));
  }

  @Override
  public CNode visitParenExpr(MiniCParser.ParenExprContext ctx) {
    return expr(ctx.expr());
  }

  @Override
  public CNode visitIntExpr(MiniCParser.IntExprContext ctx) {
    String lexeme = ctx.INT().getText();
    try {
      return new CIntLiteral(Integer.parseInt(lexeme));
    } catch (NumberFormatException e) {
      throw new RuntimeException("integer literal out of range: " + lexeme);
    }
  }

  /** Variablen gibt es in C-Expr noch nicht; erst {@link CVarAstBuilder} erlaubt sie. */
  @Override
  public CNode visitVarExpr(MiniCParser.VarExprContext ctx) {
    throw new RuntimeException("variables are not supported in C-Expr: " + ctx.getText());
  }
}
