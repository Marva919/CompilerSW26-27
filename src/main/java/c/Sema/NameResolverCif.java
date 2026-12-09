package c.Sema;

import c.Expr.*;
import c.Stmt.*;
import java.util.List;

/**
 * Nameresolver fuer C-If. Neu sind nur {@code if}/{@code while} sowie bool-Literale und Vergleiche.
 * Die Bloecke in {@code if}/{@code while} sind {@link CBlockStmt}s und oeffnen dadurch (ueber den
 * geerbten Fall) automatisch einen eigenen Scope. {@code for} existiert im AST nicht mehr.
 */
public class NameResolverCif extends NameResolverCvar {

  @Override
  protected void resolve(CStmt stmt) {
    switch (stmt) {
      case CIfStmt(var cond, var then, var otherwise) -> {
        sema.symbols.put(stmt, scope);
        resolve(cond);
        resolve(then);
        otherwise.ifPresent(this::resolve);
      }
      case CWhileStmt(var cond, var body) -> {
        sema.symbols.put(stmt, scope);
        resolve(cond);
        resolve(body);
      }
      default -> super.resolve(stmt);
    }
  }

  @Override
  protected void resolve(CExpr expr) {
    switch (expr) {
      case CBoolLiteral _ -> {} // nothing to do
      case CEqExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
      case CNeExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
      case CLtExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
      case CGtExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
      default -> super.resolve(expr);
    }
  }
}
