package c.Stmt;

import c.Expr.CExpr;

/** {@code expr;} */
public record CExprStmt(CExpr expr) implements CStmt {}
