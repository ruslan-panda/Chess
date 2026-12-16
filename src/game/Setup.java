package game;

import game.pieces.*;
import java.util.HashMap;
import java.util.Map;

// Начальная расстановка отделена от правил игры.
public final class Setup {
	private Setup() {
	}

	public static Board standard() {
		Map<Cell, Piece> setup = new HashMap<>();
		for (Side side : Side.values()) {
			Piece[] row = {
				new Rook(side), new Knight(side), new Bishop(side), new Queen(side),
				new King(side), new Bishop(side), new Knight(side), new Rook(side)
			};
			for (int x = 0; x < 8; x++) {
				setup.put(new Cell(x, side.home), row[x]);
				setup.put(new Cell(x, side.home + side.step), new Pawn(side));
			}
		}
		return new Board(Side.WHITE, setup);
	}
}
