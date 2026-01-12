package com.shodrone.DSL;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.antlr.v4.runtime.tree.TerminalNode;
import com.shodrone.dsl.us251BaseListener;
import com.shodrone.dsl.us251Parser;
import java.util.ArrayList;
import java.util.List;

/**
 * Listener para validação e coleta de comandos da DSL de figuras.
 * Utiliza o padrão Listener do ANTLR para percorrer a árvore sintática.
 * Armazena mensagens de validação e comandos encontrados.
 */
public class DSLListener extends us251BaseListener implements ParseTreeListener {
    private final List<String> commands = new ArrayList<>();
    private final List<String> validationMessages = new ArrayList<>();

    /**
     * Executado ao entrar em um comando. Valida e armazena comandos.
     * @param ctx Contexto do comando
     */
    public void enterCommand(us251Parser.CommandContext ctx) {
        String text = ctx.getText();
        if (text == null || text.trim().isEmpty()) {
            validationMessages.add("Command cannot be empty.");
        } else if (text.length() < 3) {
            validationMessages.add("Command is too short: " + text);
        }
        if (ctx.dslFunction() != null) {
            commands.add("DSL Function: " + ctx.dslFunction().getText());
        } else if (ctx.objFunctionCall() != null) {
            commands.add("Object Function: " + ctx.objFunctionCall().getText());
        }
    }

    @Override
    public void visitTerminal(TerminalNode node) {}

    @Override
    public void visitErrorNode(ErrorNode node) {
        validationMessages.add("Error: " + node.getText());
    }

    @Override
    public void enterEveryRule(ParserRuleContext ctx) {}

    @Override
    public void exitEveryRule(ParserRuleContext ctx) {}

    /**
     * Retorna a lista de comandos encontrados.
     * @return Lista de comandos
     */
    public List<String> getCommands() {
        return commands;
    }

    /**
     * Retorna as mensagens de validação encontradas.
     * @return Lista de mensagens de validação
     */
    public List<String> getValidationMessages() {
        return validationMessages;
    }

    /**
     * Indica se a validação foi bem-sucedida.
     * @return true se não houver mensagens de validação, false caso contrário
     */
    public boolean isValid() {
        return validationMessages.isEmpty();
    }
}