package c.Expr;

/** {@code left < right} */
public record CLtExpr(CExpr left, CExpr right) implements CExpr {}
