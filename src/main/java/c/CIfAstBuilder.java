package c;

import c.Expr.*;
import c.Stmt.*;
import java.util.List;
import java.util.Optional;

/**
 * C-If: erweitert den C-Var-AST-Builder um {@code bool}, Vergleiche, {@code if}/{@code else},
 * {@code while} und {@code for}.
 *
 * <p>{@code for} bekommt keinen eigenen AST-Knoten, sondern wird hier zu {@code while} entzuckert:
 *
 * <pre>
 *   for (init; cond; update) { body }
 *
 *   ==&gt;  {                      // aeusserer Block: Scope der Laufvariable
 *          init;
 *          while (cond) {
 *            { body }             // eigener Block fuer den Rumpf
 *            update;
 *          }
 *        }
 * </pre>
 *
 * <p>Der aeussere Block sorgt dafuer, dass die Laufvariable nur in der Schleife sichtbar ist. Der
 * Rumpf bekommt einen eigenen inneren Block: Wuerde er direkt im while-Block stehen, koennte eine
 * Deklaration im Rumpf ({@code int i = 7;}) die Laufvariable verdecken und das {@code update}
 * wuerde dann die falsche Variable hochzaehlen.
 */
public class CIfAstBuilder extends CVarAstBuilder {

  @Override
  protected CType type(MiniCParser.TypeContext ctx) {
    return CType.fromName(ctx.getText());
  }

  @Override
  public CNode visitBoolExpr(MiniCParser.BoolExprContext ctx) {
    return new CBoolLiteral(Boolean.parseBoolean(ctx.getText()));
  }

  @Override
  public CNode visitEqExpr(MiniCParser.EqExprContext ctx) {
    CExpr l = expr(ctx.expr());
    CExpr r = expr(ctx.rel());
    return ctx.op.getText().equals("==") ? new CEqExpr(l, r) : new CNeExpr(l, r);
  }

  @Override
  public CNode visitRelExpr(MiniCParser.RelExprContext ctx) {
    CExpr l = expr(ctx.rel());
    CExpr r = expr(ctx.sum());
    return ctx.op.getText().equals("<") ? new CLtExpr(l, r) : new CGtExpr(l, r);
  }

  @Override
  public CNode visitIfStmt(MiniCParser.IfStmtContext ctx) {
    CExpr cond = expr(ctx.expr());
    CBlockStmt then = block(ctx.block(0));
    Optional<CBlockStmt> otherwise =
        ctx.block().size() > 1 ? Optional.of(block(ctx.block(1))) : Optional.empty();
    return new CIfStmt(cond, then, otherwise);
  }

  @Override
  public CNode visitWhileStmt(MiniCParser.WhileStmtContext ctx) {
    return new CWhileStmt(expr(ctx.expr()), block(ctx.block()));
  }

  @Override
  public CNode visitForStmt(MiniCParser.ForStmtContext ctx) {
    // varDecl erlaubt ein optionales '= expr'; bei for ist die Initialisierung Pflicht
    if (ctx.varDecl().expr() == null)
      throw new RuntimeException(
          "for loop variable must be initialized: " + ctx.varDecl().getText());
    CStmt init = stmt(ctx.varDecl());
    CExpr cond = expr(ctx.expr());
    CStmt update = stmt(ctx.assign());
    CBlockStmt body = block(ctx.block());

    CWhileStmt loop = new CWhileStmt(cond, new CBlockStmt(List.of(body, update)));
    return new CBlockStmt(List.of(init, loop));
  }
}
