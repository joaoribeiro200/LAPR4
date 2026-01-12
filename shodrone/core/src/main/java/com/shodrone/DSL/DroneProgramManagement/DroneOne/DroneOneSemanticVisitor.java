package com.shodrone.DSL.DroneProgramManagement.DroneOne;

import org.antlr.v4.runtime.Token;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DroneOneSemanticVisitor extends DroneOneBaseVisitor<Void> {
    private final List<String> errorMessages = new ArrayList<>();
    private final Map<String, String> symbolTable = new HashMap<>();
    private final Map<String, Boolean> positionArrays = new HashMap<>();
    private boolean hasTakenOff = false;
    private boolean hasLanded = false;

    // Enum para representar os tipos de variáveis válidos
    private enum VariableType {
        POSITION, VECTOR, LINEAR_VELOCITY, ANGULAR_VELOCITY, DISTANCE, TIME, UNKNOWN
    }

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
    public Void visitProgram(DroneOneParser.ProgramContext ctx) {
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
    public Void visitVariableDeclaration(DroneOneParser.VariableDeclarationContext ctx) {
        String identifier = ctx.IDENTIFIER().getText();
        String type = ctx.type().getText();

        // Verifica se a variável já foi declarada
        if (symbolTable.containsKey(identifier)) {
            errorMessages.add("Erro: Variável '" + identifier + "' já foi declarada anteriormente");
        }

        // Adiciona a variável à tabela de símbolos
        symbolTable.put(identifier, type);

        // Detecta se esta é uma declaração de array de posições
        if (type.equals("Position") || type.equals("Point")) {
            if (ctx.value() != null && ctx.value().positionArray() != null) {
                positionArrays.put(identifier, true);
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
    private void checkTypeCompatibility(DroneOneParser.TypeContext typeCtx, DroneOneParser.ValueContext valueCtx) {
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
            case "Position":
            case "Point":
                if (valueCtx.position() == null && valueCtx.positionArray() == null &&
                        valueCtx.PI() == null && valueCtx.number() == null) {
                    errorMessages.add("Erro: Esperado valor do tipo 'Position' ou array de posições");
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
            case "Time":
                if (valueCtx.number() == null && valueCtx.PI() == null) {
                    errorMessages.add("Erro: Esperado valor numérico para tipo '" + declaredType + "'");
                }

                // Para tipo Time, verifica se é um valor inteiro
                if (declaredType.equals("Time") && valueCtx.number() != null) {
                    // Implementar validação para garantir que é inteiro
                }
                break;
        }
    }

    /**
     * Verifica uso de variáveis em expressões
     */
    @Override
    public Void visitFactor(DroneOneParser.FactorContext ctx) {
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
    public Void visitTakeOffCall(DroneOneParser.TakeOffCallContext ctx) {
        // Marca que já houve takeOff no programa
        hasTakenOff = true;

        // Verifica parâmetros
        checkParameterList(ctx.number(), ctx.IDENTIFIER());

        return null;
    }

    /**
     * Verifica chamadas da função land
     */
    @Override
    public Void visitLandCall(DroneOneParser.LandCallContext ctx) {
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
            checkVariableType(identifier, "Time", ctx.IDENTIFIER().getSymbol());
        }

        return null;
    }

    /**
     * Verifica chamadas da função move
     */
    @Override
    public Void visitMoveCall(DroneOneParser.MoveCallContext ctx) {
        // Verifica se houve takeOff antes
        if (!hasTakenOff) {
            errorMessages.add("Erro: Chamada para move() antes de takeOff()");
        }

        // Primeira overload: move(position, number)
        if (ctx.position() != null || (ctx.IDENTIFIER(0) != null &&
                (symbolTable.containsKey(ctx.IDENTIFIER(0).getText()) &&
                        (symbolTable.get(ctx.IDENTIFIER(0).getText()).equals("Position") ||
                                symbolTable.get(ctx.IDENTIFIER(0).getText()).equals("Point"))))) {

            // Verifica o primeiro parâmetro
            if (ctx.position() != null) {
                visitPosition(ctx.position());
            } else if (ctx.IDENTIFIER(0) != null) {
                String identifier = ctx.IDENTIFIER(0).getText();
                checkVariableExists(identifier, ctx.IDENTIFIER(0).getSymbol());

                // Verifica se é um array de posições, o que seria inválido aqui
                if (positionArrays.containsKey(identifier) && positionArrays.get(identifier)) {
                    errorMessages.add("Erro: move() espera uma única posição, não um array de posições");
                }

                checkVariableType(identifier, "Position", ctx.IDENTIFIER(0).getSymbol(), true);
            }

            // Verifica o segundo parâmetro
            if (ctx.number(0) != null) {
                visitNumber(ctx.number(0));
            } else if (ctx.IDENTIFIER(1) != null) {
                String identifier = ctx.IDENTIFIER(1).getText();
                checkVariableExists(identifier, ctx.IDENTIFIER(1).getSymbol());
                checkVariableType(identifier, "Time", ctx.IDENTIFIER(1).getSymbol());
            }
        }
        // Segunda overload: move(vector, number, number)
        else if (ctx.vector() != null || (ctx.IDENTIFIER(0) != null &&
                (symbolTable.containsKey(ctx.IDENTIFIER(0).getText()) &&
                        symbolTable.get(ctx.IDENTIFIER(0).getText()).equals("Vector")))) {

            // Verifica o primeiro parâmetro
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
    public Void visitMovePathCall(DroneOneParser.MovePathCallContext ctx) {
        // Verifica se houve takeOff antes
        if (!hasTakenOff) {
            errorMessages.add("Erro: Chamada para movePath() antes de takeOff()");
        }

        // Verifica primeiro parâmetro (deve ser um array de posições)
        if (ctx.positionArray() != null) {
            visitPositionArray(ctx.positionArray());

            // Verifica se o array não está vazio
            if (ctx.positionArray().positionList().position().isEmpty()) {
                errorMessages.add("Erro: movePath() não aceita arrays vazios");
            }
        } else if (ctx.IDENTIFIER(0) != null) {
            String identifier = ctx.IDENTIFIER(0).getText();
            checkVariableExists(identifier, ctx.IDENTIFIER(0).getSymbol());

            // Verifica se a variável é do tipo correto (Position) e se é um array
            if (symbolTable.containsKey(identifier) &&
                    (symbolTable.get(identifier).equals("Position") || symbolTable.get(identifier).equals("Point"))) {

                // Verifica se a variável é um array de posições
                if (!positionArrays.containsKey(identifier) || !positionArrays.get(identifier)) {
                    errorMessages.add("Erro: movePath() espera um array de posições, mas '" +
                            identifier + "' é uma única posição");
                }
            } else {
                errorMessages.add("Erro: movePath() espera um array de posições, recebeu tipo '" +
                        symbolTable.get(identifier) + "'");
            }
        }

        // Verifica segundo parâmetro (LinearVelocity na spec do DroneTwo)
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
     * Verifica chamadas da função hoover
     */
    @Override
    public Void visitHooverCall(DroneOneParser.HooverCallContext ctx) {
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
    public Void visitLightsOnCall(DroneOneParser.LightsOnCallContext ctx) {
        // Não requer validação específica
        return null;
    }

    /**
     * Verifica chamadas da função lightsOff
     */
    @Override
    public Void visitLightsOffCall(DroneOneParser.LightsOffCallContext ctx) {
        // Não requer validação específica
        return null;
    }

    /**
     * Verifica chamadas da função blink
     */
    @Override
    public Void visitBlinkCall(DroneOneParser.BlinkCallContext ctx) {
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
        checkVariableType(variable, expectedType, token, false);
    }

    /**
     * Método auxiliar para verificar tipo de variáveis com opção para aceitar tipos alternativos
     */
    private void checkVariableType(String variable, String expectedType, Token token, boolean acceptAlternatives) {
        if (symbolTable.containsKey(variable)) {
            String actualType = symbolTable.get(variable);

            // Verifica se os tipos são compatíveis
            boolean typeMatch = actualType.equals(expectedType);

            // Se aceitar alternativas, Point e Position são considerados equivalentes
            if (acceptAlternatives &&
                    ((expectedType.equals("Position") && actualType.equals("Point")) ||
                            (expectedType.equals("Point") && actualType.equals("Position")))) {
                typeMatch = true;
            }

            if (!typeMatch) {
                errorMessages.add("Erro: Variável '" + variable + "' é do tipo '" + actualType +
                        "', mas deveria ser do tipo '" + expectedType + "' (linha " +
                        token.getLine() + ", coluna " + token.getCharPositionInLine() + ")");
            }
        }
    }

    /**
     * Método auxiliar para verificar lista de parâmetros
     */
    private void checkParameterList(List<DroneOneParser.NumberContext> numbers, List<org.antlr.v4.runtime.tree.TerminalNode> identifiers) {
        if (numbers != null) {
            for (DroneOneParser.NumberContext number : numbers) {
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
     * Método auxiliar para verificar se uma variável é um array de posições
     */
    private boolean isPositionArray(String variable) {
        return positionArrays.containsKey(variable) && positionArrays.get(variable);
    }

    /**
     * Sobrescrita do método visitPositionArray para registrar arrays na tabela
     */
    @Override
    public Void visitPositionArray(DroneOneParser.PositionArrayContext ctx) {
        // Chama o método original
        Void result = visitChildren(ctx);

        return result;
    }

    @Override
    public Void visitArithmeticExpression(DroneOneParser.ArithmeticExpressionContext ctx) {
        return visitChildren(ctx);
    }

}