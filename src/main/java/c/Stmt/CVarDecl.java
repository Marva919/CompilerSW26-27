package c.Stmt;

import c.CType;
import c.Expr.CExpr;
import java.util.Optional;

/** {@code type name;} bzw. {@code type name = init;} – in C-Var ist {@code type} immer int. */
public record CVarDecl(String name, CType type, Optional<CExpr> init) implements CStmt {}
