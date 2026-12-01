package lispy_antlr4;


import lispy_antlr4.Expr.*;

import java.util.List;

public class LispyAstBuilderLexpr extends LispyBaseVisitor<Object> {

    @Override
    public Expr visitLexpr(LispyParser.LexprContext ctx) { return asExpr(visit(ctx.eform())); }

    @Override
    public Expr visitAtomExpr(LispyParser.AtomExprContext ctx) {
        int value = Integer.parseInt(ctx.atom().INT().getText());
        return new IntLiteral(value);
    }

    @Override
    public Expr visitUnaryMinusExpr(LispyParser.UnaryMinusExprContext ctx) {
        return new UniSubExpr(asExpr(visit(ctx.eform())));
    }

    @Override
    public Expr visitAddExpr(LispyParser.AddExprContext ctx) {
        List<Expr> ops = ctx.eform().stream()
                .map(this::visit)
                .map(this::asExpr).toList();
        return ops.stream().reduce(AddExpr::new).orElseThrow();
    }

    @Override
    public Expr visitSubExpr(LispyParser.SubExprContext ctx) {
        List<Expr> ops = ctx.eform().stream()
                .map(this::visit)
                .map(this::asExpr).toList();
        return ops.stream().reduce(SubExpr::new).orElseThrow();
    }

    @Override
    public Expr visitMulExpr(LispyParser.MulExprContext ctx) {
        List<Expr> ops = ctx.eform().stream()
                .map(this::visit)
                .map(this::asExpr).toList();
        return ops.stream().reduce(MulExpr::new).orElseThrow();
    }

    @Override
    public Expr visitDivExpr(LispyParser.DivExprContext ctx) {
        List<Expr> ops = ctx.eform().stream()
                .map(this::visit)
                .map(this::asExpr).toList();
        return ops.stream().reduce(DivExpr::new).orElseThrow();
    }

    protected Expr asExpr(Object v) {
        if (v instanceof Expr e) return e;
        throw new RuntimeException("expression expected");
    }
}
