package c;

import c.Expr.*;
import c.Value.CIntVal;
import c.Value.CValue;

public class CInterpreterLexpr extends CInterpreterLint {

    @Override
    public CValue eval(CExpr expr) {
        return switch (expr) {
            case CIntLiteral(var v) -> new CIntVal(v);

            case CUniSubExpr(var e) -> {
                int a = CValue.asInt(eval(e));
                yield new CIntVal(-a);
            }

            case CMulExpr(var l, var r) -> {
                int a = CValue.asInt(eval(l));
                int b = CValue.asInt(eval(r));
                yield new CIntVal(a * b);
            }

            case CDivExpr(var l, var r) -> {
                int a = CValue.asInt(eval(l));
                int b = CValue.asInt(eval(r));
                if(b == 0){throw new RuntimeException("division by zero");}
                yield new CIntVal(a / b);
            }

            default -> super.eval(expr);
        };
    }

}
