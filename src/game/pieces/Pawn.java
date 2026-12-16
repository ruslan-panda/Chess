package game.pieces;

import game.*;
import java.util.List;

public final class Pawn extends Piece {
	public Pawn(Side side) {
		super(side, "♟");
	}

	// Пешка бьёт по диагонали, а идёт прямо.
	@Override
	public boolean attacks(Position board, Move move) {
		return Math.abs(move.dx()) == 1 && move.dy() == side().step;
	}

	@Override
	public boolean canMove(Position board, Move move) {
		if (attacks(board, move)) {
			return board.at(move.to()) != null || move.to().equals(board.enPassant());
		}
		if (move.dx() != 0 || board.at(move.to()) != null) return false;
		if (move.dy() == side().step) return true;

		return move.from().y() == side().home + side().step
				&& move.dy() == 2 * side().step && board.clearPath(move);
	}

	@Override
	public List<Piece> promotions(Cell to) {
		Side side = side();
		if (to.y() != side.opposite().home) return List.of();
		return List.of(new Queen(side), new Rook(side), new Bishop(side), new Knight(side));
	}

	@Override
	public void afterMove(Position before, Move move, MoveEffects effects) {
		Cell passed = null;
		if (Math.abs(move.dy()) == 2) {
			passed = new Cell(move.from().x(), move.from().y() + side().step);
		}
		effects.pawnMoved(passed);

		// При взятии на проходе пешка соперника стоит рядом.
		if (move.to().equals(before.enPassant())) {
			effects.put(new Cell(move.to().x(), move.from().y()), null);
		}
	}
}
