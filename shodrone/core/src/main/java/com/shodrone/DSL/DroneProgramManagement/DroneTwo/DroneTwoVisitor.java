// Generated from C:/Users/João Pedro Ribeiro/IdeaProjects/sem4pi-2024-2025-sem4pi_2024_2025_g22/shodrone/shodrone-dsl/src/main/resources/DroneTwo.g4 by ANTLR 4.13.2
package com.shodrone.DSL.DroneProgramManagement.DroneTwo;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link DroneTwoParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface DroneTwoVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(DroneTwoParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#statement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatement(DroneTwoParser.StatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#comment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComment(DroneTwoParser.CommentContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#variableDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVariableDeclaration(DroneTwoParser.VariableDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitType(DroneTwoParser.TypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#value}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValue(DroneTwoParser.ValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#point}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPoint(DroneTwoParser.PointContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#vector}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVector(DroneTwoParser.VectorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#pointArray}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPointArray(DroneTwoParser.PointArrayContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#pointList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPointList(DroneTwoParser.PointListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#number}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNumber(DroneTwoParser.NumberContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#arithmeticExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArithmeticExpression(DroneTwoParser.ArithmeticExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#term}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTerm(DroneTwoParser.TermContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#factor}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFactor(DroneTwoParser.FactorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#color}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitColor(DroneTwoParser.ColorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#functionCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionCall(DroneTwoParser.FunctionCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#takeOffCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTakeOffCall(DroneTwoParser.TakeOffCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#landCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLandCall(DroneTwoParser.LandCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#moveCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMoveCall(DroneTwoParser.MoveCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#movePathCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMovePathCall(DroneTwoParser.MovePathCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#moveCircleCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMoveCircleCall(DroneTwoParser.MoveCircleCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#hooverCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHooverCall(DroneTwoParser.HooverCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#lightsOnCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLightsOnCall(DroneTwoParser.LightsOnCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link DroneTwoParser#lightsOffCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLightsOffCall(DroneTwoParser.LightsOffCallContext ctx);
}