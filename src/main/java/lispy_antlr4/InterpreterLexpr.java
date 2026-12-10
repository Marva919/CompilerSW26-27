package lispy_antlr4;

import lispy_antlr4.Expr.*;
import lispy_antlr4.Value.IntVal;
import lispy_antlr4.Value.Value;

public class InterpreterLexpr {

  public Value eval(Expr expr) {
    return switch (expr) {
      case IntLiteral(var value) -> new IntVal(value);

      case UniSubExpr(var e) -> new IntVal(-Value.asInt(eval(e)));

      case AddExpr(var left, var right) ->
          new IntVal(Value.asInt(eval(left)) + Value.asInt(eval(right)));

      case SubExpr(var left, var right) ->
          new IntVal(Value.asInt(eval(left)) - Value.asInt(eval(right)));

      case MulExpr(var left, var right) ->
          new IntVal(Value.asInt(eval(left)) * Value.asInt(eval(right)));

      case DivExpr(var left, var right) -> {
        int dividend = Value.asInt(eval(left));
        int divisor = Value.asInt(eval(right));
        if (divisor == 0) throw new RuntimeException("division by zero");
        yield new IntVal(dividend / divisor);
      }

      default -> throw new RuntimeException("unexpected expression: " + expr);
    };
  }
}
