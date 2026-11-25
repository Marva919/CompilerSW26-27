package lispy;

import lispy.Expr.DivExpr;

public enum TokenKind {
  PLUS("+"),
  MINUS("-"),
  LPAREN("("),
  RPAREN(")"),
  SEMI(";"),
  INT(null),
  EOF(""),
  DIV("/"),
  MUL("*");

  private final String fixedLexeme;

  TokenKind(String fixedLexeme) {
    this.fixedLexeme = fixedLexeme;
  }

  /** Festes Lexem (null bei INT). */
  public String fixedLexeme() {
    return fixedLexeme;
  }
}
