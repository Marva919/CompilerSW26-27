grammar MiniC;

// Eine gemeinsame Grammatik fuer alle C-Stufen (C-Expr, C-Var, C-If, ...).
// Damit arbeiten alle AST-Builder auf denselben generierten Context-Klassen
// und koennen voneinander erben (CIfAstBuilder -> CVarAstBuilder -> CAstBuilder).
// Konstrukte einer hoeheren Stufe werden von den Buildern niedrigerer Stufen abgelehnt.
//
// Einstiegsregeln:
//   cexpr   : C-Expr  (ein einzelner Ausdruck)
//   program : C-Var / C-If  (Folge von Statements)

cexpr   : expr EOF ;

program : stmt* EOF ;

// ---- Statements ----

stmt    : varDecl ';'                                       # declStmt     // C-Var
        | assign ';'                                        # assignStmt   // C-Var
        | block                                             # blockStmt    // C-Var
        | 'if' '(' expr ')' block ('else' block)?           # ifStmt       // C-If
        | 'while' '(' expr ')' block                        # whileStmt    // C-If
        | 'for' '(' varDecl ';' expr ';' assign ')' block   # forStmt      // C-If
        | expr ';'                                          # exprStmt     // C-Var
        ;

varDecl : type ID ('=' expr)? ;
assign  : ID '=' expr ;
block   : '{' stmt* '}' ;
type    : 'int' | 'bool' ;                                  // 'bool' ab C-If

// ---- Ausdruecke: gestuft, Vorrang von schwach nach stark (wie in C++) ----
//   expr  : == !=   (binaer, linksassoziativ)            C-If
//   rel   : < >     (binaer, linksassoziativ)            C-If
//   sum   : + -     (binaer, linksassoziativ)
//   term  : * /     (binaer, linksassoziativ)
//   unary : -       (unaer, praefix)
//   atom  : Literal, Variable oder geklammerter Ausdruck
//
// Beispiele:  1 < 2 == 11 > 22   ==  (1 < 2) == (11 > 22)
//             1 + 2 < 11 * 22    ==  (1 + 2) < (11 * 22)
//
// Direkte Linksrekursion (sum : sum '+' term) erzeugt linksassoziative Parse-Trees.

expr    : expr op=('==' | '!=') rel     # eqExpr
        | rel                           # relLevel
        ;

rel     : rel op=('<' | '>') sum        # relExpr
        | sum                           # sumLevel
        ;

sum     : sum '+' term                  # addExpr
        | sum '-' term                  # subExpr
        | term                          # termExpr
        ;

term    : term '*' unary                # mulExpr
        | term '/' unary                # divExpr
        | unary                         # unaryExpr
        ;

unary   : '-' unary                     # negExpr
        | atom                          # atomExpr
        ;

atom    : INT                           # intExpr
        | ('true' | 'false')            # boolExpr      // C-If
        | ID                            # varExpr       // C-Var
        | '(' expr ')'                  # parenExpr
        ;

// Schluesselwoerter ('int', 'bool', 'if', 'true', ...) sind implizite Literal-Tokens
// und gewinnen bei gleicher Laenge gegen ID; "integer" ist dagegen (laengster Match) ein ID.
ID      : [a-zA-Z_][a-zA-Z0-9_]* ;
INT     : [0-9]+ ;

COMMENT : '//' ~[\r\n]* -> skip ;
WS      : [ \t\r\n]+ -> skip ;
