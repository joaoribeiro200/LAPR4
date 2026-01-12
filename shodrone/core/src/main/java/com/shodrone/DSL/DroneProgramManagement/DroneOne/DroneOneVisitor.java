// Generated from C:/Users/João Pedro Ribeiro/IdeaProjects/sem4pi-2024-2025-sem4pi_2024_2025_g22/shodrone/shodrone-dsl/src/main/resources/DroneOne.g4 by ANTLR 4.13.2
package com.shodrone.DSL.DroneProgramManagement.DroneOne;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link DroneOneParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface DroneOneVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(DroneOneParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#statement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatement(DroneOneParser.StatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#comment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComment(DroneOneParser.CommentContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#variableDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVariableDeclaration(DroneOneParser.VariableDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitType(DroneOneParser.TypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#value}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValue(DroneOneParser.ValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#position}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPosition(DroneOneParser.PositionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#vector}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVector(DroneOneParser.VectorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#positionArray}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPositionArray(DroneOneParser.PositionArrayContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#positionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPositionList(DroneOneParser.PositionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#number}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNumber(DroneOneParser.NumberContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#arithmeticExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArithmeticExpression(DroneOneParser.ArithmeticExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#term}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTerm(DroneOneParser.TermContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#factor}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFactor(DroneOneParser.FactorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#functionCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionCall(DroneOneParser.FunctionCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#takeOffCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTakeOffCall(DroneOneParser.TakeOffCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#landCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLandCall(DroneOneParser.LandCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#moveCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMoveCall(DroneOneParser.MoveCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#movePathCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMovePathCall(DroneOneParser.MovePathCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#hooverCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHooverCall(DroneOneParser.HooverCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#lightsOnCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLightsOnCall(DroneOneParser.LightsOnCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#lightsOffCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLightsOffCall(DroneOneParser.LightsOffCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneOneParser#blinkCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlinkCall(DroneOneParser.BlinkCallContext ctx);
}