package chess.engine;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import chess.model.Piece;
import chess.model.PieceType;
import java.util.List;

/** Terminal-state detection for a position. */
public final class GameStatus {

	private GameStatus() {
	}

	public enum Result {
		ONGOING, WHITE_WINS, BLACK_WINS, DRAW
	}

	public enum Reason {
		NONE, CHECKMATE, STALEMATE, FIFTY_MOVE, INSUFFICIENT_MATERIAL
	}

	public record Status(Result result, Reason reason) {
	}

	public static Status of(Board board) {
		List<Move> legal = MoveGenerator.generateLegal(board);
		if (legal.isEmpty()) {
			if (MoveGenerator.isInCheck(board, board.sideToMove())) {
				Result r = board.sideToMove() == Color.WHITE ? Result.BLACK_WINS : Result.WHITE_WINS;
				return new Status(r, Reason.CHECKMATE);
			}
			return new Status(Result.DRAW, Reason.STALEMATE);
		}
		if (board.halfmoveClock() >= 100)
			return new Status(Result.DRAW, Reason.FIFTY_MOVE);
		if (insufficientMaterial(board))
			return new Status(Result.DRAW, Reason.INSUFFICIENT_MATERIAL);
		return new Status(Result.ONGOING, Reason.NONE);
	}

	/** Only the clearly-dead material combinations: K vs K, K+minor vs K. */
	private static boolean insufficientMaterial(Board board) {
		int minors = 0;
		for (int sq = 0; sq < 64; sq++) {
			Piece p = board.pieceAt(sq);
			if (p == null || p.type() == PieceType.KING)
				continue;
			if (p.type() == PieceType.BISHOP || p.type() == PieceType.KNIGHT) {
				minors++;
			} else {
				return false; // pawn, rook or queen present
			}
		}
		return minors <= 1;
	}
}
