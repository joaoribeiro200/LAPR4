package com.shodrone.DSL.proposal;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProposalGenerator {

    public static class ProposalData {
        private Map<String, String> placeholderValues;
        private String template;

        public ProposalData(String template, Map<String, String> placeholderValues) {
            this.template = template;
            this.placeholderValues = placeholderValues;
        }

        public Map<String, String> getPlaceholderValues() { return placeholderValues; }
        public String getTemplate() { return template; }
    }

    public String generateProposal(ProposalData data) {
        String result = data.getTemplate();

        // Replace all placeholders with actual values
        for (Map.Entry<String, String> entry : data.getPlaceholderValues().entrySet()) {
            result = result.replace(entry.getKey(), entry.getValue());
        }

        return result;
    }

    public ProposalValidator.ValidationResult validateAndGenerate(ProposalData data) {
        ProposalValidator validator = new ProposalValidator();

        // First validate the template
        ProposalValidator.ValidationResult result = validator.validateProposal(data.getTemplate());

        if (result.isValid()) {
            // Generate the final proposal
            String generatedProposal = generateProposal(data);

            // Validate the generated proposal doesn't have remaining placeholders
            Pattern placeholderPattern = Pattern.compile("\\[([^\\]]+)\\]");
            Matcher matcher = placeholderPattern.matcher(generatedProposal);

            while (matcher.find()) {
                String placeholder = matcher.group();
                if (!placeholder.equals("[page break]")) { // Ignore structural placeholders
                    result.addWarning("Unfilled placeholder found: " + placeholder);
                }
            }
        }

        return result;
    }
}