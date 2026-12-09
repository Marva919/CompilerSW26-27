package c.Sema;

import c.Expr.*;
import c.Stmt.*;
import java.util.List;

/**
 * Nameresolver fuer C-Var: baut den Scope-Baum auf, prueft die Sichtbarkeitsregeln und legt fuer
 * jede Variablenreferenz die Tiefe in der Sidetable ab.
 */
public class NameResolverCvar {
  protected SemaInfo sema;
  protected Scope scope;

  public SemaInfo resolve(List<CStmt> stmts) {
    return resolve(stmts, new SemaInfo());
  }

  public SemaInfo resolve(List<CStmt> stmts, SemaInfo semaInfo) {
    sema = semaInfo;
    scope = sema.globalScope;
    stmts.forEach(this::resolve);
    return sema;
  }

  protected void resolve(CStmt stmt) {
    sema.symbols.put(stmt, scope);

    switch (stmt) {
      case CVarDecl decl -> {
        // Erst die Initialisierung aufloesen, dann binden: So kann sich eine Variable in ihrer
        // Initialisierung nicht selbst sehen (int x = x; ist global ein Fehler, in einem inneren
        // Scope wird das aeussere x gefunden).
        decl.init().ifPresent(this::resolve);
        scope.bind(decl.name(), decl);
      }
      case CAssignStmt(var target, var value) -> {
        resolve(value);
        resolve(target);
      }
      case CExprStmt(var e) -> resolve(e);
      case CBlockStmt(var s) -> {
        scope = new Scope(scope);
        s.forEach(this::resolve);
        scope = scope.parent();
      }
      default -> throw new RuntimeException("unexpected statement: " + stmt);
    }
  }

  protected void resolve(CExpr expr) {
    switch (expr) {
      case CIntLiteral _ -> {} // nothing to do
      case CVarExpr e -> sema.decls.put(e, scope.resolve(e.name()));
      case CUniSubExpr(var e) -> resolve(e);
      case CAddExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
      case CSubExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
      case CMulExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
      case CDivExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
      default -> throw new RuntimeException("unexpected expression: " + expr);
    }
  }
}
