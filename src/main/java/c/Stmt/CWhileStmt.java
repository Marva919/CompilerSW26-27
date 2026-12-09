package c.Stmt;

import c.Expr.CExpr;

/**
 * {@code while (cond) { ... }}. Einziger Schleifenknoten: {@code for} wird im AST-Builder zu einer
 * while-Schleife umgebaut (Desugaring).
 */
public record CWhileStmt(CExpr cond, CBlockStmt body) implements CStmt {}
