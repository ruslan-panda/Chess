package game;

import game.pieces.King;
import game.pieces.Piece;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Board implements Position {
	private final Piece[] cells;
	private final boolean[] changed;
	private final Side turn;
	private final Board previous;
	private final Move last;
	private Cell enPassant;
	private int quietMoves;
	private List<Move> legalMoves;

	public Board(Side turn, Map<Cell, Piece> setup) {
		this.turn = turn;
		cells = new Piece[64];
		changed = new boolean[64];
		previous = null;
		last = null;
		setup.forEach((cell, piece) -> cells[cell.index()] = piece);
	}

	// Пробный ход меняет копию. Старая позиция нужна для отмены.
	private Board(Board source, Move move) {
		previous = source;
		last = move;
		turn = source.turn.opposite();
		cells = source.cells.clone();
		changed = source.changed.clone();
		quietMoves = at(move.to()) == null ? source.quietMoves + 1 : 0;

		MoveEffects effects = new MoveEffects() {
			@Override
			public void put(Cell cell, Piece piece) {
				cells[cell.index()] = piece;
				changed[cell.index()] = true;
			}

			@Override
			public void pawnMoved(Cell passedCell) {
				quietMoves = 0;
				enPassant = passedCell;
			}
		};

		Piece piece = at(move.from());
		effects.put(move.from(), null);
		effects.put(move.to(), move.promotion() == null ? piece : move.promotion());
		piece.afterMove(source, move, effects);
	}

	@Override
	public Piece at(Cell cell) {
		return cells[cell.index()];
	}

	@Override
	public Cell enPassant() {
		return enPassant;
	}

	@Override
	public boolean untouched(Cell cell) {
		return !changed[cell.index()];
	}

	public Board previous() {
		return previous;
	}

	public Side turn() {
		return turn;
	}

	public Move last() {
		return last;
	}

	int quietMoves() {
		return quietMoves;
	}

	@Override
	public boolean attacked(Cell target, Side by) {
		for (Cell from : Cell.ALL) {
			Piece piece = at(from);
			if (piece != null && piece.side() == by && !from.equals(target)
					&& piece.attacks(this, new Move(from, target))) return true;
		}
		return false;
	}

	Cell king(Side side) {
		for (Cell cell : Cell.ALL) {
			if (at(cell) instanceof King king && king.side() == side) return cell;
		}
		throw new IllegalStateException("На доске нет короля");
	}

	public Cell checkedKing() {
		Cell cell = king(turn);
		return attacked(cell, turn.opposite()) ? cell : null;
	}

	public boolean inCheck() {
		return checkedKing() != null;
	}

	public List<Move> moves() {
		if (legalMoves != null) return legalMoves;
		List<Move> moves = new ArrayList<>();
		for (Cell from : Cell.ALL) {
			Piece piece = at(from);
			if (piece == null || piece.side() != turn) continue;

			for (Cell to : Cell.ALL) {
				Piece target = at(to);
				if (target != null && (target.side() == turn || target instanceof King)) continue;

				Move move = new Move(from, to);
				if (!piece.canMove(this, move)) continue;

				// Нельзя оставить своего короля под шахом.
				Board next = new Board(this, move);
				if (next.attacked(next.king(turn), next.turn)) continue;

				List<Piece> choices = piece.promotions(to);
				if (choices.isEmpty()) moves.add(move);
				for (Piece choice : choices) moves.add(new Move(from, to, choice));
			}
		}
		legalMoves = List.copyOf(moves);
		return legalMoves;
	}

	public Board play(Move move) {
		if (!moves().contains(move) || result() != null) {
			throw new IllegalArgumentException("Недопустимый ход");
		}
		return new Board(this, move);
	}

	public boolean canClaimDraw() {
		return quietMoves >= 100 || DrawRules.repetitions(this) >= 3;
	}

	public List<Move> drawDeclarations() {
		if (quietMoves < 7) return List.of();
		return moves().stream().filter(m -> new Board(this, m).canClaimDraw()).toList();
	}

	public String result() {
		if (moves().isEmpty()) {
			if (!inCheck()) return "Пат · ничья";
			return turn == Side.WHITE ? "Мат · победили чёрные" : "Мат · победили белые";
		}
		return DrawRules.automaticDraw(this);
	}
}
