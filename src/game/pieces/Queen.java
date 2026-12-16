package game.pieces;

import game.Move;
import game.Position;
import game.Side;

public final class Queen extends Piece {
	public Queen(Side side) {
		super(side, "♛");
	}

	@Override
	public boolean attacks(Position board, Move move) {
		return (move.straight() || move.diagonal()) && board.clearPath(move);
	}
}
