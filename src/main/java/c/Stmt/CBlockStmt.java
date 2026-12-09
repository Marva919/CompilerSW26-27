package c.Stmt;

import java.util.List;

/** {@code { stmts }} – oeffnet einen neuen Scope. */
public record CBlockStmt(List<CStmt> stmts) implements CStmt {}
