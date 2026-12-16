package game;

import game.pieces.*;
import java.util.ArrayDeque;
import java.util.Objects;

final class DrawRules {
	private DrawRules() {
	}

	static String automaticDraw(Board board) {
		if (insufficientMaterial(board) || lockedPawns(board)) return "Ничья · мат невозможен";
		if (board.quietMoves() >= 150) return "Ничья · правило 75 ходов";
		if (repetitions(board) >= 5) return "Ничья · пятикратное повторение";
		return null;
	}

	private static boolean insufficientMaterial(Position board) {
		int knights = 0;
		int bishops = 0;
		int color = -1;
		for (Cell cell : Cell.ALL) {
			Piece piece = board.at(cell);
			if (piece == null || piece instanceof King) continue;
			if (piece instanceof Knight) {
				knights++;
			} else if (piece instanceof Bishop) {
				int squareColor = (cell.x() + cell.y()) % 2;
				if (color != -1 && color != squareColor) return false;
				color = squareColor;
				bishops++;
			} else {
				return false;
			}
		}
		return knights == 0 || (knights == 1 && bishops == 0);
	}

	private static boolean pawnAttacks(Position board, Cell target, Side by) {
		for (Cell from : Cell.ALL) {
			if (board.at(from) instanceof Pawn pawn && pawn.side() == by
					&& pawn.attacks(board, new Move(from, target))) return true;
		}
		return false;
	}

	// Проверяем, может ли король обойти цепь неподвижных пешек.
	private static boolean canReachPawn(Board board, Side side) {
		Cell start = board.king(side);
		boolean[] visited = new boolean[64];
		ArrayDeque<Cell> queue = new ArrayDeque<>();
		queue.add(start);
		visited[start.index()] = true;
		while (!queue.isEmpty()) {
			Cell from = queue.removeFirst();
			for (Cell to : Cell.ALL) {
				if (visited[to.index()] || !board.at(start).attacks(board, new Move(from, to))) continue;
				visited[to.index()] = true;
				if (pawnAttacks(board, to, side.opposite())) continue;
				if (board.at(to) instanceof Pawn pawn) {
					if (pawn.side() != side) return true;
				} else {
					queue.add(to);
				}
			}
		}
		return false;
	}

	private static boolean lockedPawns(Board board) {
		for (Cell cell : Cell.ALL) {
			Piece piece = board.at(cell);
			if (piece == null || piece instanceof King) continue;
			if (!(piece instanceof Pawn)) return false;
			Cell ahead = new Cell(cell.x(), cell.y() + piece.side().step);
			if (!(board.at(ahead) instanceof Pawn) || pawnAttacks(board, cell, piece.side().opposite())) return false;
		}
		return !canReachPawn(board, Side.WHITE) && !canReachPawn(board, Side.BLACK);
	}

	private static Cell possibleEnPassant(Board board) {
		if (board.enPassant() == null) return null;
		for (Move move : board.moves()) {
			if (move.to().equals(board.enPassant()) && board.at(move.from()) instanceof Pawn) return move.to();
		}
		return null;
	}

	// Для повторения позиции должны совпадать и права на особые ходы.
	private static boolean samePosition(Board board, Board other) {
		if (board.turn() != other.turn()) return false;
		for (Cell cell : Cell.ALL) {
			Piece a = board.at(cell);
			Piece b = other.at(cell);
			if (a == null && b == null) continue;
			if (a == null || b == null || a.side() != b.side() || a.getClass() != b.getClass()) return false;
			if (!a.sameRights(board, other, cell)) return false;
		}
		return Objects.equals(possibleEnPassant(board), possibleEnPassant(other));
	}

	static int repetitions(Board board) {
		int count = 1;
		Board past = board;
		while (past.quietMoves() >= 2) {
			past = past.previous().previous();
			if (samePosition(board, past)) count++;
		}
		return count;
	}
}
