// Generated from C:/Users/João Pedro Ribeiro/IdeaProjects/sem4pi-2024-2025-sem4pi_2024_2025_g22/shodrone/shodrone-dsl/src/main/resources/DroneTwo.g4 by ANTLR 4.13.2
package com.shodrone.DSL.DroneProgramManagement.DroneTwo;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link DroneTwoParser}.
 */
public interface DroneTwoListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(DroneTwoParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(DroneTwoParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterStatement(DroneTwoParser.StatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitStatement(DroneTwoParser.StatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#comment}.
	 * @param ctx the parse tree
	 */
	void enterComment(DroneTwoParser.CommentContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#comment}.
	 * @param ctx the parse tree
	 */
	void exitComment(DroneTwoParser.CommentContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#variableDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterVariableDeclaration(DroneTwoParser.VariableDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#variableDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitVariableDeclaration(DroneTwoParser.VariableDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#type}.
	 * @param ctx the parse tree
	 */
	void enterType(DroneTwoParser.TypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#type}.
	 * @param ctx the parse tree
	 */
	void exitType(DroneTwoParser.TypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#value}.
	 * @param ctx the parse tree
	 */
	void enterValue(DroneTwoParser.ValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#value}.
	 * @param ctx the parse tree
	 */
	void exitValue(DroneTwoParser.ValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#point}.
	 * @param ctx the parse tree
	 */
	void enterPoint(DroneTwoParser.PointContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#point}.
	 * @param ctx the parse tree
	 */
	void exitPoint(DroneTwoParser.PointContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#vector}.
	 * @param ctx the parse tree
	 */
	void enterVector(DroneTwoParser.VectorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#vector}.
	 * @param ctx the parse tree
	 */
	void exitVector(DroneTwoParser.VectorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#pointArray}.
	 * @param ctx the parse tree
	 */
	void enterPointArray(DroneTwoParser.PointArrayContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#pointArray}.
	 * @param ctx the parse tree
	 */
	void exitPointArray(DroneTwoParser.PointArrayContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#pointList}.
	 * @param ctx the parse tree
	 */
	void enterPointList(DroneTwoParser.PointListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#pointList}.
	 * @param ctx the parse tree
	 */
	void exitPointList(DroneTwoParser.PointListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#number}.
	 * @param ctx the parse tree
	 */
	void enterNumber(DroneTwoParser.NumberContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#number}.
	 * @param ctx the parse tree
	 */
	void exitNumber(DroneTwoParser.NumberContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#arithmeticExpression}.
	 * @param ctx the parse tree
	 */
	void enterArithmeticExpression(DroneTwoParser.ArithmeticExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#arithmeticExpression}.
	 * @param ctx the parse tree
	 */
	void exitArithmeticExpression(DroneTwoParser.ArithmeticExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#term}.
	 * @param ctx the parse tree
	 */
	void enterTerm(DroneTwoParser.TermContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#term}.
	 * @param ctx the parse tree
	 */
	void exitTerm(DroneTwoParser.TermContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#factor}.
	 * @param ctx the parse tree
	 */
	void enterFactor(DroneTwoParser.FactorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#factor}.
	 * @param ctx the parse tree
	 */
	void exitFactor(DroneTwoParser.FactorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#color}.
	 * @param ctx the parse tree
	 */
	void enterColor(DroneTwoParser.ColorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#color}.
	 * @param ctx the parse tree
	 */
	void exitColor(DroneTwoParser.ColorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#functionCall}.
	 * @param ctx the parse tree
	 */
	void enterFunctionCall(DroneTwoParser.FunctionCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#functionCall}.
	 * @param ctx the parse tree
	 */
	void exitFunctionCall(DroneTwoParser.FunctionCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#takeOffCall}.
	 * @param ctx the parse tree
	 */
	void enterTakeOffCall(DroneTwoParser.TakeOffCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#takeOffCall}.
	 * @param ctx the parse tree
	 */
	void exitTakeOffCall(DroneTwoParser.TakeOffCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#landCall}.
	 * @param ctx the parse tree
	 */
	void enterLandCall(DroneTwoParser.LandCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#landCall}.
	 * @param ctx the parse tree
	 */
	void exitLandCall(DroneTwoParser.LandCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#moveCall}.
	 * @param ctx the parse tree
	 */
	void enterMoveCall(DroneTwoParser.MoveCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#moveCall}.
	 * @param ctx the parse tree
	 */
	void exitMoveCall(DroneTwoParser.MoveCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#movePathCall}.
	 * @param ctx the parse tree
	 */
	void enterMovePathCall(DroneTwoParser.MovePathCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#movePathCall}.
	 * @param ctx the parse tree
	 */
	void exitMovePathCall(DroneTwoParser.MovePathCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#moveCircleCall}.
	 * @param ctx the parse tree
	 */
	void enterMoveCircleCall(DroneTwoParser.MoveCircleCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#moveCircleCall}.
	 * @param ctx the parse tree
	 */
	void exitMoveCircleCall(DroneTwoParser.MoveCircleCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#hooverCall}.
	 * @param ctx the parse tree
	 */
	void enterHooverCall(DroneTwoParser.HooverCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#hooverCall}.
	 * @param ctx the parse tree
	 */
	void exitHooverCall(DroneTwoParser.HooverCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#lightsOnCall}.
	 * @param ctx the parse tree
	 */
	void enterLightsOnCall(DroneTwoParser.LightsOnCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#lightsOnCall}.
	 * @param ctx the parse tree
	 */
	void exitLightsOnCall(DroneTwoParser.LightsOnCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneTwoParser#lightsOffCall}.
	 * @param ctx the parse tree
	 */
	void enterLightsOffCall(DroneTwoParser.LightsOffCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneTwoParser#lightsOffCall}.
	 * @param ctx the parse tree
	 */
	void exitLightsOffCall(DroneTwoParser.LightsOffCallContext ctx);
}