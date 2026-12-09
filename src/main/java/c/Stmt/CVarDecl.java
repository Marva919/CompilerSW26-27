package c.Stmt;

import c.Expr.CExpr;
import java.util.Optional;

/** {@code int name;} bzw. {@code int name = init;} – der Typ ist in C-Var immer {@code int}. */
public record CVarDecl(String name, Optional<CExpr> init) implements CStmt {}
