package c.Expr;

/** Lesender Zugriff auf eine Variable (und Ziel einer Zuweisung). */
public record CVarExpr(String name) implements CExpr {}
