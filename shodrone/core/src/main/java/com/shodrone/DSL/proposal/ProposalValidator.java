package com.shodrone.DSL.proposal;

import com.shodrone.DSL.proposal.us255.us255Lexer;
import com.shodrone.DSL.proposal.us255.us255Parser;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;
import java.util.*;


public class ProposalValidator {

    public static class ValidationResult {
        private boolean valid;
        private List<String> errors;
        private List<String> warnings;

        public ValidationResult() {
            this.errors = new ArrayList<>();
            this.warnings = new ArrayList<>();
            this.valid = true;
        }

        public boolean isValid() { return valid && errors.isEmpty(); }
        public List<String> getErrors() { return errors; }
        public List<String> getWarnings() { return warnings; }

        public void addError(String error) {
            this.errors.add(error);
            this.valid = false;
        }

        public void addWarning(String warning) {
            this.warnings.add(warning);
        }
    }

    public ValidationResult validateProposal(String proposalText) {
        ValidationResult result = new ValidationResult();

        try {
            // Create input stream
            ANTLRInputStream input = new ANTLRInputStream(proposalText);

            // Create lexer
            us255Lexer lexer = new us255Lexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);

            // Create parser
            us255Parser parser = new us255Parser(tokens);

            // Add error listener
            ProposalErrorListener errorListener = new ProposalErrorListener(result);
            parser.removeErrorListeners();
            parser.addErrorListener(errorListener);

            // Parse the document
            ParseTree tree = parser.document();

            // Walk the tree for semantic validation
            ParseTreeWalker walker = new ParseTreeWalker();
            ProposalValidationListener listener = new ProposalValidationListener(result);
            walker.walk(listener, tree);

        } catch (Exception e) {
            result.addError("Parsing failed: " + e.getMessage());
        }

        return result;
    }
}