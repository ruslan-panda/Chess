package game.pieces;

import game.*;
import java.util.List;

public abstract class Piece {
	private final Side side;
	private final String symbol;

	protected Piece(Side side, String symbol) {
		this.side = side;
		this.symbol = symbol;
	}

	public Side side() {
		return side;
	}

	public String symbol() {
		return symbol;
	}

	public abstract boolean attacks(Position board, Move move);

	public boolean canMove(Position board, Move move) {
		return attacks(board, move);
	}

	// После возвращения на место фигура могла потерять право первого хода.
	public boolean sameRights(Position a, Position b, Cell from) {
		if (a.untouched(from) == b.untouched(from)) return true;
		for (Cell to : Cell.ALL) {
			if (from.equals(to)) continue;
			Move move = new Move(from, to);
			if (canMove(a, move) != canMove(b, move)) return false;
		}
		return true;
	}

	public List<Piece> promotions(Cell to) {
		return List.of();
	}

	// Например, при рокировке нужно передвинуть ещё и ладью.
	public void afterMove(Position before, Move move, MoveEffects effects) {
	}
}
