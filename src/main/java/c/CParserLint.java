package c;

import static c.CTokenKind.*;

import c.Expr.*;
import java.util.Arrays;
import java.util.List;

/**
 * Gestufte Grammatik (Vorrang von schwach nach stark):
 *
 * <pre>
 *   cexpr ::= expr EOF
 *   expr  ::= term  (('+' | '-') term)*
 *   term  ::= unary (('*' | '/') unary)*
 *   unary ::= '-' unary | atom
 *   atom  ::= INT | '(' expr ')'
 * </pre>
 */
public class CParserLint {
  protected List<CToken> tokens;
  protected int current;

  public CExpr parse(List<CToken> tokenList) {
    tokens = tokenList;
    current = 0;

    CExpr expr = parseExpr();
    if (!isAtEnd()) throw new RuntimeException("unexpected token: " + peek());

    return expr;
  }

  protected CExpr parseExpr() {
    CExpr expr = parseTerm();
    while (check(PLUS, MINUS)) {
      expr = check(PLUS) ? parseAddExpr(expr) : parseSubExpr(expr);
    }
    return expr;
  }

  protected CExpr parseTerm() {
    CExpr expr = parseUnary();
    while (check(MUL, DIV)) {
      expr = check(MUL) ? parseMulExpr(expr) : parseDivExpr(expr);
    }
    return expr;
  }

  protected CExpr parseUnary() {
    if (check(MINUS)) return parseUnaryMinus();
    return parseAtom();
  }

  protected CExpr parseAtom() {
    if (check(LPAREN)) {
      match(LPAREN);
      CExpr expr = parseExpr();
      match(RPAREN);
      return expr;
    }
    CToken t = match(INT);
    try {
      return new CIntLiteral(Integer.parseInt(t.lexeme()));
    } catch (NumberFormatException e) {
      throw new RuntimeException("integer literal out of range: " + t.lexeme());
    }
  }

  protected CExpr parseAddExpr(CExpr left) {
    match(PLUS);
    return new CAddExpr(left, parseTerm());
  }

  protected CExpr parseSubExpr(CExpr left) {
    match(MINUS);
    return new CSubExpr(left, parseTerm());
  }

  protected CExpr parseMulExpr(CExpr left) {
    match(MUL);
    return new CMulExpr(left, parseUnary());
  }

  protected CExpr parseDivExpr(CExpr left) {
    match(DIV);
    return new CDivExpr(left, parseUnary());
  }

  protected CExpr parseUnaryMinus() {
    match(MINUS);
    return new CUniSubExpr(parseUnary());
  }

  // ---- Hilfsmethoden: Tokenhandling ----

  protected boolean isAtEnd() {
    return peek().kind() == EOF;
  }

  protected CToken peek() {
    return peek(0);
  }

  protected CToken peek(int la) {
    if (la < 0 || current + la >= tokens.size()) return tokens.getLast(); // EOF
    return tokens.get(current + la);
  }

  protected CToken advance() {
    return isAtEnd() ? tokens.getLast() : tokens.get(current++);
  }

  protected boolean check(CTokenKind... expected) {
    return Arrays.stream(expected).anyMatch(e -> e == peek().kind());
  }

  protected CToken match(CTokenKind... expected) {
    if (check(expected)) return advance();
    throw new RuntimeException("unexpected token: " + peek());
  }
}
