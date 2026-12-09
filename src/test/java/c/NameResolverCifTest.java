package c;

import static org.junit.jupiter.api.Assertions.*;

import c.Expr.*;
import c.Sema.NameResolverCif;
import c.Sema.SemaInfo;
import c.Stmt.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class NameResolverCifTest {

  private List<CStmt> program;
  private SemaInfo sema;

  private void resolve(String src) {
    program = new CAntlrParser().parseCif(src);
    sema = new NameResolverCif().resolve(program);
  }

  @Test
  void ifBranchesOpenOwnScopes() {
    resolve("int x = 1; if (x) { int y = x; } else { int y = 2; y; }");

    var ifStmt = (CIfStmt) program.get(1);
    var cond = (CVarExpr) ifStmt.cond();
    var thenY = (CVarDecl) ifStmt.then().stmts().get(0);
    var elseY = (CVarDecl) ifStmt.otherwise().orElseThrow().stmts().get(0);
    var xInThen = (CVarExpr) thenY.init().orElseThrow();
    var yInElse = (CVarExpr) ((CExprStmt) ifStmt.otherwise().orElseThrow().stmts().get(1)).expr();

    assertEquals(0, sema.decls.get(cond).depth()); // Bedingung im aeusseren Scope
    assertEquals(1, sema.decls.get(xInThen).depth());
    assertSame(elseY, sema.decls.get(yInElse).decl());
    assertNotSame(sema.symbols.get(thenY), sema.symbols.get(elseY));
    assertSame(sema.globalScope, sema.symbols.get(ifStmt));
  }

  @Test
  void whileBodyScope() {
    resolve("int i = 0; while (i < 3) { int t = i; i = t + 1; }");

    var loop = (CWhileStmt) program.get(1);
    var assign = (CAssignStmt) loop.body().stmts().get(1);
    var tUse = (CVarExpr) ((CAddExpr) assign.value()).left();

    assertEquals(1, sema.decls.get(assign.target()).depth());
    assertEquals(0, sema.decls.get(tUse).depth());
  }

  @Test
  void forVariableDepths() {
    // nach Desugaring: { int i = 0; while (i < 3) { { x = x + i; } i = i + 1; } }
    resolve("int x = 0; for (int i = 0; i < 3; i = i + 1) { x = x + i; }");

    var outer = (CBlockStmt) program.get(1);
    var loop = (CWhileStmt) outer.stmts().get(1);
    var body = (CBlockStmt) loop.body().stmts().get(0);
    var update = (CAssignStmt) loop.body().stmts().get(1);
    var bodyAssign = (CAssignStmt) body.stmts().get(0);
    var iInBody = (CVarExpr) ((CAddExpr) bodyAssign.value()).right();

    assertEquals(0, sema.decls.get((CVarExpr) ((CLtExpr) loop.cond()).left()).depth());
    assertEquals(1, sema.decls.get(update.target()).depth());
    assertEquals(2, sema.decls.get(iInBody).depth());
    assertEquals(3, sema.decls.get(bodyAssign.target()).depth()); // x global
  }

  @Test
  void bodyMayShadowLoopVariable() {
    // durch den eigenen Rumpf-Block zaehlt das update weiterhin das Lauf-i hoch
    resolve("for (int i = 0; i < 3; i = i + 1) { int i = 7; i; }");

    var loop = (CWhileStmt) ((CBlockStmt) program.get(0)).stmts().get(1);
    var update = (CAssignStmt) loop.body().stmts().get(1);
    var outerI = (CVarDecl) ((CBlockStmt) program.get(0)).stmts().get(0);

    assertSame(outerI, sema.decls.get(update.target()).decl());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "for (int i = 0; i < 3; i = i + 1) { } i;", // Laufvariable ausserhalb nicht sichtbar
        "if (true) { int y = 1; } y;",
        "if (true) { } else { int y = 1; } y = 2;",
        "while (true) { int y = 1; } y;",
        "if (z) { }", // Bedingung mit unbekannter Variable
        "while (z < 1) { }",
        "int i = 0; for (int j = 0; j < 3; i = k) { }",
      })
  void rejects(String src) {
    assertThrows(RuntimeException.class, () -> resolve(src));
  }
}
