package c;

import static org.junit.jupiter.api.Assertions.*;

import c.Value.CIntVal;
import c.Value.CUnitVal;
import c.Value.CValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** C-Var-Pipeline: ANTLR -> AST-Builder -> Nameresolver -> Interpreter. */
class InterpreterCvarTest {

  private static CValue run(String src) {
    return Main.runCvar(src);
  }

  private static int runInt(String src) {
    return CValue.asInt(run(src));
  }

  @Test
  void varCppExample() {
    // Ergebnis = letztes ausgewertetes Expression-Statement (x + y im Block)
    assertEquals(14, runInt("int x = 10; x = x + 1; x + 2; { int y = 3; x + y; }"));
  }

  @ParameterizedTest(name = "{0} = {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "int x = 1; x + 2;                           | 3",
        "int x = 1; { int y = x + 2; y + x; }        | 4",
        "int x = 1; { int x = 2; x + 1; }            | 3",
        "int x = 1; { int x = 2; } x;                | 1",
        "int x; x;                                   | 0", // Defaultwert 0
        "int x = 10; x = x + 1; x;                   | 11",
        "int x = 1; { x = 5; } x;                    | 5", // Zuweisung an aeusseres x
        "int x = 1; { int x = 2; x = 7; } x;         | 1", // Zuweisung an inneres x
        "int x = 1; { int x = x + 1; x; }            | 2", // A5.5: aeusseres x im Init
        "int x = 1; { x; int x = 2; x * 10; }        | 20",
        "int a = 2; { int b = 3; { int c = 4; a * b + c; } } | 10",
        "int x = 10; { int a = 2; int x = 3; a + x; } | 5",
        "1 + 2 * 3;                                  | 7",
      })
  void evaluates(String src, int expected) {
    assertEquals(expected, runInt(src));
  }

  @Test
  void comments() {
    assertEquals(1, runInt("// kommentar\nint x = 1; // x\n x;"));
  }

  @Test
  void lastEvaluatedExprStmtWins() {
    assertEquals(new CIntVal(2), run("1; 2; int x = 3; x = 4;"));
  }

  @Test
  void noExprStmtGivesUnit() {
    assertEquals(CUnitVal.UNIT, run("int x = 1; x = 2;"));
    assertEquals(CUnitVal.UNIT, run(""));
    assertEquals(CUnitVal.UNIT, run("{ }"));
  }

  @Test
  void environmentRestoredAfterBlock() {
    // nach dem Block muss das aeussere Env wieder aktiv sein
    assertEquals(11, runInt("int x = 1; { int x = 100; } x + 10;"));
  }

  @Test
  void divisionByZero() {
    assertThrows(RuntimeException.class, () -> run("int x = 0; 1 / x;"));
  }

  @Test
  void semanticErrorsAreReported() {
    assertThrows(RuntimeException.class, () -> run("y;"));
    assertThrows(RuntimeException.class, () -> run("int x; int x;"));
  }

  @Test
  void cexprBuilderRejectsVariables() {
    assertThrows(RuntimeException.class, () -> new CAntlrParser().parse("x + 1"));
  }
}
