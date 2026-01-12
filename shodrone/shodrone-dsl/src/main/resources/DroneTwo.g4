grammar DroneTwo;

// Parser Rules
program: statement* EOF;

statement:
    variableDeclaration ';'
    | functionCall ';'
    | comment
    ;

comment:
    SINGLE_LINE_COMMENT
    | MULTI_LINE_COMMENT
    ;

variableDeclaration:
    type IDENTIFIER '=' value
    ;

type:
    'Point'
    | 'Vector'
    | 'LinearVelocity'
    | 'AngularVelocity'
    | 'Distance'
    | 'Time'
    ;

value:
    point
    | vector
    | number
    | pointArray
    | color
    | PI
    | IDENTIFIER
    ;

point: '(' number ',' number ',' number ')';

vector:
    '(' number ',' number ',' number ')'
    | point '-' point
    ;

pointArray: '(' pointList ')';

pointList:
    point (',' point)*
    ;

number:
    arithmeticExpression
    ;

arithmeticExpression:
    arithmeticExpression ('+'|'-') term
    | term
    ;

term:
    term ('*'|'/') factor
    | factor
    ;

factor:
    FLOAT
    | INTEGER
    | PI
    | IDENTIFIER
    | '(' arithmeticExpression ')'
    ;

color:
    'red' | 'green' | 'blue' | 'white' | 'yellow' | 'orange' | 'purple'
    ;

functionCall:
    takeOffCall
    | landCall
    | moveCall
    | movePathCall
    | moveCircleCall
    | hooverCall
    | lightsOnCall
    | lightsOffCall
    ;

takeOffCall: 'takeOff' '(' (number | IDENTIFIER) ',' (number | IDENTIFIER) ')';

landCall: 'land' '(' (number | IDENTIFIER) ')';

moveCall:
    'move' '(' (point | IDENTIFIER) ',' (number | IDENTIFIER) ')'
    | 'move' '(' (vector | IDENTIFIER) ',' (number | IDENTIFIER) ',' (number | IDENTIFIER) ')'
    ;

movePathCall: 'movePath' '(' (IDENTIFIER | pointArray) ',' (number | IDENTIFIER) ')';

moveCircleCall:
    'moveCircle' '(' (point | IDENTIFIER) ',' (number | IDENTIFIER) ',' (number | IDENTIFIER) ')'
    ;

hooverCall: 'hoover' '(' (number | IDENTIFIER) ')';

lightsOnCall:
    'lightsOn' '(' (color | IDENTIFIER)? ')'
    ;

lightsOffCall: 'lightsOff' '(' ')';

// Lexer Rules
PI: 'PI';

FLOAT: '-'? [0-9]+ '.' [0-9]+;
INTEGER: '-'? [0-9]+;

IDENTIFIER: [a-zA-Z][a-zA-Z0-9_]*;

SINGLE_LINE_COMMENT: '//' ~[\r\n]* -> skip;
MULTI_LINE_COMMENT: '/*' .*? '*/' -> skip;

// Operators
PLUS: '+';
MINUS: '-';
MULTIPLY: '*';
DIVIDE: '/';
EQUALS: '=';
SEMICOLON: ';';
COMMA: ',';
LPAREN: '(';
RPAREN: ')';

// Whitespace
WS: [ \t\r\n]+ -> skip;