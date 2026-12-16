package game;

import game.pieces.Piece;

public record Move(Cell from, Cell to, Piece promotion) {
	public Move(Cell from, Cell to) {
		this(from, to, null);
	}

	public int dx() {
		return to.x() - from.x();
	}

	public int dy() {
		return to.y() - from.y();
	}

	public boolean straight() {
		return dx() == 0 || dy() == 0;
	}

	public boolean diagonal() {
		return Math.abs(dx()) == Math.abs(dy());
	}
}
