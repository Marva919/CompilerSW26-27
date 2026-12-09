package c.Expr;

/** {@code left > right} */
public record CGtExpr(CExpr left, CExpr right) implements CExpr {}
