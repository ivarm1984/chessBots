package chess.bots;

import chess.model.Board;
import chess.model.Color;
import chess.model.Piece;
import chess.model.Square;

/**
 * Static position evaluation in centipawns, positive = good for White. Material
 * plus a small central-control bonus so bots develop toward the center rather
 * than shuffling on the edge.
 */
public final class Evaluator {

	private Evaluator() {
	}

	public static int evaluate(Board board) {
		int score = 0;
		for (int sq = 0; sq < 64; sq++) {
			Piece p = board.pieceAt(sq);
			if (p == null)
				continue;
			int val = p.type().value * 100 + centerBonus(sq);
			score += p.color() == Color.WHITE ? val : -val;
		}
		return score;
	}

	/** 0 at the corners rising to ~12 in the four central squares. */
	private static int centerBonus(int sq) {
		int fileDist = Math.min(Square.file(sq), 7 - Square.file(sq));
		int rankDist = Math.min(Square.rank(sq), 7 - Square.rank(sq));
		return (fileDist + rankDist) * 2;
	}
}
