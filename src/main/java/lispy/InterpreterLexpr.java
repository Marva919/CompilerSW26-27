package lispy;

import lispy.Expr.*;
import lispy.Value.IntVal;
import lispy.Value.Value;

import static lispy.Value.Value.asInt;


public class InterpreterLexpr extends InterpreterLint {

    @Override
    public Value eval(Expr expr) {
        return switch (expr) {
            case UniSubExpr(var e) -> {
                int a = asInt(eval(e));
                yield new IntVal(-a);
            }

            case MulExpr(var l, var r) -> {
                int a = asInt(eval(l));
                int b = asInt(eval(r));
                yield new IntVal(a * b);
            }

            case DivExpr (var l, var r) -> {
                int a = asInt(eval(l));
                int b = asInt(eval(r));
                if (b == 0) throw new RuntimeException("division by zero");
                yield new IntVal(a / b);
            }

            default -> super.eval(expr);
        };
    }
}
