
grammar us251;

@header {
package com.shodrone.dsl;
}

program: statement* EOF;

statement
    : version_statement
    | declaration_statement SEMI
    | instruction_statement
    ;


version_statement
    : DSL_KEYWORD VERSION_KEYWORD VERSION_LITERAL SEMI;


declaration_statement
    : type_rule ID ( (EQ expression) | constructor )?
    ;

constructor
    : LPAREN args RPAREN;

args
    : argItem (COMMA argItem)*;

argItem
    : ID
    | CONSTANT_LITERAL
    | vec3_literal
    | STRING_LITERAL
    | NUMBER_LITERAL
    | mathExpr
    ;


expression
    : NUMBER_LITERAL
    | STRING_LITERAL
    | BOOLEAN_LITERAL
    | vec3_literal
    | CONSTANT_LITERAL
    | ID
    | LPAREN mathExpr RPAREN
    | mathExpr
    | arrayExpr
    ;

mathExpr
    : mathExprValue ( (PLUS | MINUS | STAR | SLASH | PERCENT) mathExprValue )+;

mathExprValue
    : NUMBER_LITERAL
    | CONSTANT_LITERAL
    | ID
    ;

arrayExpr
    : LBRACE (expression COMMA)* expression RBRACE;

vec3_literal
    : LPAREN NUMBER_LITERAL COMMA NUMBER_LITERAL COMMA NUMBER_LITERAL RPAREN;


instruction_statement
    : command SEMI
    | division
    ;

command
    : objFunctionCall
    | dslFunction
    ;

objFunctionCall
    : ID DOT callExpr;

dslFunction
    : callExpr;

callExpr
    : FUNC_NAME_KEYWORD (LPAREN args RPAREN)?;

division
    : GROUP_KEYWORD statement* ENDGROUP_KEYWORD
    | BEFORE_KEYWORD statement* ENDBEFORE_KEYWORD
    | AFTER_KEYWORD statement* ENDAFTER_KEYWORD
    ;



DSL_KEYWORD         : 'DSL';
VERSION_KEYWORD     : 'version';
GROUP_KEYWORD       : 'group';
ENDGROUP_KEYWORD    : 'endgroup';
BEFORE_KEYWORD      : 'before';
ENDBEFORE_KEYWORD   : 'endbefore';
AFTER_KEYWORD       : 'after';
ENDAFTER_KEYWORD    : 'endafter';


TYPE_KEYWORD        : 'DroneType' | 'Position' | 'Velocity' | 'Distance' | 'Line' | 'Rectangle' | 'Circle' | 'Circumference';
FUNC_NAME_KEYWORD   : 'lightsOn' | 'lightsOff' | 'move' | 'rotate' | 'pause' | 'movePos';


STRING_LITERAL      : '"' ( ~["\r\n] )*? '"';
BOOLEAN_LITERAL     : ('t'|'T')('r'|'R')('u'|'U')('e'|'E') | ('f'|'F')('a'|'A')('l'|'L')('s'|'S')('e'|'E');
NUMBER_LITERAL      : '-'? DIGIT+ ('.' DIGIT+)?;
CONSTANT_LITERAL    : [A-Z] ([A-Z] | DIGIT)*;
VERSION_LITERAL     : DIGIT+ ('.' DIGIT+)*;
ID                  : [a-zA-Z_] [a-zA-Z0-9_]*;


EQ                  : '=' ;
SEMI                : ';' ;
LPAREN              : '(' ;
RPAREN              : ')' ;
LBRACE              : '{' ;
RBRACE              : '}' ;
COMMA               : ',' ;
DOT                 : '.' ;
PLUS                : '+' ;
MINUS               : '-' ;
STAR                : '*' ;
SLASH               : '/' ;
PERCENT             : '%' ;


WS                  : [ \t\r\n]+ -> skip;
fragment DIGIT      : [0-9];

type_rule           : TYPE_KEYWORD;