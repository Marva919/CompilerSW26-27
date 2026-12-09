package c;

import static org.junit.jupiter.api.Assertions.*;

import c.Expr.*;
import c.Stmt.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CIfAstBuilderTest {

  private static List<CStmt> parse(String src) {
    return new CAntlrParser().parseCif(src);
  }

  private static CExpr expr(String src) {
    return ((CExprStmt) parse(src + ";").getFirst()).expr();
  }

  private static CIntLiteral i(int v) {
    return new CIntLiteral(v);
  }

  private static CVarExpr v(String n) {
    return new CVarExpr(n);
  }

  // ---- Vorrang und Assoziativitaet ----

  @Test
  void comparisonsBindWeakerThanArithmetic() {
    // 1 + 2 < 11 * 22   ==   (1 + 2) < (11 * 22)
    assertEquals(
        new CLtExpr(new CAddExpr(i(1), i(2)), new CMulExpr(i(11), i(22))), expr("1 + 2 < 11 * 22"));
  }

  @Test
  void equalityBindsWeakerThanRelational() {
    // 1 < 2 == 11 > 22   ==   (1 < 2) == (11 > 22)
    assertEquals(
        new CEqExpr(new CLtExpr(i(1), i(2)), new CGtExpr(i(11), i(22))), expr("1 < 2 == 11 > 22"));
  }

  @Test
  void equalityIsLeftAssociative() {
    assertEquals(
        new CNeExpr(new CEqExpr(i(1), i(2)), new CBoolLiteral(true)), expr("1 == 2 != true"));
  }

  @Test
  void relationalIsLeftAssociative() {
    assertEquals(new CGtExpr(new CLtExpr(i(1), i(2)), i(3)), expr("1 < 2 > 3"));
  }

  @Test
  void parensOverridePrecedence() {
    assertEquals(new CEqExpr(i(1), new CLtExpr(i(2), i(3))), expr("1 == (2 < 3)"));
  }

  @Test
  void boolLiterals() {
    assertEquals(new CBoolLiteral(true), expr("true"));
    assertEquals(new CBoolLiteral(false), expr("false"));
    assertEquals(v("truex"), expr("truex")); // laengster Match: Bezeichner
  }

  // ---- Statements ----

  @Test
  void boolDecl() {
    assertEquals(
        List.of(new CVarDecl("b", CType.BOOL, Optional.of(new CBoolLiteral(false)))),
        parse("bool b = false;"));
  }

  @Test
  void ifWithoutElse() {
    assertEquals(
        List.of(
            new CIfStmt(
                new CBoolLiteral(true),
                new CBlockStmt(List.of(new CExprStmt(i(1)))),
                Optional.empty())),
        parse("if (true) { 1; }"));
  }

  @Test
  void ifWithElse() {
    assertEquals(
        List.of(
            new CIfStmt(
                v("x"),
                new CBlockStmt(List.of(new CExprStmt(i(1)))),
                Optional.of(new CBlockStmt(List.of(new CExprStmt(i(2))))))),
        parse("if (x) { 1; } else { 2; }"));
  }

  @Test
  void whileLoop() {
    assertEquals(
        List.of(
            new CWhileStmt(
                new CLtExpr(v("i"), i(5)),
                new CBlockStmt(
                    List.of(new CAssignStmt(v("i"), new CAddExpr(v("i"), i(1)))))) ),
        parse("while (i < 5) { i = i + 1; }"));
  }

  @Test
  void forIsDesugaredToWhile() {
    var init = new CVarDecl("i", CType.INT, Optional.of(i(0)));
    var cond = new CLtExpr(v("i"), i(5));
    var update = new CAssignStmt(v("i"), new CAddExpr(v("i"), i(1)));
    var body = new CBlockStmt(List.of(new CExprStmt(v("i"))));

    // { int i = 0; while (i < 5) { { i; } i = i + 1; } }
    var expected =
        new CBlockStmt(List.of(init, new CWhileStmt(cond, new CBlockStmt(List.of(body, update)))));

    assertEquals(List.of(expected), parse("for (int i = 0; i < 5; i = i + 1) { i; }"));
  }

  // ---- Ablehnung ----

  @ParameterizedTest
  @ValueSource(
      strings = {
        "if (true) 1;", // Rumpf muss ein Block sein
        "if true { 1; }", // Klammern um Bedingung fehlen
        "for (i = 0; i < 5; i = i + 1) { }", // for braucht Deklaration
        "for (int i; i < 5; i = i + 1) { }", // ... mit Initialisierung
        "while (true) { 1; } else { 2; }",
        "bool if = true;",
      })
  void rejects(String src) {
    assertThrows(RuntimeException.class, () -> parse(src));
  }

  @Test
  void lowerLevelBuildersRejectCifConstructs() {
    var p = new CAntlrParser();
    assertThrows(RuntimeException.class, () -> p.parseProgram("if (1) { 1; }"));
    assertThrows(RuntimeException.class, () -> p.parseProgram("while (1) { 1; }"));
    assertThrows(RuntimeException.class, () -> p.parseProgram("for (int i = 0; i; i = 0) { }"));
    assertThrows(RuntimeException.class, () -> p.parseProgram("bool b;"));
    assertThrows(RuntimeException.class, () -> p.parseProgram("1 < 2;"));
    assertThrows(RuntimeException.class, () -> p.parse("true"));
    assertThrows(RuntimeException.class, () -> p.parse("1 == 1"));
  }
}
