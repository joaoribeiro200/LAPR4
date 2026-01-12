package com.shodrone.DSL.proposal;

import com.shodrone.DSL.proposal.us255.us255BaseListener;
import com.shodrone.DSL.proposal.us255.us255Parser;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.*;

public class ProposalValidationListener extends us255BaseListener {
    private ProposalValidator.ValidationResult result;
    private Set<String> foundPlaceholders = new HashSet<>();
    private Set<String> requiredPlaceholders = new HashSet<>();

    public ProposalValidationListener(ProposalValidator.ValidationResult result) {
        this.result = result;
        initializeRequiredPlaceholders();
    }

    private void initializeRequiredPlaceholders() {
        // Define required placeholders for a complete proposal
        requiredPlaceholders.add("[Company name]");
        requiredPlaceholders.add("[Address with postal code and country]");
        requiredPlaceholders.add("[VAT Number]");
        requiredPlaceholders.add("[proposal number]");
        requiredPlaceholders.add("[date]");
        requiredPlaceholders.add("[CRM Manager Name]");
    }

    @Override
    public void enterCompanyPlaceholder(us255Parser.CompanyPlaceholderContext ctx) {
        foundPlaceholders.add(ctx.getText());
    }

    @Override
    public void enterAddressPlaceholder(us255Parser.AddressPlaceholderContext ctx) {
        foundPlaceholders.add(ctx.getText());
    }

    @Override
    public void enterVatPlaceholder(us255Parser.VatPlaceholderContext ctx) {
        foundPlaceholders.add(ctx.getText());
    }

    @Override
    public void enterProposalPlaceholder(us255Parser.ProposalPlaceholderContext ctx) {
        foundPlaceholders.add(ctx.getText());
    }

    @Override
    public void enterDatePlaceholder(us255Parser.DatePlaceholderContext ctx) {
        foundPlaceholders.add(ctx.getText());
    }

    @Override
    public void enterNamePlaceholder(us255Parser.NamePlaceholderContext ctx) {
        foundPlaceholders.add(ctx.getText());
    }

    @Override
    public void exitDocument(us255Parser.DocumentContext ctx) {
        // Check for missing required placeholders
        for (String required : requiredPlaceholders) {
            if (!foundPlaceholders.contains(required)) {
                result.addError("Missing required placeholder: " + required);
            }
        }

        // Check document structure
        if (ctx.block().size() < 2) {
            result.addWarning("Document should have at least 2 blocks (main content and attachment)");
        }
    }
}