package c;

import static org.junit.jupiter.api.Assertions.*;

import c.Value.CBoolVal;
import c.Value.CIntVal;
import c.Value.CUnitVal;
import c.Value.CValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** C-If-Pipeline: ANTLR -> AST-Builder -> Nameresolver -> Typechecker -> Interpreter. */
class InterpreterCifTest {

  private static CValue run(String src) {
    return Main.runCif(src);
  }

  @ParameterizedTest(name = "{0} = {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "1 < 2;                     | true",
        "5 > 2;                     | true",
        "2 > 5;                     | false",
        "true == true;              | true",
        "true != false;             | true",
        "1 == 2;                    | false",
        "1 + 2 < 11 * 22;           | true",
        "1 < 2 == 11 > 22;          | false",
        "bool b; b;                 | false", // Defaultwert false
        "bool b = 3 > 1; b;         | true",
      })
  void boolExpressions(String src, boolean expected) {
    assertEquals(new CBoolVal(expected), run(src));
  }

  @ParameterizedTest(name = "{0} = {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "if (true) { 1; } else { 2; }                               | 1",
        "if (false) { 1; } else { 2; }                              | 2",
        "if (0) { 1; } else { 2; }                                  | 2", // Truthiness
        "if (7) { 1; } else { 2; }                                  | 1",
        "int x = 0; if (false) { x = 1; } x;                        | 0",
        "int x = 5; if (x > 3) { x = x * 2; } x;                    | 10",
        "int x = 1; if (true) { int x = 2; x = 3; } x;              | 1",
        "int s = 0; int i = 0; while (i < 5) { s = s + i; i = i + 1; } s; | 10",
        "int n = 3; int f = 1; while (n) { f = f * n; n = n - 1; } f; | 6", // Truthiness
        "int s = 0; for (int i = 0; i < 5; i = i + 1) { s = s + i; } s;   | 10",
        "int s = 0; for (int i = 0; i < 3; i = i + 1) { int i = 100; s = s + i; } s; | 300",
        "int i = 42; for (int i = 0; i < 3; i = i + 1) { } i;       | 42", // Laufvariable lokal
        "int s = 0; for (int i = 0; i < 3; i = i + 1) { for (int j = 0; j < 4; j = j + 1) { s = s +"
            + " 1; } } s; | 12",
        "int a = 0; int b = 1; int k = 0; while (k < 10) { int t = a + b; a = b; b = t; k = k + 1;"
            + " } a; | 55",
      })
  void controlFlow(String src, int expected) {
    assertEquals(new CIntVal(expected), run(src));
  }

  @Test
  void lastEvaluatedExprStmtInLoop() {
    assertEquals(new CIntVal(4), run("for (int i = 0; i < 5; i = i + 1) { i; }"));
  }

  @Test
  void loopThatNeverRunsGivesUnit() {
    assertEquals(CUnitVal.UNIT, run("while (false) { 1; }"));
    assertEquals(CUnitVal.UNIT, run("if (false) { 1; }"));
  }

  @Test
  void typeErrorsStopPipeline() {
    assertThrows(RuntimeException.class, () -> run("int x = true;"));
    assertThrows(RuntimeException.class, () -> run("1 == true;"));
  }

  @Test
  void cvarProgramsStillWork() {
    assertEquals(new CIntVal(14), run("int x = 10; x = x + 1; x + 2; { int y = 3; x + y; }"));
  }
}
