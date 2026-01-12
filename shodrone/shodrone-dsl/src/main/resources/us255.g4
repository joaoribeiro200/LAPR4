grammar us255;

// Parser Rules

document
    : block+ EOF
    ;

text
    : TEXT NEWLINE
    ;

marker
    : PLACEHOLDER NEWLINE
    ;

heading
    : LIST_HEADER NEWLINE
    ;

item
    : LIST_ITEM NEWLINE
    ;

content
    : (heading | item | text | marker)+ NEWLINE*
    ;

block
    : content+ pageBreak?
    ;

pageBreak
    : PAGE_BREAK NEWLINE*
    ;

// Lexer Rules

NEWLINE
    : '\r'? '\n'
    ;

WS
    : [ \t]+ -> skip
    ;

TEXT
    : ~[\r\n#[]+
    ;

PLACEHOLDER
    : '[' .*? ']'
    ;

LIST_HEADER
    : '#' ~[\r\n]+
    ;

LIST_ITEM
    : ~[\r\n#]+
    ;

PAGE_BREAK
    : '[page break]'
    ;