package c;

import c.Value.CValue;
import java.util.HashMap;
import java.util.Map;

/**
 * Laufzeit-Environment: Namen -> Werte, plus Verweis auf das Eltern-Environment. Die Env-Kette
 * spiegelt zur Laufzeit genau die Scope-Kette des Nameresolvers, deshalb passt die dort berechnete
 * Tiefe direkt.
 */
public class Env {
  private final Env parent;
  private final Map<String, CValue> values = new HashMap<>();

  public Env(Env parent) {
    this.parent = parent;
  }

  public Env parent() {
    return parent;
  }

  public void define(String name, CValue value) {
    values.put(name, value);
  }

  public CValue get(int depth, String name) {
    Env env = ancestor(depth);
    if (!env.values.containsKey(name))
      throw new RuntimeException("variable '" + name + "' not found at depth " + depth);
    return env.values.get(name);
  }

  public void assign(int depth, String name, CValue value) {
    Env env = ancestor(depth);
    if (!env.values.containsKey(name))
      throw new RuntimeException("variable '" + name + "' not found at depth " + depth);
    env.values.put(name, value);
  }

  protected Env ancestor(int depth) {
    Env env = this;
    for (int i = 0; i < depth; i++) {
      if (env.parent == null) throw new RuntimeException("no environment at depth " + depth);
      env = env.parent;
    }
    return env;
  }
}
