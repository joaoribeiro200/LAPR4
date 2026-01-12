grammar us255;
@header {
package com.shodrone.dsl;
}

// Parser Rules

document
    : block+ EOF
    ;

text
    : TEXT
    ;

placeholder
    : (companyPlaceholder | addressPlaceholder | vatPlaceholder | proposalPlaceholder |
       datePlaceholder | linkPlaceholder | insurancePlaceholder | namePlaceholder |
       locationPlaceholder | timePlaceholder | durationPlaceholder | modelPlaceholder |
       quantityPlaceholder | positionPlaceholder | figurePlaceholder)
    ;

companyPlaceholder
    : COMPANY_NAME | COMPANY_NAME_BRACKET
    ;

addressPlaceholder
    : ADDRESS_PLACEHOLDER
    ;

vatPlaceholder
    : VAT_PLACEHOLDER
    ;

proposalPlaceholder
    : PROPOSAL_NUMBER | SHOW_PROPOSAL_NUMBER
    ;

datePlaceholder
    : DATE_PLACEHOLDER
    ;

linkPlaceholder
    : LINK_PLACEHOLDER
    ;

insurancePlaceholder
    : INSURANCE_PLACEHOLDER
    ;

namePlaceholder
    : CRM_MANAGER_NAME | CUSTOMER_REP_NAME
    ;

locationPlaceholder
    : GPS_COORDINATES
    ;

timePlaceholder
    : TIME_PLACEHOLDER
    ;

durationPlaceholder
    : DURATION_PLACEHOLDER
    ;

modelPlaceholder
    : MODEL_PLACEHOLDER
    ;

quantityPlaceholder
    : QUANTITY_PLACEHOLDER
    ;

positionPlaceholder
    : POSITION_PLACEHOLDER
    ;

figurePlaceholder
    : FIGURE_NAME_PLACEHOLDER
    ;

heading
    : LIST_HEADER
    ;

item
    : LIST_ITEM
    ;

content
    : (heading | item | text | placeholder)+
    ;

block
    : content+ pageBreak?
    ;

pageBreak
    : PAGE_BREAK
    ;

// Lexer Rules

WS
    : [ \t\r\n]+ -> skip
    ;

// Specific placeholder tokens
COMPANY_NAME
    : '[Company name]'
    ;

COMPANY_NAME_BRACKET
    : '[Company Name]'
    ;

ADDRESS_PLACEHOLDER
    : '[Address with postal code and country]'
    ;

VAT_PLACEHOLDER
    : '[VAT Number]'
    ;

PROPOSAL_NUMBER
    : '[proposal number]'
    ;

SHOW_PROPOSAL_NUMBER
    : '[show proposal number]'
    ;

DATE_PLACEHOLDER
    : '[date]' | '[date of the event]'
    ;

LINK_PLACEHOLDER
    : '[link to show\'s simulation video]' | '[link to show video]'
    ;

INSURANCE_PLACEHOLDER
    : '[insurance amount]' | '[valor do seguro]'
    ;

CRM_MANAGER_NAME
    : '[CRM Manager Name]'
    ;

CUSTOMER_REP_NAME
    : '[Customer Representative Name]'
    ;

GPS_COORDINATES
    : '[GPS coordinates of the location]'
    ;

TIME_PLACEHOLDER
    : '[time of the event]'
    ;

DURATION_PLACEHOLDER
    : '[duration]'
    ;

MODEL_PLACEHOLDER
    : '[model]'
    ;

QUANTITY_PLACEHOLDER
    : '[quantity]'
    ;

POSITION_PLACEHOLDER
    : '[position in show]'
    ;

FIGURE_NAME_PLACEHOLDER
    : '[figure name]'
    ;

PAGE_BREAK
    : '[page break]'
    ;

LIST_HEADER
    : '#' ~[\r\n]+
    ;

LIST_ITEM
    : ~[\r\n#[]+
    ;

TEXT
    : ~[\r\n#[]+
    ;