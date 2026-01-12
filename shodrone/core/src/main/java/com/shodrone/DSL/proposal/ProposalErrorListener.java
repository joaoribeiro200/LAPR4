package com.shodrone.DSL.proposal;

import org.antlr.v4.runtime.*;

public class ProposalErrorListener extends BaseErrorListener {
    private ProposalValidator.ValidationResult result;

    public ProposalErrorListener(ProposalValidator.ValidationResult result) {
        this.result = result;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine, String msg, RecognitionException e) {
        result.addError(String.format("Syntax error at line %d:%d - %s", line, charPositionInLine, msg));
    }
}
