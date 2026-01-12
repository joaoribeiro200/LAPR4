package com.shodrone.DSL;

import com.shodrone.dsl.us251BaseVisitor;
import com.shodrone.dsl.us251Parser;
import java.util.ArrayList;
import java.util.List;

/**
 * Visitor para validação e coleta de comandos da DSL de figuras.
 * Utiliza o padrão Visitor do ANTLR para percorrer a árvore sintática.
 * Armazena mensagens de validação e comandos encontrados.
 */
public class DSLVisitor extends us251BaseVisitor<List<String>> {
    private final List<String> commands = new ArrayList<>();
    private final List<String> validationMessages = new ArrayList<>();

    /**
     * Visita o nó do programa e percorre seus filhos.
     * @param ctx Contexto do programa
     * @return Lista de comandos encontrados
     */
    public List<String> visitProgram(us251Parser.ProgramContext ctx) {
        visitChildren(ctx);
        return commands;
    }

    /**
     * Visita o nó de comando, valida e armazena comandos.
     * @param ctx Contexto do comando
     * @return Lista de comandos encontrados
     */
    public List<String> visitCommand(us251Parser.CommandContext ctx) {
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
        return visitChildren(ctx);
    }

    /**
     * Visita o nó de statement e percorre seus filhos.
     * @param ctx Contexto do statement
     * @return Lista de comandos encontrados
     */
    public List<String> visitStatement(us251Parser.StatementContext ctx) {
        return visitChildren(ctx);
    }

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