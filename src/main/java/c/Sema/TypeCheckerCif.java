package c.Sema;

import static c.CType.BOOL;
import static c.CType.INT;

import c.CType;
import c.Expr.*;
import c.Stmt.*;
import java.util.List;
import java.util.Set;

/**
 * Typechecker fuer C-If. Laeuft nach dem Nameresolver und nutzt dessen Sidetable ({@code
 * sema.decls}), um den deklarierten Typ einer Variablen zu finden. Ergebnis: {@code sema.types}
 * (Typ jedes Ausdrucks); bei einem Typfehler wird eine Exception geworfen.
 *
 * <p>Typregeln:
 *
 * <pre>
 *   n : int          true, false : bool          x : declType(x)
 *   e1, e2 : int        ==&gt;  e1 + e2, e1 - e2, e1 * e2, e1 / e2 : int
 *   e : int             ==&gt;  -e : int
 *   e1, e2 : int        ==&gt;  e1 &lt; e2, e1 &gt; e2 : bool
 *   e1 : t, e2 : t      ==&gt;  e1 == e2, e1 != e2 : bool      (gleicher Typ)
 *
 *   T x = e;   ok, wenn e : T
 *   x = e;     ok, wenn e : declType(x)
 *   if (c) ... / while (c) ...   ok, wenn c : int oder bool  ("Truthiness")
 * </pre>
 */
public class TypeCheckerCif {
  /** Typen, die im booleschen Kontext (Bedingung) erlaubt sind: Truthiness wie in C++/Lispy. */
  protected static final Set<CType> CONDITION_TYPES = Set.of(BOOL, INT);

  protected SemaInfo sema;

  public SemaInfo check(List<CStmt> stmts, SemaInfo semaInfo) {
    sema = semaInfo;
    stmts.forEach(this::check);
    return sema;
  }

  protected void check(CStmt stmt) {
    switch (stmt) {
      case CVarDecl(var name, var type, var init) ->
          init.ifPresent(e -> expect(type, e, "initializer of '" + name + "'"));
      case CAssignStmt(var target, var value) ->
          expect(typeOf(target), value, "assignment to '" + target.name() + "'");
      case CExprStmt(var e) -> typeOf(e);
      case CBlockStmt(var s) -> s.forEach(this::check);
      case CIfStmt(var cond, var then, var otherwise) -> {
        condition(cond, "if");
        check(then);
        otherwise.ifPresent(this::check);
      }
      case CWhileStmt(var cond, var body) -> {
        condition(cond, "while");
        check(body);
      }
      default -> throw new RuntimeException("unexpected statement: " + stmt);
    }
  }

  /** Bestimmt den Typ von {@code expr}, prueft dabei die Teilausdruecke und merkt ihn sich. */
  protected CType typeOf(CExpr expr) {
    CType t =
        switch (expr) {
          case CIntLiteral _ -> INT;
          case CBoolLiteral _ -> BOOL;
          case CVarExpr e -> sema.decls.get(e).decl().type();
          case CUniSubExpr(var e) -> {
            expect(INT, e, "operand of unary '-'");
            yield INT;
          }
          case CAddExpr(var l, var r) -> arith("+", l, r);
          case CSubExpr(var l, var r) -> arith("-", l, r);
          case CMulExpr(var l, var r) -> arith("*", l, r);
          case CDivExpr(var l, var r) -> arith("/", l, r);
          case CLtExpr(var l, var r) -> relational("<", l, r);
          case CGtExpr(var l, var r) -> relational(">", l, r);
          case CEqExpr(var l, var r) -> equality("==", l, r);
          case CNeExpr(var l, var r) -> equality("!=", l, r);
          default -> throw new RuntimeException("unexpected expression: " + expr);
        };
    sema.types.put(expr, t);
    return t;
  }

  protected CType arith(String op, CExpr l, CExpr r) {
    expect(INT, l, "left operand of '" + op + "'");
    expect(INT, r, "right operand of '" + op + "'");
    return INT;
  }

  protected CType relational(String op, CExpr l, CExpr r) {
    expect(INT, l, "left operand of '" + op + "'");
    expect(INT, r, "right operand of '" + op + "'");
    return BOOL;
  }

  protected CType equality(String op, CExpr l, CExpr r) {
    CType tl = typeOf(l);
    CType tr = typeOf(r);
    if (tl != tr)
      throw new RuntimeException(
          "type error: operands of '" + op + "' must have the same type, got " + tl + " and " + tr);
    return BOOL;
  }

  protected void condition(CExpr cond, String where) {
    CType t = typeOf(cond);
    if (!CONDITION_TYPES.contains(t))
      throw new RuntimeException("type error: condition of '" + where + "' has type " + t);
  }

  protected void expect(CType expected, CExpr e, String what) {
    CType actual = typeOf(e);
    if (actual != expected)
      throw new RuntimeException(
          "type error: " + what + " must be " + expected + ", but is " + actual);
  }
}
