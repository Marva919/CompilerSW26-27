package c;

/** Typen der Mini-C++-Stufen. {@code BOOL} gibt es ab C-If. */
public enum CType {
  INT,
  BOOL;

  public static CType fromName(String name) {
    return switch (name) {
      case "int" -> INT;
      case "bool" -> BOOL;
      default -> throw new RuntimeException("unknown type: " + name);
    };
  }

  @Override
  public String toString() {
    return name().toLowerCase();
  }
}
