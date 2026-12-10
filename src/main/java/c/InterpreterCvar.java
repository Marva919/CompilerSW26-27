package c;

import c.Expr.CExpr;
import c.Expr.CVarExpr;
import c.Sema.SemaInfo;
import c.Stmt.*;
import c.Value.CBoolVal;
import c.Value.CIntVal;
import c.Value.CUnitVal;
import c.Value.CValue;
import java.util.List;

/**
 * Interpreter fuer C-Var. Aus der Sidetable wird nur {@code sema.decls} benoetigt: fuer jede {@link
 * CVarExpr} die Tiefe, um vom aktuellen {@link Env} aus das richtige Environment zu waehlen.
 *
 * <p>Rueckgabewert eines Programms: Wert des zuletzt ausgewerteten Expression-Statements (auch
 * innerhalb von Bloecken), sonst {@link CUnitVal#UNIT}.
 */
public class InterpreterCvar extends CInterpreterLexpr {
  protected SemaInfo sema;
  protected Env env;
  protected CValue last;

  public CValue eval(List<CStmt> program, SemaInfo semaInfo) {
    sema = semaInfo;
    env = new Env(null); // globales Environment <-> globaler Scope
    last = CUnitVal.UNIT;
    program.forEach(this::exec);
    return last;
  }

  protected void exec(CStmt stmt) {
    switch (stmt) {
      case CVarDecl(var name, var type, var init) -> {
        CValue v = init.map(this::eval).orElseGet(() -> defaultValue(type));
        env.define(name, v);
      }
      case CAssignStmt(var target, var value) -> {
        CValue v = eval(value);
        env.assign(depthOf(target), target.name(), v);
      }
      case CExprStmt(var e) -> last = eval(e);
      case CBlockStmt(var stmts) -> {
        Env outer = env;
        env = new Env(outer);
        try {
          stmts.forEach(this::exec);
        } finally {
          env = outer;
        }
      }
      default -> throw new RuntimeException("unexpected statement: " + stmt);
    }
  }

  @Override
  public CValue eval(CExpr expr) {
    return switch (expr) {
      case CVarExpr e -> env.get(depthOf(e), e.name());
      default -> super.eval(expr);
    };
  }

  /** Defaultwert fuer nicht initialisierte Variablen (C-Var: int -> 0). */
  protected CValue defaultValue(CType type) {
    return switch (type) {
      case INT -> new CIntVal(0);
      case BOOL -> new CBoolVal(false);
    };
  }

  protected int depthOf(CVarExpr e) {
    var res = sema.decls.get(e);
    if (res == null) throw new RuntimeException("unresolved variable '" + e.name() + "'");
    return res.depth();
  }
}
