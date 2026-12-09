package c;

import c.Expr.*;

/**
 * Baut aus dem ANTLR-Parse-Tree (Grammatik CExpr.g4) einen AST entsprechend der abstrakten Syntax.
 *
 * <p>Generischer Typ: {@code CExpr} – jede visit-Methode liefert einen AST-Knoten zurueck.
 *
 * <p>Nicht ueberschrieben werden {@code visitTermExpr}, {@code visitUnaryExpr} und {@code
 * visitAtomExpr}: Diese Alternativen haben genau ein Kind, und die Default-Implementierung {@code
 * visitChildren} liefert dann genau das Ergebnis dieses Kindes durch. Ueberschrieben werden muss
 * dagegen {@code visitParenExpr}: Hier ist das letzte Kind das Terminal ')' und der Default wuerde
 * {@code null} liefern.
 */
public class CAstBuilder extends CExprBaseVisitor<CExpr> {

  @Override
  public CExpr visitCexpr(CExprParser.CexprContext ctx) {
    return visit(ctx.expr());
  }

  @Override
  public CExpr visitAddExpr(CExprParser.AddExprContext ctx) {
    return new CAddExpr(visit(ctx.expr()), visit(ctx.term()));
  }

  @Override
  public CExpr visitSubExpr(CExprParser.SubExprContext ctx) {
    return new CSubExpr(visit(ctx.expr()), visit(ctx.term()));
  }

  @Override
  public CExpr visitMulExpr(CExprParser.MulExprContext ctx) {
    return new CMulExpr(visit(ctx.term()), visit(ctx.unary()));
  }

  @Override
  public CExpr visitDivExpr(CExprParser.DivExprContext ctx) {
    return new CDivExpr(visit(ctx.term()), visit(ctx.unary()));
  }

  @Override
  public CExpr visitNegExpr(CExprParser.NegExprContext ctx) {
    return new CUniSubExpr(visit(ctx.unary()));
  }

  @Override
  public CExpr visitParenExpr(CExprParser.ParenExprContext ctx) {
    return visit(ctx.expr());
  }

  @Override
  public CExpr visitIntExpr(CExprParser.IntExprContext ctx) {
    String lexeme = ctx.INT().getText();
    try {
      return new CIntLiteral(Integer.parseInt(lexeme));
    } catch (NumberFormatException e) {
      throw new RuntimeException("integer literal out of range: " + lexeme);
    }
  }
}
