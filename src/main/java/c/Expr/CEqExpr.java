package c.Expr;

/** {@code left == right} */
public record CEqExpr(CExpr left, CExpr right) implements CExpr {}
