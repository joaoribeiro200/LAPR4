// Generated from C:/Users/João Pedro Ribeiro/IdeaProjects/sem4pi-2024-2025-sem4pi_2024_2025_g22/shodrone/shodrone-dsl/src/main/resources/DroneOne.g4 by ANTLR 4.13.2
package com.shodrone.DSL.DroneProgramManagement.DroneOne;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link DroneOneParser}.
 */
public interface DroneOneListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(DroneOneParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(DroneOneParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterStatement(DroneOneParser.StatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitStatement(DroneOneParser.StatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#comment}.
	 * @param ctx the parse tree
	 */
	void enterComment(DroneOneParser.CommentContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#comment}.
	 * @param ctx the parse tree
	 */
	void exitComment(DroneOneParser.CommentContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#variableDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterVariableDeclaration(DroneOneParser.VariableDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#variableDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitVariableDeclaration(DroneOneParser.VariableDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#type}.
	 * @param ctx the parse tree
	 */
	void enterType(DroneOneParser.TypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#type}.
	 * @param ctx the parse tree
	 */
	void exitType(DroneOneParser.TypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#value}.
	 * @param ctx the parse tree
	 */
	void enterValue(DroneOneParser.ValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#value}.
	 * @param ctx the parse tree
	 */
	void exitValue(DroneOneParser.ValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#position}.
	 * @param ctx the parse tree
	 */
	void enterPosition(DroneOneParser.PositionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#position}.
	 * @param ctx the parse tree
	 */
	void exitPosition(DroneOneParser.PositionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#vector}.
	 * @param ctx the parse tree
	 */
	void enterVector(DroneOneParser.VectorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#vector}.
	 * @param ctx the parse tree
	 */
	void exitVector(DroneOneParser.VectorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#positionArray}.
	 * @param ctx the parse tree
	 */
	void enterPositionArray(DroneOneParser.PositionArrayContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#positionArray}.
	 * @param ctx the parse tree
	 */
	void exitPositionArray(DroneOneParser.PositionArrayContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#positionList}.
	 * @param ctx the parse tree
	 */
	void enterPositionList(DroneOneParser.PositionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#positionList}.
	 * @param ctx the parse tree
	 */
	void exitPositionList(DroneOneParser.PositionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#number}.
	 * @param ctx the parse tree
	 */
	void enterNumber(DroneOneParser.NumberContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#number}.
	 * @param ctx the parse tree
	 */
	void exitNumber(DroneOneParser.NumberContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#arithmeticExpression}.
	 * @param ctx the parse tree
	 */
	void enterArithmeticExpression(DroneOneParser.ArithmeticExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#arithmeticExpression}.
	 * @param ctx the parse tree
	 */
	void exitArithmeticExpression(DroneOneParser.ArithmeticExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#term}.
	 * @param ctx the parse tree
	 */
	void enterTerm(DroneOneParser.TermContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#term}.
	 * @param ctx the parse tree
	 */
	void exitTerm(DroneOneParser.TermContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#factor}.
	 * @param ctx the parse tree
	 */
	void enterFactor(DroneOneParser.FactorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#factor}.
	 * @param ctx the parse tree
	 */
	void exitFactor(DroneOneParser.FactorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#functionCall}.
	 * @param ctx the parse tree
	 */
	void enterFunctionCall(DroneOneParser.FunctionCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#functionCall}.
	 * @param ctx the parse tree
	 */
	void exitFunctionCall(DroneOneParser.FunctionCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#takeOffCall}.
	 * @param ctx the parse tree
	 */
	void enterTakeOffCall(DroneOneParser.TakeOffCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#takeOffCall}.
	 * @param ctx the parse tree
	 */
	void exitTakeOffCall(DroneOneParser.TakeOffCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#landCall}.
	 * @param ctx the parse tree
	 */
	void enterLandCall(DroneOneParser.LandCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#landCall}.
	 * @param ctx the parse tree
	 */
	void exitLandCall(DroneOneParser.LandCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#moveCall}.
	 * @param ctx the parse tree
	 */
	void enterMoveCall(DroneOneParser.MoveCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#moveCall}.
	 * @param ctx the parse tree
	 */
	void exitMoveCall(DroneOneParser.MoveCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#movePathCall}.
	 * @param ctx the parse tree
	 */
	void enterMovePathCall(DroneOneParser.MovePathCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#movePathCall}.
	 * @param ctx the parse tree
	 */
	void exitMovePathCall(DroneOneParser.MovePathCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#hooverCall}.
	 * @param ctx the parse tree
	 */
	void enterHooverCall(DroneOneParser.HooverCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#hooverCall}.
	 * @param ctx the parse tree
	 */
	void exitHooverCall(DroneOneParser.HooverCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#lightsOnCall}.
	 * @param ctx the parse tree
	 */
	void enterLightsOnCall(DroneOneParser.LightsOnCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#lightsOnCall}.
	 * @param ctx the parse tree
	 */
	void exitLightsOnCall(DroneOneParser.LightsOnCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#lightsOffCall}.
	 * @param ctx the parse tree
	 */
	void enterLightsOffCall(DroneOneParser.LightsOffCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#lightsOffCall}.
	 * @param ctx the parse tree
	 */
	void exitLightsOffCall(DroneOneParser.LightsOffCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link DroneOneParser#blinkCall}.
	 * @param ctx the parse tree
	 */
	void enterBlinkCall(DroneOneParser.BlinkCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link DroneOneParser#blinkCall}.
	 * @param ctx the parse tree
	 */
	void exitBlinkCall(DroneOneParser.BlinkCallContext ctx);
}