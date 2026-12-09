package c.Value;

/** Einheitswert: Ergebnis eines Programms ohne ausgewertetes Expression-Statement. */
public record CUnitVal() implements CValue {
  public static final CUnitVal UNIT = new CUnitVal();
}
