package game;

import game.pieces.Piece;

// При проверке хода фигура может только читать позицию.
public interface Position {
	Piece at(Cell cell);
	Cell enPassant();
	boolean untouched(Cell cell);
	boolean attacked(Cell cell, Side by);

	default boolean clearPath(Move move) {
		int dx = Integer.signum(move.dx());
		int dy = Integer.signum(move.dy());
		int distance = Math.max(Math.abs(move.dx()), Math.abs(move.dy()));

		for (int i = 1; i < distance; i++) {
			Cell cell = new Cell(move.from().x() + i * dx, move.from().y() + i * dy);
			if (at(cell) != null) return false;
		}
		return true;
	}
}
