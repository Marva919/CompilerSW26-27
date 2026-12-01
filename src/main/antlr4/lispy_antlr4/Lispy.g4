grammar Lispy;

lexpr       : eform EOF ;

eform       : atom                            #atomExpr
            | '(' '-' eform ')'               #unaryMinusExpr
            | '(' '+' eform eform+  ')'       #addExpr
            | '(' '-' eform eform+  ')'       #subExpr
            | '(' '*' eform eform+  ')'       #mulExpr
            | '(' '/' eform eform+  ')'       #divExpr
            ;

atom        : INT ;

INT         : [0-9]+ ;

COMMENT     : ';;' ~[\r\n]* -> skip ;
WS          : [ \t\r\n,]+ -> skip ;