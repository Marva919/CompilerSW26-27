package c;

import static org.junit.jupiter.api.Assertions.*;

import c.Sema.NameResolverCif;
import c.Sema.SemaInfo;
import c.Sema.TypeCheckerCif;
import c.Stmt.CExprStmt;
import c.Stmt.CStmt;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TypeCheckerCifTest {

  private static SemaInfo check(String src) {
    List<CStmt> program = new CAntlrParser().parseCif(src);
    SemaInfo sema = new NameResolverCif().resolve(program);
    return new TypeCheckerCif().check(program, sema);
  }

  private static CType typeOfLast(String src) {
    List<CStmt> program = new CAntlrParser().parseCif(src);
    SemaInfo sema = new NameResolverCif().resolve(program);
    new TypeCheckerCif().check(program, sema);
    return sema.types.get(((CExprStmt) program.getLast()).expr());
  }

  @Test
  void expressionTypes() {
    assertEquals(CType.INT, typeOfLast("1 + 2 * 3;"));
    assertEquals(CType.BOOL, typeOfLast("true;"));
    assertEquals(CType.BOOL, typeOfLast("1 < 2;"));
    assertEquals(CType.BOOL, typeOfLast("1 < 2 == 11 > 22;"));
    assertEquals(CType.BOOL, typeOfLast("true != false;"));
    assertEquals(CType.BOOL, typeOfLast("bool b; b;"));
    assertEquals(CType.INT, typeOfLast("int x; x;"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "int x = 1; x = x + 1;",
        "bool b = 1 < 2; b = false;",
        "bool b = true == false;",
        "bool b = 1 == 2;",
        "if (true) { 1; }",
        "if (1) { 1; }", // Truthiness: int als Bedingung erlaubt
        "int x = 3; while (x) { x = x - 1; }",
        "bool b = true; if (b) { } else { }",
        "for (int i = 0; i < 3; i = i + 1) { }",
        "int x = 1; if (x == 1) { int y = x; }",
      })
  void accepts(String src) {
    assertDoesNotThrow(() -> check(src));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "int x = true;", // Init passt nicht zum Typ
        "bool b = 1;",
        "int x; x = false;", // Zuweisung passt nicht
        "bool b; b = 1 + 2;",
        "1 + true;", // Arithmetik nur auf int
        "true * 2;",
        "-true;",
        "true < false;", // < > nur auf int
        "1 > false;",
        "1 == true;", // == != brauchen gleiche Typen
        "true != 0;",
        "bool b; int x = b;",
        "if (1 + true) { }", // Fehler in der Bedingung
        "while (1) { int x = true; }", // Fehler im Rumpf
        "if (true) { } else { bool b = 3; }",
        "for (bool i = 0; i; i = true) { }",
      })
  void rejects(String src) {
    assertThrows(RuntimeException.class, () -> check(src));
  }
}
