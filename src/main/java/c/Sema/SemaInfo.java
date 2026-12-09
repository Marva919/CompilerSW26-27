package c.Sema;

import c.CType;
import c.Expr.CExpr;
import c.Expr.CVarExpr;
import c.Stmt.CStmt;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Sidetable der semantischen Analyse.
 *
 * <p>Wichtig: {@link IdentityHashMap}! Die AST-Knoten sind Records mit Wertgleichheit; zwei
 * Vorkommen von {@code x} an verschiedenen Stellen waeren in einer normalen HashMap derselbe
 * Schluessel und wuerden sich gegenseitig ueberschreiben.
 */
public class SemaInfo {
  public final Scope globalScope = new Scope(null);

  /** Statement -> Scope, in dem es steht. */
  public final Map<CStmt, Scope> symbols = new IdentityHashMap<>();

  /** Variablenreferenz (lesend oder Zuweisungsziel) -> Deklaration + Tiefe. */
  public final Map<CVarExpr, Resolution> decls = new IdentityHashMap<>();

  /** Ausdruck -> Typ (ab C-If, gefuellt vom Typechecker). */
  public final Map<CExpr, CType> types = new IdentityHashMap<>();
}
