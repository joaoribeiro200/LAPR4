grammar DroneOne;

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
    'Position'
    | 'Vector'
    | 'LinearVelocity'
    | 'AngularVelocity'
    | 'Distance'
    | 'Time'
    ;

value:
    position
    | vector
    | number
    | positionArray
    | PI
    | IDENTIFIER
    ;

position: '(' number ',' number ',' number ')';

vector:
    '(' number ',' number ',' number ')'
    | position '-' position
    ;

positionArray: '(' positionList ')';

positionList:
    position (',' position)*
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

functionCall:
    takeOffCall
    | landCall
    | moveCall
    | movePathCall
    | hooverCall
    | lightsOnCall
    | lightsOffCall
    | blinkCall
    ;

takeOffCall: 'takeOff' '(' (number | IDENTIFIER) ',' (number | IDENTIFIER) ')';

landCall: 'land' '(' (number | IDENTIFIER) ')';

moveCall:
    'move' '(' (position | IDENTIFIER) ',' (number | IDENTIFIER) ')'
    | 'move' '(' (vector | IDENTIFIER) ',' (number | IDENTIFIER) ',' (number | IDENTIFIER) ')'
    ;

movePathCall: 'movePath' '(' (IDENTIFIER | positionArray) ',' (number | IDENTIFIER) ')';

hooverCall: 'hoover' '(' (number | IDENTIFIER) ')';

lightsOnCall: 'lightsOn' '(' ')';

lightsOffCall: 'lightsOff' '(' ')';

blinkCall: 'blink' '(' (number | IDENTIFIER) ')';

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