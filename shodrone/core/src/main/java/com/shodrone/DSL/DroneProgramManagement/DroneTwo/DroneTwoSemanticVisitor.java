package com.shodrone.DSL.DroneProgramManagement.DroneTwo;

import org.antlr.v4.runtime.Token;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DroneTwoSemanticVisitor extends DroneTwoBaseVisitor<Void> {
    private final List<String> errorMessages = new ArrayList<>();
    private final Map<String, String> symbolTable = new HashMap<>();
    private final Map<String, Boolean> pointArrays = new HashMap<>();  // Para rastrear arrays de pontos
    private boolean hasTakenOff = false;
    private boolean hasLanded = false;

    /**
     * Retorna todas as mensagens de erro encontradas durante a análise semântica
     */
    public List<String> getErrorMessages() {
        return errorMessages;
    }

    /**
     * Visita o programa inteiro e verifica se há takeOff e land
     */
    @Override
    public Void visitProgram(DroneTwoParser.ProgramContext ctx) {
        // Visita todos os nós filhos
        Void result = visitChildren(ctx);

        // Verificações finais
        if (!hasTakenOff) {
            errorMessages.add("Erro: O programa não contém uma chamada para takeOff()");
        }

        if (!hasLanded) {
            errorMessages.add("Erro: O programa não contém uma chamada para land()");
        }

        return result;
    }

    /**
     * Visita declarações de variáveis e as adiciona à tabela de símbolos
     */
    @Override
    public Void visitVariableDeclaration(DroneTwoParser.VariableDeclarationContext ctx) {
        String identifier = ctx.IDENTIFIER().getText();
        String type = ctx.type().getText();

        // Verifica se a variável já foi declarada
        if (symbolTable.containsKey(identifier)) {
            errorMessages.add("Erro: Variável '" + identifier + "' já foi declarada anteriormente");
        }

        // Adiciona a variável à tabela de símbolos
        symbolTable.put(identifier, type);

        // Detecta se esta é uma declaração de array de pontos
        if (type.equals("Point")) {
            if (ctx.value() != null && ctx.value().pointArray() != null) {
                pointArrays.put(identifier, true);
            }
        }

        // Visita o valor para verificar se é compatível com o tipo
        visitValue(ctx.value());

        // Verifica compatibilidade de tipos
        checkTypeCompatibility(ctx.type(), ctx.value());

        return null;
    }

    /**
     * Verifica compatibilidade entre tipos em atribuições
     */
    private void checkTypeCompatibility(DroneTwoParser.TypeContext typeCtx, DroneTwoParser.ValueContext valueCtx) {
        String declaredType = typeCtx.getText();

        if (valueCtx.IDENTIFIER() != null) {
            String identifierName = valueCtx.IDENTIFIER().getText();
            if (symbolTable.containsKey(identifierName)) {
                String valueType = symbolTable.get(identifierName);
                if (!declaredType.equals(valueType)) {
                    errorMessages.add("Erro: Incompatibilidade de tipos. Esperado '" + declaredType +
                            "', recebido '" + valueType + "'");
                }
            }
            return;
        }

        // Verifica compatibilidade baseado no tipo declarado
        switch (declaredType) {
            case "Point":
                if (valueCtx.point() == null && valueCtx.pointArray() == null &&
                        valueCtx.PI() == null && valueCtx.number() == null) {
                    errorMessages.add("Erro: Esperado valor do tipo 'Point' ou array de pontos");
                }
                break;
            case "Vector":
                if (valueCtx.vector() == null && valueCtx.PI() == null && valueCtx.number() == null) {
                    errorMessages.add("Erro: Esperado valor do tipo 'Vector'");
                }
                break;
            case "LinearVelocity":
            case "AngularVelocity":
            case "Distance":
                if (valueCtx.number() == null && valueCtx.PI() == null) {
                    errorMessages.add("Erro: Esperado valor numérico para tipo '" + declaredType + "'");
                }
                break;
            case "Time":
                if (valueCtx.number() == null && valueCtx.PI() == null) {
                    errorMessages.add("Erro: Esperado valor numérico para tipo 'Time'");
                }
                // Para tipo Time, verifica se é um valor inteiro
                if (valueCtx.number() != null) {
                    // Implementar validação para garantir que é inteiro
                }
                break;
        }
    }

    /**
     * Verifica uso de variáveis em expressões
     */
    @Override
    public Void visitFactor(DroneTwoParser.FactorContext ctx) {
        if (ctx.IDENTIFIER() != null) {
            String identifier = ctx.IDENTIFIER().getText();
            checkVariableExists(identifier, ctx.IDENTIFIER().getSymbol());
        }
        return visitChildren(ctx);
    }

    /**
     * Verifica chamadas da função takeOff
     */
    @Override
    public Void visitTakeOffCall(DroneTwoParser.TakeOffCallContext ctx) {
        // Marca que já houve takeOff no programa
        hasTakenOff = true;

        // Verifica parâmetros
        if (ctx.number(0) != null) {
            visitNumber(ctx.number(0)); // height
        } else if (ctx.IDENTIFIER(0) != null) {
            String identifier = ctx.IDENTIFIER(0).getText();
            checkVariableExists(identifier, ctx.IDENTIFIER(0).getSymbol());
            checkVariableType(identifier, "Distance", ctx.IDENTIFIER(0).getSymbol());
        }

        // Verifica segundo parâmetro (velocity)
        if (ctx.number(1) != null) {
            visitNumber(ctx.number(1));
        } else if (ctx.IDENTIFIER(1) != null) {
            String identifier = ctx.IDENTIFIER(1).getText();
            checkVariableExists(identifier, ctx.IDENTIFIER(1).getSymbol());
            checkVariableType(identifier, "LinearVelocity", ctx.IDENTIFIER(1).getSymbol());
        }

        return null;
    }

    /**
     * Verifica chamadas da função land
     */
    @Override
    public Void visitLandCall(DroneTwoParser.LandCallContext ctx) {
        hasLanded = true;

        // Verifica se houve takeOff antes
        if (!hasTakenOff) {
            errorMessages.add("Erro: Chamada para land() antes de takeOff()");
        }

        // Verifica parâmetros
        if (ctx.number() != null) {
            visitNumber(ctx.number());
        } else if (ctx.IDENTIFIER() != null) {
            String identifier = ctx.IDENTIFIER().getText();
            checkVariableExists(identifier, ctx.IDENTIFIER().getSymbol());
            checkVariableType(identifier, "LinearVelocity", ctx.IDENTIFIER().getSymbol());
        }

        return null;
    }

    /**
     * Verifica chamadas da função move
     */
    @Override
    public Void visitMoveCall(DroneTwoParser.MoveCallContext ctx) {
        // Verifica se houve takeOff antes
        if (!hasTakenOff) {
            errorMessages.add("Erro: Chamada para move() antes de takeOff()");
        }

        // Primeira overload: move(point, velocity)
        if (ctx.point() != null || (ctx.IDENTIFIER(0) != null &&
                symbolTable.containsKey(ctx.IDENTIFIER(0).getText()) &&
                symbolTable.get(ctx.IDENTIFIER(0).getText()).equals("Point"))) {

            // Verifica o primeiro parâmetro (Point)
            if (ctx.point() != null) {
                visitPoint(ctx.point());
            } else if (ctx.IDENTIFIER(0) != null) {
                String identifier = ctx.IDENTIFIER(0).getText();
                checkVariableExists(identifier, ctx.IDENTIFIER(0).getSymbol());

                if (pointArrays.containsKey(identifier) && pointArrays.get(identifier)) {
                    errorMessages.add("Erro: move() espera um único ponto, não um array de pontos");
                }
                checkVariableType(identifier, "Point", ctx.IDENTIFIER(0).getSymbol());
            }

            // Verifica o segundo parâmetro (LinearVelocity)
            if (ctx.number(0) != null) {
                visitNumber(ctx.number(0));
            } else if (ctx.IDENTIFIER(1) != null) {
                String identifier = ctx.IDENTIFIER(1).getText();
                checkVariableExists(identifier, ctx.IDENTIFIER(1).getSymbol());
                checkVariableType(identifier, "LinearVelocity", ctx.IDENTIFIER(1).getSymbol());
            }
        }
        // Segunda overload: move(vector, velocity, duration)
        else if (ctx.vector() != null || (ctx.IDENTIFIER(0) != null &&
                symbolTable.containsKey(ctx.IDENTIFIER(0).getText()) &&
                symbolTable.get(ctx.IDENTIFIER(0).getText()).equals("Vector"))) {

            // Verifica o primeiro parâmetro (Vector)
            if (ctx.vector() != null) {
                visitVector(ctx.vector());
            } else if (ctx.IDENTIFIER(0) != null) {
                String identifier = ctx.IDENTIFIER(0).getText();
                checkVariableExists(identifier, ctx.IDENTIFIER(0).getSymbol());
                checkVariableType(identifier, "Vector", ctx.IDENTIFIER(0).getSymbol());
            }

            // Verifica o segundo parâmetro (LinearVelocity)
            if (ctx.number(0) != null) {
                visitNumber(ctx.number(0));
            } else if (ctx.IDENTIFIER(1) != null) {
                String identifier = ctx.IDENTIFIER(1).getText();
                checkVariableExists(identifier, ctx.IDENTIFIER(1).getSymbol());
                checkVariableType(identifier, "LinearVelocity", ctx.IDENTIFIER(1).getSymbol());
            }

            // Verifica o terceiro parâmetro (Time)
            if (ctx.number(1) != null) {
                visitNumber(ctx.number(1));
            } else if (ctx.IDENTIFIER(2) != null) {
                String identifier = ctx.IDENTIFIER(2).getText();
                checkVariableExists(identifier, ctx.IDENTIFIER(2).getSymbol());
                checkVariableType(identifier, "Time", ctx.IDENTIFIER(2).getSymbol());
            }
        }

        return null;
    }

    /**
     * Verifica chamadas da função movePath
     */
    @Override
    public Void visitMovePathCall(DroneTwoParser.MovePathCallContext ctx) {
        // Verifica se houve takeOff antes
        if (!hasTakenOff) {
            errorMessages.add("Erro: Chamada para movePath() antes de takeOff()");
        }

        // Verifica primeiro parâmetro (deve ser um array de pontos)
        if (ctx.pointArray() != null) {
            visitPointArray(ctx.pointArray());

            // Verifica se o array não está vazio
            if (ctx.pointArray().pointList().point().isEmpty()) {
                errorMessages.add("Erro: movePath() não aceita arrays vazios");
            }
        } else if (ctx.IDENTIFIER(0) != null) {
            String identifier = ctx.IDENTIFIER(0).getText();
            checkVariableExists(identifier, ctx.IDENTIFIER(0).getSymbol());

            // Verifica se a variável é do tipo Point
            if (!symbolTable.get(identifier).equals("Point")) {
                errorMessages.add("Erro: movePath() espera um array de pontos, recebeu tipo '" +
                        symbolTable.get(identifier) + "'");
            } else {
                // Verifica se a variável é um array de pontos
                if (!pointArrays.containsKey(identifier) || !pointArrays.get(identifier)) {
                    errorMessages.add("Erro: movePath() espera um array de pontos, mas '" +
                            identifier + "' é um único ponto");
                }
            }
        }

        // Verifica segundo parâmetro (LinearVelocity)
        if (ctx.number() != null) {
            visitNumber(ctx.number());
        } else if (ctx.IDENTIFIER(1) != null) {
            String identifier = ctx.IDENTIFIER(1).getText();
            checkVariableExists(identifier, ctx.IDENTIFIER(1).getSymbol());
            checkVariableType(identifier, "LinearVelocity", ctx.IDENTIFIER(1).getSymbol());
        }

        return null;
    }

    /**
     * Verifica chamadas da função moveCircle
     */
    @Override
    public Void visitMoveCircleCall(DroneTwoParser.MoveCircleCallContext ctx) {
        // Verifica se houve takeOff antes
        if (!hasTakenOff) {
            errorMessages.add("Erro: Chamada para moveCircle() antes de takeOff()");
        }

        // Verifica primeiro parâmetro (Point)
        if (ctx.point() != null) {
            visitPoint(ctx.point());
        } else if (ctx.IDENTIFIER(0) != null) {
            String identifier = ctx.IDENTIFIER(0).getText();
            checkVariableExists(identifier, ctx.IDENTIFIER(0).getSymbol());

            // Verifica se não é um array de pontos
            if (pointArrays.containsKey(identifier) && pointArrays.get(identifier)) {
                errorMessages.add("Erro: moveCircle() espera um único ponto, não um array de pontos");
            } else {
                checkVariableType(identifier, "Point", ctx.IDENTIFIER(0).getSymbol());
            }
        }

        // Segundo parâmetro - pode ser angle (PI/2) ou duration (2000)
        if (ctx.number(0) != null) {
            visitNumber(ctx.number(0));
        } else if (ctx.IDENTIFIER(1) != null) {
            String identifier = ctx.IDENTIFIER(1).getText();
            checkVariableExists(identifier, ctx.IDENTIFIER(1).getSymbol());
            // Aqui aceitamos Time ou um valor numérico que pode representar um ângulo
        }

        // Terceiro parâmetro (AngularVelocity)
        if (ctx.number(1) != null) {
            visitNumber(ctx.number(1));
        } else if (ctx.IDENTIFIER(2) != null) {
            String identifier = ctx.IDENTIFIER(2).getText();
            checkVariableExists(identifier, ctx.IDENTIFIER(2).getSymbol());
            checkVariableType(identifier, "AngularVelocity", ctx.IDENTIFIER(2).getSymbol());
        }

        return null;
    }

    /**
     * Verifica chamadas da função hoover
     */
    @Override
    public Void visitHooverCall(DroneTwoParser.HooverCallContext ctx) {
        // Verifica se houve takeOff antes
        if (!hasTakenOff) {
            errorMessages.add("Erro: Chamada para hoover() antes de takeOff()");
        }

        // Verifica parâmetro (Time)
        if (ctx.number() != null) {
            visitNumber(ctx.number());
        } else if (ctx.IDENTIFIER() != null) {
            String identifier = ctx.IDENTIFIER().getText();
            checkVariableExists(identifier, ctx.IDENTIFIER().getSymbol());
            checkVariableType(identifier, "Time", ctx.IDENTIFIER().getSymbol());
        }

        return null;
    }

    /**
     * Verifica chamadas da função lightsOn
     */
    @Override
    public Void visitLightsOnCall(DroneTwoParser.LightsOnCallContext ctx) {
        // Verifica parâmetro opcional (cor)
        if (ctx.color() != null || ctx.IDENTIFIER() != null) {
            // Implementação opcional para validação de cores
            if (ctx.IDENTIFIER() != null) {
                String identifier = ctx.IDENTIFIER().getText();
                checkVariableExists(identifier, ctx.IDENTIFIER().getSymbol());
                // Adicionar verificação de tipo de cor se aplicável
            }
        }
        return null;
    }

    /**
     * Verifica chamadas da função lightsOff
     */
    @Override
    public Void visitLightsOffCall(DroneTwoParser.LightsOffCallContext ctx) {
        // Não requer validação específica
        return null;
    }

    /**
     * Método auxiliar para verificar existência de variáveis
     */
    private void checkVariableExists(String variable, Token token) {
        if (!symbolTable.containsKey(variable)) {
            errorMessages.add("Erro: Variável '" + variable + "' usada antes de ser declarada (linha " +
                    token.getLine() + ", coluna " + token.getCharPositionInLine() + ")");
        }
    }

    /**
     * Método auxiliar para verificar tipo de variáveis
     */
    private void checkVariableType(String variable, String expectedType, Token token) {
        if (symbolTable.containsKey(variable)) {
            String actualType = symbolTable.get(variable);
            if (!actualType.equals(expectedType)) {
                errorMessages.add("Erro: Variável '" + variable + "' é do tipo '" + actualType +
                        "', mas deveria ser do tipo '" + expectedType + "' (linha " +
                        token.getLine() + ", coluna " + token.getCharPositionInLine() + ")");
            }
        }
    }

    /**
     * Método auxiliar para verificar tipo de variáveis, com opção para aceitar tipos alternativos
     */
    private void checkVariableType(String variable, String expectedType, Token token, boolean acceptAlternatives) {
        if (symbolTable.containsKey(variable)) {
            String actualType = symbolTable.get(variable);
            boolean typeMatch = actualType.equals(expectedType);

            // Não há necessidade de verificação de tipos alternativos no DroneTwo
            // como havia no DroneOne entre Position/Point

            if (!typeMatch) {
                errorMessages.add("Erro: Variável '" + variable + "' é do tipo '" + actualType +
                        "', mas deveria ser do tipo '" + expectedType + "' (linha " +
                        token.getLine() + ", coluna " + token.getCharPositionInLine() + ")");
            }
        }
    }

    /**
     * Método auxiliar para verificar se uma variável é um array de pontos
     */
    private boolean isPointArray(String variable) {
        return pointArrays.containsKey(variable) && pointArrays.get(variable);
    }

    /**
     * Método para verificar uma lista de parâmetros
     */
    private void checkParameterList(List<DroneTwoParser.NumberContext> numbers,
                                    List<org.antlr.v4.runtime.tree.TerminalNode> identifiers) {
        if (numbers != null) {
            for (DroneTwoParser.NumberContext number : numbers) {
                visitNumber(number);
            }
        }

        if (identifiers != null) {
            for (org.antlr.v4.runtime.tree.TerminalNode identifier : identifiers) {
                String identifierName = identifier.getText();
                checkVariableExists(identifierName, identifier.getSymbol());
            }
        }
    }

    /**
     * Sobrescrita do método visitPointArray para registrar arrays na tabela
     */
    @Override
    public Void visitPointArray(DroneTwoParser.PointArrayContext ctx) {
        return visitChildren(ctx);
    }

    @Override
    public Void visitArithmeticExpression(DroneTwoParser.ArithmeticExpressionContext ctx) {
        return visitChildren(ctx);
    }
}