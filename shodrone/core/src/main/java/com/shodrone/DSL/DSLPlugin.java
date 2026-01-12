package com.shodrone.DSL;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import com.shodrone.dsl.us251Lexer;
import com.shodrone.dsl.us251Parser;

import java.util.ArrayList;
import java.util.List;

/**
 * Plugin para validação de descrições de figuras usando a DSL.
 * Utiliza tanto Listener quanto Visitor para validar e analisar comandos.
 */
public class DSLPlugin {

    /**
     * Valida a descrição da figura usando a gramática da DSL.
     * @param description Descrição a ser validada
     * @return true se a descrição for válida, false caso contrário
     */
    public static boolean validateDescription(String description) {
        try {
            CharStream input = CharStreams.fromString(description);
            us251Lexer lexer = new us251Lexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            us251Parser parser = new us251Parser(tokens);

            ParseTree tree = parser.program();

            // Validação usando Listener
            DSLListener listener = new DSLListener();
            ParseTreeWalker walker = new ParseTreeWalker();
            walker.walk(listener, tree);

            // Validação usando Visitor
            DSLVisitor visitor = new DSLVisitor();
            visitor.visit(tree);

            // Combina os resultados das validações
            boolean isValid = listener.isValid() && visitor.isValid();

            if (!isValid) {
                List<String> allMessages = new ArrayList<>();
                allMessages.addAll(listener.getValidationMessages());
                allMessages.addAll(visitor.getValidationMessages());
                System.out.println("Erros de validação:");
                allMessages.forEach(System.out::println);
            }

            return isValid;

        } catch (Exception e) {
            System.err.println("Erro ao validar descrição: " + e.getMessage());
            return false;
        }
    }
}