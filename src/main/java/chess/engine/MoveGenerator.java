package chess.engine;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import chess.model.Piece;
import chess.model.PieceType;
import chess.model.Square;
import java.util.ArrayList;
import java.util.List;

/**
 * Legal move generation and attack detection. Stateless &mdash; every method
 * takes the position it operates on.
 */
public final class MoveGenerator {

	private MoveGenerator() {
	}

	private static final int[][] KNIGHT_OFFSETS = {{1, 2}, {2, 1}, {2, -1}, {1, -2}, {-1, -2}, {-2, -1}, {-2, 1},
			{-1, 2}};
	private static final int[][] KING_OFFSETS = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};
	private static final int[][] BISHOP_DIRS = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
	private static final int[][] ROOK_DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	/** All fully legal moves for the side to move. */
	public static List<Move> generateLegal(Board board) {
		Color us = board.sideToMove();
		List<Move> pseudo = generatePseudoLegal(board);
		List<Move> legal = new ArrayList<>(pseudo.size());
		for (Move m : pseudo) {
			Board after = board.apply(m);
			if (!isSquareAttacked(after, after.kingSquare(us), us.opponent()))
				legal.add(m);
		}
		return legal;
	}

	public static boolean isInCheck(Board board, Color color) {
		return isSquareAttacked(board, board.kingSquare(color), color.opponent());
	}

	/** True if {@code square} is attacked by any piece of {@code byColor}. */
	public static boolean isSquareAttacked(Board board, int square, Color byColor) {
		int file = Square.file(square);
		int rank = Square.rank(square);

		// Pawns. A byColor pawn attacks "square" from one rank toward its own side.
		int pawnRank = byColor == Color.WHITE ? rank - 1 : rank + 1;
		for (int df : new int[]{-1, 1}) {
			if (Square.onBoard(file + df, pawnRank)) {
				Piece p = board.pieceAt(Square.of(file + df, pawnRank));
				if (p != null && p.color() == byColor && p.type() == PieceType.PAWN)
					return true;
			}
		}

		// Knights.
		for (int[] o : KNIGHT_OFFSETS) {
			if (Square.onBoard(file + o[0], rank + o[1])) {
				Piece p = board.pieceAt(Square.of(file + o[0], rank + o[1]));
				if (p != null && p.color() == byColor && p.type() == PieceType.KNIGHT)
					return true;
			}
		}

		// King.
		for (int[] o : KING_OFFSETS) {
			if (Square.onBoard(file + o[0], rank + o[1])) {
				Piece p = board.pieceAt(Square.of(file + o[0], rank + o[1]));
				if (p != null && p.color() == byColor && p.type() == PieceType.KING)
					return true;
			}
		}

		// Sliding pieces.
		if (raysHit(board, file, rank, byColor, BISHOP_DIRS, PieceType.BISHOP))
			return true;
		if (raysHit(board, file, rank, byColor, ROOK_DIRS, PieceType.ROOK))
			return true;

		return false;
	}

	private static boolean raysHit(Board board, int file, int rank, Color byColor, int[][] dirs, PieceType slider) {
		for (int[] d : dirs) {
			int f = file + d[0], r = rank + d[1];
			while (Square.onBoard(f, r)) {
				Piece p = board.pieceAt(Square.of(f, r));
				if (p != null) {
					if (p.color() == byColor && (p.type() == slider || p.type() == PieceType.QUEEN))
						return true;
					break;
				}
				f += d[0];
				r += d[1];
			}
		}
		return false;
	}

	private static List<Move> generatePseudoLegal(Board board) {
		Color us = board.sideToMove();
		List<Move> moves = new ArrayList<>(48);
		for (int sq = 0; sq < 64; sq++) {
			Piece p = board.pieceAt(sq);
			if (p == null || p.color() != us)
				continue;
			switch (p.type()) {
				case PAWN -> pawnMoves(board, sq, us, moves);
				case KNIGHT -> stepMoves(board, sq, us, KNIGHT_OFFSETS, moves);
				case KING -> {
					stepMoves(board, sq, us, KING_OFFSETS, moves);
					castlingMoves(board, sq, us, moves);
				}
				case BISHOP -> slideMoves(board, sq, us, BISHOP_DIRS, moves);
				case ROOK -> slideMoves(board, sq, us, ROOK_DIRS, moves);
				case QUEEN -> {
					slideMoves(board, sq, us, BISHOP_DIRS, moves);
					slideMoves(board, sq, us, ROOK_DIRS, moves);
				}
			}
		}
		return moves;
	}

	private static void pawnMoves(Board board, int from, Color us, List<Move> moves) {
		int file = Square.file(from);
		int rank = Square.rank(from);
		int dir = us == Color.WHITE ? 1 : -1;
		int startRank = us == Color.WHITE ? 1 : 6;
		int promoRank = us == Color.WHITE ? 7 : 0;

		// Single push.
		int oneRank = rank + dir;
		if (Square.onBoard(file, oneRank) && board.pieceAt(Square.of(file, oneRank)) == null) {
			addPawnMove(from, Square.of(file, oneRank), oneRank == promoRank, moves);
			// Double push.
			if (rank == startRank && board.pieceAt(Square.of(file, rank + 2 * dir)) == null) {
				moves.add(new Move(from, Square.of(file, rank + 2 * dir)));
			}
		}

		// Captures (including en passant).
		for (int df : new int[]{-1, 1}) {
			int cf = file + df;
			int cr = rank + dir;
			if (!Square.onBoard(cf, cr))
				continue;
			int target = Square.of(cf, cr);
			Piece cap = board.pieceAt(target);
			if (cap != null && cap.color() != us) {
				addPawnMove(from, target, cr == promoRank, moves);
			} else if (target == board.enPassant() && cap == null) {
				moves.add(new Move(from, target));
			}
		}
	}

	private static void addPawnMove(int from, int to, boolean promotion, List<Move> moves) {
		if (promotion) {
			moves.add(new Move(from, to, PieceType.QUEEN));
			moves.add(new Move(from, to, PieceType.ROOK));
			moves.add(new Move(from, to, PieceType.BISHOP));
			moves.add(new Move(from, to, PieceType.KNIGHT));
		} else {
			moves.add(new Move(from, to));
		}
	}

	private static void stepMoves(Board board, int from, Color us, int[][] offsets, List<Move> moves) {
		int file = Square.file(from), rank = Square.rank(from);
		for (int[] o : offsets) {
			int f = file + o[0], r = rank + o[1];
			if (!Square.onBoard(f, r))
				continue;
			Piece p = board.pieceAt(Square.of(f, r));
			if (p == null || p.color() != us)
				moves.add(new Move(from, Square.of(f, r)));
		}
	}

	private static void slideMoves(Board board, int from, Color us, int[][] dirs, List<Move> moves) {
		int file = Square.file(from), rank = Square.rank(from);
		for (int[] d : dirs) {
			int f = file + d[0], r = rank + d[1];
			while (Square.onBoard(f, r)) {
				int to = Square.of(f, r);
				Piece p = board.pieceAt(to);
				if (p == null) {
					moves.add(new Move(from, to));
				} else {
					if (p.color() != us)
						moves.add(new Move(from, to));
					break;
				}
				f += d[0];
				r += d[1];
			}
		}
	}

	private static void castlingMoves(Board board, int from, Color us, List<Move> moves) {
		int rank = us == Color.WHITE ? 0 : 7;
		if (from != Square.of(4, rank))
			return;
		if (isSquareAttacked(board, from, us.opponent()))
			return; // cannot castle out of check

		// King side: squares f, g empty; king does not pass through attack.
		if (board.canCastle(us, true) && board.pieceAt(Square.of(5, rank)) == null
				&& board.pieceAt(Square.of(6, rank)) == null
				&& !isSquareAttacked(board, Square.of(5, rank), us.opponent())
				&& !isSquareAttacked(board, Square.of(6, rank), us.opponent())) {
			moves.add(new Move(from, Square.of(6, rank)));
		}

		// Queen side: squares d, c, b empty; king does not pass through attack on d, c.
		if (board.canCastle(us, false) && board.pieceAt(Square.of(3, rank)) == null
				&& board.pieceAt(Square.of(2, rank)) == null && board.pieceAt(Square.of(1, rank)) == null
				&& !isSquareAttacked(board, Square.of(3, rank), us.opponent())
				&& !isSquareAttacked(board, Square.of(2, rank), us.opponent())) {
			moves.add(new Move(from, Square.of(2, rank)));
		}
	}
}
