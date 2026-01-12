package com.shodrone.DSL.DroneProgramManagement.DroneTwo;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

public class DroneTwoAnalyzer {
    public static List<String> analyzeFile(String filePath) throws IOException {
        DroneTwoLexer lexer = new DroneTwoLexer(CharStreams.fromPath(Paths.get(filePath)));

        CommonTokenStream tokens = new CommonTokenStream(lexer);

        DroneTwoParser parser = new DroneTwoParser(tokens);

        ParseTree tree = parser.program();

        DroneTwoSemanticVisitor semanticVisitor = new DroneTwoSemanticVisitor();

        semanticVisitor.visit(tree);

        return semanticVisitor.getErrorMessages();
    }

    public static void main(String[] args) {
        try {
            String filePath = "shodrone/core/src/main/antlr4/sample_us253_2";
            List<String> errors = analyzeFile(filePath);

            if (errors.isEmpty()) {
                System.out.println("Análise semântica concluída sem erros.");
            } else {
                System.out.println("Análise semântica encontrou os seguintes erros:");
                for (String error : errors) {
                    System.out.println("- " + error);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
        }
    }
}
