package chess.api;

import chess.model.Board;
import chess.model.Move;

public interface Bot {

	/**
	 * Choose a move for the side to move. The board always has at least one legal
	 * move when this is called.
	 */
	Move getMove(Board board);

	default String name() {
		return "";
	}

	default String getType() {
		return "";
	}
}
