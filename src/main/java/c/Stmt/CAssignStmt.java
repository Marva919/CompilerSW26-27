package c.Stmt;

import c.Expr.CExpr;
import c.Expr.CVarExpr;

/**
 * {@code target = value;} – Zuweisungen sind in Mini-C++ Statements (kein Wert). Das Ziel ist eine
 * {@link CVarExpr}, damit der Nameresolver auch dafuer eine Tiefe in der Sidetable ablegt.
 */
public record CAssignStmt(CVarExpr target, CExpr value) implements CStmt {}
