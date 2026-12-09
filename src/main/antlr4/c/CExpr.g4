grammar CExpr;

// Gestufte Grammatik fuer C-Expr (analog zum handgeschriebenen RD-Parser CParserLint).
// Jede Ebene steht fuer eine Vorrangstufe (von schwach nach stark):
//   expr  : + -   (binaer, linksassoziativ)
//   term  : * /   (binaer, linksassoziativ)
//   unary : -     (unaer, praefix)
//   atom  : Literal oder geklammerter Ausdruck
//
// Im Unterschied zur EBNF-Variante  expr ::= term (('+' | '-') term)*
// nutzen wir hier direkte Linksrekursion (expr : expr '+' term), die ANTLR
// unterstuetzt. Dadurch entsteht direkt ein linksassoziativer Parse-Tree.

cexpr   : expr EOF ;

expr    : expr '+' term         # addExpr
        | expr '-' term         # subExpr
        | term                  # termExpr
        ;

term    : term '*' unary        # mulExpr
        | term '/' unary        # divExpr
        | unary                 # unaryExpr
        ;

unary   : '-' unary             # negExpr
        | atom                  # atomExpr
        ;

atom    : INT                   # intExpr
        | '(' expr ')'          # parenExpr
        ;

INT     : [0-9]+ ;

COMMENT : '//' ~[\r\n]* -> skip ;
WS      : [ \t\r\n]+ -> skip ;
