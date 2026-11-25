package c;

public enum CTokenKind {
  PLUS("+"),
  MINUS("-"),
  LPAREN("("),
  RPAREN(")"),
  SEMI(";"),
  INT(null),
  EOF("//"),
  MUL("*"),
  DIV("/");

  private final String fixedLexeme;

  CTokenKind(String fixedLexeme) {
    this.fixedLexeme = fixedLexeme;
  }

  public String fixedLexeme() {
    return fixedLexeme;
  }
}
