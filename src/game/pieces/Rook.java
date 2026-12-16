package game.pieces;

import game.Move;
import game.Position;
import game.Side;

public final class Rook extends Piece {
	public Rook(Side side) {
		super(side, "♜");
	}

	@Override
	public boolean attacks(Position board, Move move) {
		return move.straight() && board.clearPath(move);
	}
}
