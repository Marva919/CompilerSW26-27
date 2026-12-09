package c;

import static org.junit.jupiter.api.Assertions.*;

import c.Expr.*;
import c.Sema.NameResolverCvar;
import c.Sema.SemaInfo;
import c.Stmt.*;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

class NameResolverCvarTest {

  private List<CStmt> program;
  private SemaInfo sema;

  private void resolve(String src) {
    program = new CAntlrParser().parseProgram(src);
    sema = new NameResolverCvar().resolve(program);
  }

  @Test
  void globalVariable() {
    resolve("int x = 1; x + 2;");

    var decl = (CVarDecl) program.get(0);
    var use = (CVarExpr) ((CAddExpr) ((CExprStmt) program.get(1)).expr()).left();

    assertSame(decl, sema.globalScope.bindings().get("x"));
    assertSame(decl, sema.decls.get(use).decl());
    assertEquals(0, sema.decls.get(use).depth());
  }

  @Test
  void outerVariableFromBlock() {
    resolve("int x = 1; { int y = x + 2; y + x; }");

    var x = (CVarDecl) program.get(0);
    var block = (CBlockStmt) program.get(1);
    var y = (CVarDecl) block.stmts().get(0);
    var xInInit = (CVarExpr) ((CAddExpr) y.init().orElseThrow()).left();
    var sum = (CAddExpr) ((CExprStmt) block.stmts().get(1)).expr();
    var yUse = (CVarExpr) sum.left();
    var xUse = (CVarExpr) sum.right();

    // Scopes: x global, y im Block-Scope (dessen Parent ist global)
    var blockScope = sema.symbols.get(y);
    assertSame(sema.globalScope, blockScope.parent());
    assertSame(x, sema.globalScope.bindings().get("x"));
    assertSame(y, blockScope.bindings().get("y"));
    assertFalse(sema.globalScope.bindings().containsKey("y"));

    // Tiefen
    assertSame(x, sema.decls.get(xInInit).decl());
    assertEquals(1, sema.decls.get(xInInit).depth());
    assertSame(y, sema.decls.get(yUse).decl());
    assertEquals(0, sema.decls.get(yUse).depth());
    assertSame(x, sema.decls.get(xUse).decl());
    assertEquals(1, sema.decls.get(xUse).depth());
  }

  @Test
  void shadowing() {
    resolve("int x = 1; { int x = 2; x + 1; }");

    var outer = (CVarDecl) program.get(0);
    var block = (CBlockStmt) program.get(1);
    var inner = (CVarDecl) block.stmts().get(0);
    var use = (CVarExpr) ((CAddExpr) ((CExprStmt) block.stmts().get(1)).expr()).left();

    assertSame(outer, sema.globalScope.bindings().get("x"));
    assertSame(inner, sema.symbols.get(inner).bindings().get("x"));
    assertSame(inner, sema.decls.get(use).decl());
    assertEquals(0, sema.decls.get(use).depth());
  }

  @Test
  void assignTargetGetsDepth() {
    resolve("int x = 1; { x = x + 1; }");

    var assign = (CAssignStmt) ((CBlockStmt) program.get(1)).stmts().get(0);
    var rhs = (CVarExpr) ((CAddExpr) assign.value()).left();

    assertEquals(1, sema.decls.get(assign.target()).depth());
    assertEquals(1, sema.decls.get(rhs).depth());
    // gleich aussehende, aber verschiedene Knoten -> zwei Eintraege (IdentityHashMap)
    assertEquals(2, sema.decls.size());
  }

  @Test
  void initSeesOuterVariable() {
    // A5.5: das x in der Initialisierung ist das aeussere x (Tiefe 1)
    resolve("int x = 1; { int x = x + 1; }");

    var outer = (CVarDecl) program.get(0);
    var inner = (CVarDecl) ((CBlockStmt) program.get(1)).stmts().get(0);
    var use = (CVarExpr) ((CAddExpr) inner.init().orElseThrow()).left();

    assertSame(outer, sema.decls.get(use).decl());
    assertEquals(1, sema.decls.get(use).depth());
  }

  @Test
  void useBeforeShadowingDeclInSameBlock() {
    // lexikalisch: zum Zeitpunkt der Verwendung ist nur das aeussere x sichtbar
    resolve("int x = 1; { x; int x = 2; x; }");

    var stmts = ((CBlockStmt) program.get(1)).stmts();
    var first = (CVarExpr) ((CExprStmt) stmts.get(0)).expr();
    var second = (CVarExpr) ((CExprStmt) stmts.get(2)).expr();

    assertEquals(1, sema.decls.get(first).depth());
    assertEquals(0, sema.decls.get(second).depth());
  }

  // ---- Negativtests ----

  @ParameterizedTest
  @ValueSource(
      strings = {
        "x;", // nicht deklariert
        "x = 1;", // Zuweisung an nicht deklarierte Variable
        "int x = 1; int x = 2;", // Mehrfachdefinition im selben Scope
        "{ int x; int x; }", // Mehrfachdefinition im selben (inneren) Scope
        "int x = x;", // Selbstreferenz in der Initialisierung
        "int x = x + 1;", // dito
        "{ int y = 1; } y;", // y ausserhalb seines Blocks nicht sichtbar
        "{ int y = 1; } y = 2;", // dito, schreibend
        "x; int x = 1;", // Verwendung vor der Deklaration
      })
  void rejects(String src) {
    assertThrows(RuntimeException.class, () -> resolve(src));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "1 = 2;", // Zuweisung nur an Variablen (Syntaxfehler)
        "(x) = 2;",
        "int 1x;",
        "int x = 1", // fehlendes ';'
        "{ int x = 1;", // fehlende '}'
        "int int = 1;",
      })
  void rejectsSyntax(String src) {
    assertThrows(RuntimeException.class, () -> new CAntlrParser().parseProgram(src));
  }
}
