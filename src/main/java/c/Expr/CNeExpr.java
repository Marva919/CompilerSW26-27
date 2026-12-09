package c.Expr;

/** {@code left != right} */
public record CNeExpr(CExpr left, CExpr right) implements CExpr {}
