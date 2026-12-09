package c;

import c.Expr.*;
import c.Stmt.*;
import c.Value.CBoolVal;
import c.Value.CIntVal;
import c.Value.CValue;

/**
 * Interpreter fuer C-If: bool-Literale, Vergleiche, {@code if}/{@code else} und {@code while}.
 * {@code for} kommt hier nie an, es wurde im AST-Builder zu {@code while} entzuckert.
 *
 * <p>Truthiness in Bedingungen: {@code bool} wie gehabt, {@code int} ist wahr, wenn != 0.
 */
public class InterpreterCif extends InterpreterCvar {

  @Override
  protected void exec(CStmt stmt) {
    switch (stmt) {
      case CIfStmt(var cond, var then, var otherwise) -> {
        if (isTruthy(eval(cond))) exec(then);
        else otherwise.ifPresent(this::exec);
      }
      case CWhileStmt(var cond, var body) -> {
        while (isTruthy(eval(cond))) exec(body);
      }
      default -> super.exec(stmt);
    }
  }

  @Override
  public CValue eval(CExpr expr) {
    return switch (expr) {
      case CBoolLiteral(var b) -> new CBoolVal(b);
      case CLtExpr(var l, var r) -> new CBoolVal(CValue.asInt(eval(l)) < CValue.asInt(eval(r)));
      case CGtExpr(var l, var r) -> new CBoolVal(CValue.asInt(eval(l)) > CValue.asInt(eval(r)));
      // Werte sind Records: equals vergleicht Typ und Inhalt
      case CEqExpr(var l, var r) -> new CBoolVal(eval(l).equals(eval(r)));
      case CNeExpr(var l, var r) -> new CBoolVal(!eval(l).equals(eval(r)));
      default -> super.eval(expr);
    };
  }

  protected boolean isTruthy(CValue v) {
    return switch (v) {
      case CBoolVal(var b) -> b;
      case CIntVal(var i) -> i != 0;
      default -> throw new RuntimeException("condition has no truth value: " + v);
    };
  }
}
