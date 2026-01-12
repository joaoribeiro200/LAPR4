grammar us253;
@header {
package com.shodrone.dsl;
}

program : statement* EOF ;

statement
    : declaration SEMI
    | instruction SEMI
    ;

declaration : type ID EQ expression ;

instruction
    : HOOVER_KEYWORD LPAREN expression RPAREN
    | LAND_KEYWORD LPAREN expression RPAREN
    | TAKE_OFF_KEYWORD LPAREN expression COMMA expression RPAREN
    | MOVE_KEYWORD LPAREN expression COMMA expression (COMMA expression)? RPAREN
    | MOVE_PATH_KEYWORD LPAREN expression COMMA expression RPAREN
    | MOVE_CIRCLE_KEYWORD LPAREN expression COMMA expression (COMMA expression)? RPAREN
    | LIGHTS_ON_KEYWORD LPAREN (expression)? RPAREN
    | LIGHTS_OFF_KEYWORD LPAREN RPAREN
    | BLINK_KEYWORD LPAREN expression RPAREN
    ;

expression
    : FLOAT                          # floatLiteral
    | INT                            # intLiteral
    | PI_KEYWORD                     # piConstant
    | ID                             # variable
    | point_literal                  # point
    | vector_literal                 # vector
    | array_of_positions             # pointArray
    | expression MINUS expression    # subtraction
    | expression DIV expression      # division
    ;

array_of_positions
    : LPAREN point_literal (COMMA point_literal)* RPAREN
    | LPAREN LPAREN point_literal (COMMA point_literal)* RPAREN RPAREN
    ;

point_literal : LPAREN FLOAT COMMA FLOAT COMMA FLOAT RPAREN ;
vector_literal : LPAREN FLOAT COMMA FLOAT COMMA FLOAT RPAREN ;

type
    : TIME_KEYWORD
    | DISTANCE_KEYWORD
    | ANGULARVELOCITY_KEYWORD
    | LINEARVELOCITY_KEYWORD
    | VECTOR_KEYWORD
    | POSITION_KEYWORD
    | POINT_KEYWORD
    ;

TIME_KEYWORD           : 'Time' ;
DISTANCE_KEYWORD       : 'Distance' ;
ANGULARVELOCITY_KEYWORD: 'AngularVelocity' ;
LINEARVELOCITY_KEYWORD : 'LinearVelocity' ;
VECTOR_KEYWORD         : 'Vector' ;
POSITION_KEYWORD       : 'Position' ;
POINT_KEYWORD          : 'Point' ;

HOOVER_KEYWORD         : 'hoover' ;
LAND_KEYWORD           : 'land' ;
TAKE_OFF_KEYWORD       : 'takeOff' ;
MOVE_KEYWORD           : 'move' ;
MOVE_PATH_KEYWORD      : 'movePath' ;
MOVE_CIRCLE_KEYWORD    : 'moveCircle' ;
LIGHTS_ON_KEYWORD      : 'lightsOn' ;
LIGHTS_OFF_KEYWORD     : 'lightsOff' ;
BLINK_KEYWORD          : 'blink' ;

PI_KEYWORD             : 'PI' ;

ID    : [a-zA-Z_][a-zA-Z0-9_]* ;
FLOAT : '-'? [0-9]+ '.' [0-9]+ ;
INT   : '-'? [0-9]+ ;

EQ    : '=' ;
SEMI  : ';' ;
LPAREN: '(' ;
RPAREN: ')' ;
COMMA : ',' ;
MINUS : '-' ;
DIV   : '/' ;

WS    : [ \t\r\n]+ -> skip ;