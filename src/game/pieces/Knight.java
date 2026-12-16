package game.pieces;

import game.Move;
import game.Position;
import game.Side;

public final class Knight extends Piece {
	public Knight(Side side) {
		super(side, "♞");
	}

	@Override
	public boolean attacks(Position board, Move move) {
		return Math.abs(move.dx() * move.dy()) == 2;
	}
}
