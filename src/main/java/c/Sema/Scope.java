package c.Sema;

import c.Stmt.CVarDecl;
import java.util.HashMap;
import java.util.Map;

/** Ein lexikalischer Scope: Namen -> Deklaration, plus Verweis auf den umschliessenden Scope. */
public class Scope {
  private final Scope parent;
  private final Map<String, CVarDecl> bindings = new HashMap<>();

  public Scope(Scope parent) {
    this.parent = parent;
  }

  public Scope parent() {
    return parent;
  }

  public Map<String, CVarDecl> bindings() {
    return Map.copyOf(bindings);
  }

  /** Bindet {@code name} in diesem Scope. Mehrfachdefinition im selben Scope ist ein Fehler. */
  public void bind(String name, CVarDecl decl) {
    if (bindings.containsKey(name))
      throw new RuntimeException("variable '" + name + "' already defined in this scope");
    bindings.put(name, decl);
  }

  /**
   * Sucht {@code name} von diesem Scope aus nach aussen. {@code depth} = Anzahl der Scopes, die
   * man dabei nach oben gehen musste (0 = dieser Scope).
   */
  public Resolution resolve(String name) {
    int depth = 0;
    for (Scope s = this; s != null; s = s.parent, depth++) {
      CVarDecl decl = s.bindings.get(name);
      if (decl != null) return new Resolution(decl, depth);
    }
    throw new RuntimeException("undefined variable '" + name + "'");
  }
}
