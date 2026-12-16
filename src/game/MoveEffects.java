package game;

import game.pieces.Piece;

// Дополнительные действия при выполнении хода.
public interface MoveEffects {
	void put(Cell cell, Piece piece);
	void pawnMoved(Cell passedCell);
}
