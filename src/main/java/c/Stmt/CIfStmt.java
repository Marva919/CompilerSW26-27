package c.Stmt;

import c.Expr.CExpr;
import java.util.Optional;

/** {@code if (cond) { ... } else { ... }} – der else-Zweig ist optional. */
public record CIfStmt(CExpr cond, CBlockStmt then, Optional<CBlockStmt> otherwise)
    implements CStmt {}
