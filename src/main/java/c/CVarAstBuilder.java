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

  protected CStmt stmt(org.antlr.v4.runtime.tree.ParseTree tree) {
    if (visit(tree) instanceof CStmt s) return s;
    throw new RuntimeException("statement expected: " + tree.getText());
  }

  protected List<CStmt> stmts(List<MiniCParser.StmtContext> ctxs) {
    return ctxs.stream().map(this::stmt).toList();
  }

  protected CBlockStmt block(MiniCParser.BlockContext ctx) {
    return (CBlockStmt) visit(ctx);
  }

  /** In C-Var gibt es nur {@code int}; {@link CIfAstBuilder} erlaubt zusaetzlich {@code bool}. */
  protected CType type(MiniCParser.TypeContext ctx) {
    CType t = CType.fromName(ctx.getText());
    if (t != CType.INT) unsupported("type '" + t + "'", ctx);
    return t;
  }

  // ---- Statements ----
  // declStmt/assignStmt haben neben dem eigentlichen Kind noch das Terminal ';' als letztes Kind:
  // visitChildren wuerde dessen Ergebnis (null) liefern, deshalb explizit weiterreichen.

  @Override
  public CNode visitDeclStmt(MiniCParser.DeclStmtContext ctx) {
    return visit(ctx.varDecl());
  }

  @Override
  public CNode visitAssignStmt(MiniCParser.AssignStmtContext ctx) {
    return visit(ctx.assign());
  }

  @Override
  public CNode visitExprStmt(MiniCParser.ExprStmtContext ctx) {
    return new CExprStmt(expr(ctx.expr()));
  }

  // visitBlockStmt wird nicht ueberschrieben: genau ein Kind (block).

  @Override
  public CNode visitVarDecl(MiniCParser.VarDeclContext ctx) {
    var init = Optional.ofNullable(ctx.expr()).map(this::expr);
    return new CVarDecl(ctx.ID().getText(), type(ctx.type()), init);
  }

  @Override
  public CNode visitAssign(MiniCParser.AssignContext ctx) {
    return new CAssignStmt(new CVarExpr(ctx.ID().getText()), expr(ctx.expr()));
  }

  @Override
  public CNode visitBlock(MiniCParser.BlockContext ctx) {
    return new CBlockStmt(stmts(ctx.stmt()));
  }

  @Override
  public CNode visitVarExpr(MiniCParser.VarExprContext ctx) {
    return new CVarExpr(ctx.ID().getText());
  }

  // ---- C-If-Konstrukte: hier noch nicht erlaubt ----

  @Override
  public CNode visitIfStmt(MiniCParser.IfStmtContext ctx) {
    return unsupported("if", ctx);
  }

  @Override
  public CNode visitWhileStmt(MiniCParser.WhileStmtContext ctx) {
    return unsupported("while", ctx);
  }

  @Override
  public CNode visitForStmt(MiniCParser.ForStmtContext ctx) {
    return unsupported("for", ctx);
  }
}
