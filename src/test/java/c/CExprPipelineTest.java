package c;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import c.Expr.*;
import c.Value.CValue;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Beispiele aus A4.2, jeweils mit RD-Parser und mit ANTLR + AST-Builder. */
class CExprPipelineTest {

  static Function<String, CExpr> rd = src -> new CParserLint().parse(new CLexerLint().scan(src));
  static Function<String, CExpr> antlr = src -> new CAntlrParser().parse(src);

  static Stream<Arguments> parsers() {
    return Stream.of(Arguments.of("RD", rd), Arguments.of("ANTLR", antlr));
  }

  // Erwartete Werte = Ausgabe von expr.cpp (g++/clang)
  static Stream<Arguments> examples() {
    Object[][] cases = {
      {"1 + 2 * 3", 7},
      {"(1 + 2) * 3", 9},
      {"8 / 4 / 2", 1},
      {"(8 / 4) / 2", 1},
      {"8 / (4 / 2)", 4},
      {"7 - 2 - 1", 4},
      {"7 - (2 - 1)", 6},
      {"-3 * 4", -12},
      {"-(3 * 4)", -12},
      {"-(1 + 2) * 3", -9},
      {"7 / 2", 3},
      {"-7 / 2", -3}, // C++ und Java runden beide Richtung 0
      {"--3", 3},
      {"1 - -2", 3},
      {"// kommentar\n1 + // x\n 2", 3},
    };
    return parsers()
        .flatMap(
            p -> Stream.of(cases).map(c -> Arguments.of(p.get()[0], p.get()[1], c[0], c[1])));
  }

  @ParameterizedTest(name = "[{0}] {2} = {3}")
  @MethodSource("examples")
  void evaluates(String name, Function<String, CExpr> parser, String src, int expected) {
    assertEquals(expected, CValue.asInt(new CInterpreterLexpr().eval(parser.apply(src))));
  }

  @ParameterizedTest(name = "[{0}] AST 1 + 2 * 3")
  @MethodSource("parsers")
  void astPrecedence(String name, Function<String, CExpr> parser) {
    assertEquals(
        new CAddExpr(new CIntLiteral(1), new CMulExpr(new CIntLiteral(2), new CIntLiteral(3))),
        parser.apply("1 + 2 * 3"));
  }

  @ParameterizedTest(name = "[{0}] AST 8 / 4 / 2")
  @MethodSource("parsers")
  void astLeftAssoc(String name, Function<String, CExpr> parser) {
    assertEquals(
        new CDivExpr(new CDivExpr(new CIntLiteral(8), new CIntLiteral(4)), new CIntLiteral(2)),
        parser.apply("8 / 4 / 2"));
  }

  @ParameterizedTest(name = "[{0}] AST -3 * 4")
  @MethodSource("parsers")
  void astUnaryBindsTighter(String name, Function<String, CExpr> parser) {
    assertEquals(
        new CMulExpr(new CUniSubExpr(new CIntLiteral(3)), new CIntLiteral(4)),
        parser.apply("-3 * 4"));
  }

  @ParameterizedTest(name = "[{0}] AST -(1 + 2) * 3")
  @MethodSource("parsers")
  void astParens(String name, Function<String, CExpr> parser) {
    assertEquals(
        new CMulExpr(
            new CUniSubExpr(new CAddExpr(new CIntLiteral(1), new CIntLiteral(2))),
            new CIntLiteral(3)),
        parser.apply("-(1 + 2) * 3"));
  }

  @ParameterizedTest(name = "[{0}] rejects {2}")
  @MethodSource("invalid")
  void rejects(String name, Function<String, CExpr> parser, String src) {
    assertThrows(RuntimeException.class, () -> parser.apply(src));
  }

  static Stream<Arguments> invalid() {
    String[] cases = {"", "1 +", "(1 + 2", "1 + 2)", "1 2", "* 3", "1 @ 2", "99999999999"};
    return parsers()
        .flatMap(p -> Stream.of(cases).map(c -> Arguments.of(p.get()[0], p.get()[1], c)));
  }

  @ParameterizedTest(name = "[{0}] division by zero")
  @MethodSource("parsers")
  void divByZero(String name, Function<String, CExpr> parser) {
    assertThrows(
        RuntimeException.class, () -> new CInterpreterLexpr().eval(parser.apply("1 / (2 - 2)")));
  }
}
