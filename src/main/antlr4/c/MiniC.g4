grammar MiniC;

// Eine gemeinsame Grammatik fuer alle C-Stufen (C-Expr, C-Var, ...).
// Damit arbeiten alle AST-Builder auf denselben generierten Context-Klassen
// und CVarAstBuilder kann von CAstBuilder (C-Expr) erben.
//
// Einstiegsregeln:
//   cexpr   : C-Expr  (ein einzelner Ausdruck)
//   program : C-Var   (Folge von Statements)

cexpr   : expr EOF ;

program : stmt* EOF ;

// ---- C-Var: Statements ----

stmt    : 'int' ID ('=' expr)? ';'  # varDecl
        | ID '=' expr ';'           # assignStmt
        | '{' stmt* '}'             # blockStmt
        | expr ';'                  # exprStmt
        ;

// ---- C-Expr: gestufte Ausdruecke (Vorrang von schwach nach stark) ----
//   expr  : + -   (binaer, linksassoziativ)
//   term  : * /   (binaer, linksassoziativ)
//   unary : -     (unaer, praefix)
//   atom  : Literal, Variable oder geklammerter Ausdruck
//
// Im Unterschied zur EBNF-Variante  expr ::= term (('+' | '-') term)*
// nutzen wir hier direkte Linksrekursion (expr : expr '+' term), die ANTLR
// unterstuetzt. Dadurch entsteht direkt ein linksassoziativer Parse-Tree.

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
        | ID                    # varExpr       // neu in C-Var
        | '(' expr ')'          # parenExpr
        ;

// 'int' ist als implizites Literal-Token definiert und gewinnt bei gleicher
// Laenge gegen ID; "integer" ist dagegen (laengster Match) ein ID.
ID      : [a-zA-Z_][a-zA-Z0-9_]* ;
INT     : [0-9]+ ;

COMMENT : '//' ~[\r\n]* -> skip ;
WS      : [ \t\r\n]+ -> skip ;
