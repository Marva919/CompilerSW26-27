package c;

import c.Expr.CVarExpr;
import c.Stmt.*;
import java.util.List;
import java.util.Optional;

/**
 * C-Var: erweitert den C-Expr-AST-Builder um Statements und Variablen.
 *
 * <p>Alle Ausdrucks-Methoden ({@code visitAddExpr} ... {@code visitIntExpr}, {@code
 * visitParenExpr}) werden unveraendert von {@link CAstBuilder} uebernommen. Neu sind nur die
 * Statement-Regeln, der Einstieg {@code program} und {@code visitVarExpr} (in C-Expr noch ein
 * Fehler).
 *
 * <p>Fuer ein ganzes Programm {@link #build(MiniCParser.ProgramContext)} verwenden: Eine Liste von
 * Statements ist selbst kein {@code CNode}.
 */
public class CVarAstBuilder extends CAstBuilder {

  public List<CStmt> build(MiniCParser.ProgramContext ctx) {
    return stmts(ctx.stmt());
  }

  protected CStmt stmt(MiniCParser.StmtContext ctx) {
    if (visit(ctx) instanceof CStmt s) return s;
    throw new RuntimeException("statement expected: " + ctx.getText());
  }

  protected List<CStmt> stmts(List<MiniCParser.StmtContext> ctxs) {
    return ctxs.stream().map(this::stmt).toList();
  }

  @Override
  public CNode visitVarDecl(MiniCParser.VarDeclContext ctx) {
    var init = Optional.ofNullable(ctx.expr()).map(this::expr);
    return new CVarDecl(ctx.ID().getText(), init);
  }

  @Override
  public CNode visitAssignStmt(MiniCParser.AssignStmtContext ctx) {
    return new CAssignStmt(new CVarExpr(ctx.ID().getText()), expr(ctx.expr()));
  }

  @Override
  public CNode visitBlockStmt(MiniCParser.BlockStmtContext ctx) {
    return new CBlockStmt(stmts(ctx.stmt()));
  }

  @Override
  public CNode visitExprStmt(MiniCParser.ExprStmtContext ctx) {
    return new CExprStmt(expr(ctx.expr()));
  }

  @Override
  public CNode visitVarExpr(MiniCParser.VarExprContext ctx) {
    return new CVarExpr(ctx.ID().getText());
  }
}
