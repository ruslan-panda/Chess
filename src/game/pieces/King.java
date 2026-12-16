package game.pieces;

import game.*;

public final class King extends Piece {
	public King(Side side) {
		super(side, "♚");
	}

	@Override
	public boolean attacks(Position board, Move move) {
		return Math.max(Math.abs(move.dx()), Math.abs(move.dy())) == 1;
	}

	@Override
	public boolean sameRights(Position a, Position b, Cell from) {
		if (!from.equals(new Cell(4, side().home))) return true;
		for (int x : new int[]{0, 7}) {
			Cell corner = new Cell(x, side().home);
			if (!(a.at(corner) instanceof Rook)) continue;
			if ((a.untouched(from) && a.untouched(corner)) != (b.untouched(from) && b.untouched(corner))) {
				return false;
			}
		}
		return true;
	}

	@Override
	public boolean canMove(Position board, Move move) {
		if (attacks(board, move)) return true;
		Side side = side();
		if (move.from().x() != 4 || move.from().y() != side.home
				|| move.dy() != 0 || Math.abs(move.dx()) != 2) return false;

		// Рокировка запрещена из-под шаха и через битое поле.
		Cell corner = new Cell(move.dx() > 0 ? 7 : 0, side.home);
		Cell middle = new Cell(4 + Integer.signum(move.dx()), side.home);
		return board.at(corner) instanceof Rook rook && rook.side() == side
				&& board.untouched(move.from()) && board.untouched(corner)
				&& board.clearPath(new Move(move.from(), corner))
				&& !board.attacked(move.from(), side.opposite())
				&& !board.attacked(middle, side.opposite());
	}

	@Override
	public void afterMove(Position before, Move move, MoveEffects effects) {
		if (Math.abs(move.dx()) != 2) return;
		boolean right = move.dx() > 0;
		Cell corner = new Cell(right ? 7 : 0, side().home);
		effects.put(new Cell(right ? 5 : 3, side().home), before.at(corner));
		effects.put(corner, null);
	}
}
