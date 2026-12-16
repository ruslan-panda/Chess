package game.pieces;

import game.Move;
import game.Position;
import game.Side;

public final class Bishop extends Piece {
	public Bishop(Side side) {
		super(side, "♝");
	}

	@Override
	public boolean attacks(Position board, Move move) {
		return move.diagonal() && board.clearPath(move);
	}
}
