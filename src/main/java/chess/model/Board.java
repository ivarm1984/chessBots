package chess.model;

import java.util.Arrays;

/**
 * Immutable board position. {@link #apply(Move)} returns a new {@code Board};
 * the receiver is never mutated. Squares are indexed 0..63 (see
 * {@link Square}).
 */
public final class Board {

	private final Piece[] squares;
	private final Color sideToMove;
	private final boolean whiteKingSide;
	private final boolean whiteQueenSide;
	private final boolean blackKingSide;
	private final boolean blackQueenSide;
	private final int enPassant; // target square behind a double-pushed pawn, or -1
	private final int halfmoveClock;
	private final int fullmoveNumber;

	public Board(Piece[] squares, Color sideToMove, boolean whiteKingSide, boolean whiteQueenSide,
			boolean blackKingSide, boolean blackQueenSide, int enPassant, int halfmoveClock, int fullmoveNumber) {
		this.squares = squares;
		this.sideToMove = sideToMove;
		this.whiteKingSide = whiteKingSide;
		this.whiteQueenSide = whiteQueenSide;
		this.blackKingSide = blackKingSide;
		this.blackQueenSide = blackQueenSide;
		this.enPassant = enPassant;
		this.halfmoveClock = halfmoveClock;
		this.fullmoveNumber = fullmoveNumber;
	}

	public static final String START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

	public static Board startingPosition() {
		return fromFen(START_FEN);
	}

	public Piece pieceAt(int square) {
		return squares[square];
	}

	public Color sideToMove() {
		return sideToMove;
	}

	public int enPassant() {
		return enPassant;
	}

	public int halfmoveClock() {
		return halfmoveClock;
	}

	public int fullmoveNumber() {
		return fullmoveNumber;
	}

	public boolean canCastle(Color color, boolean kingSide) {
		if (color == Color.WHITE)
			return kingSide ? whiteKingSide : whiteQueenSide;
		return kingSide ? blackKingSide : blackQueenSide;
	}

	public int kingSquare(Color color) {
		for (int sq = 0; sq < 64; sq++) {
			Piece p = squares[sq];
			if (p != null && p.type() == PieceType.KING && p.color() == color)
				return sq;
		}
		return -1;
	}

	/** Apply a fully-formed legal (or pseudo-legal) move, returning a new board. */
	public Board apply(Move move) {
		Piece[] next = squares.clone();
		Piece moving = next[move.from()];
		boolean capture = next[move.to()] != null;

		// En passant capture: pawn moves diagonally onto the empty en-passant square.
		if (moving.type() == PieceType.PAWN && move.to() == enPassant && next[move.to()] == null) {
			int capturedSquare = Square.of(Square.file(move.to()), Square.rank(move.from()));
			next[capturedSquare] = null;
			capture = true;
		}

		next[move.to()] = move.isPromotion() ? new Piece(moving.color(), move.promotion()) : moving;
		next[move.from()] = null;

		// Castling: move the rook alongside the king.
		if (moving.type() == PieceType.KING && Math.abs(Square.file(move.to()) - Square.file(move.from())) == 2) {
			int rank = Square.rank(move.from());
			if (Square.file(move.to()) == 6) { // king side
				next[Square.of(5, rank)] = next[Square.of(7, rank)];
				next[Square.of(7, rank)] = null;
			} else { // queen side
				next[Square.of(3, rank)] = next[Square.of(0, rank)];
				next[Square.of(0, rank)] = null;
			}
		}

		boolean wk = whiteKingSide, wq = whiteQueenSide, bk = blackKingSide, bq = blackQueenSide;
		// King moved -> lose both rights for that color.
		if (moving.type() == PieceType.KING) {
			if (moving.color() == Color.WHITE) {
				wk = wq = false;
			} else {
				bk = bq = false;
			}
		}
		// A rook leaving or being captured on its home square kills that right.
		if (move.from() == Square.of(0, 0) || move.to() == Square.of(0, 0))
			wq = false;
		if (move.from() == Square.of(7, 0) || move.to() == Square.of(7, 0))
			wk = false;
		if (move.from() == Square.of(0, 7) || move.to() == Square.of(0, 7))
			bq = false;
		if (move.from() == Square.of(7, 7) || move.to() == Square.of(7, 7))
			bk = false;

		// En passant target square: set only on a pawn double push.
		int nextEnPassant = -1;
		if (moving.type() == PieceType.PAWN && Math.abs(Square.rank(move.to()) - Square.rank(move.from())) == 2) {
			nextEnPassant = Square.of(Square.file(move.from()),
					(Square.rank(move.from()) + Square.rank(move.to())) / 2);
		}

		boolean resetClock = capture || moving.type() == PieceType.PAWN;
		int nextHalfmove = resetClock ? 0 : halfmoveClock + 1;
		int nextFullmove = sideToMove == Color.BLACK ? fullmoveNumber + 1 : fullmoveNumber;

		return new Board(next, sideToMove.opponent(), wk, wq, bk, bq, nextEnPassant, nextHalfmove, nextFullmove);
	}

	// --- FEN ---------------------------------------------------------------

	public static Board fromFen(String fen) {
		String[] parts = fen.trim().split("\\s+");
		Piece[] squares = new Piece[64];
		String[] ranks = parts[0].split("/");
		for (int r = 0; r < 8; r++) {
			// FEN lists rank 8 first; our rank 0 is the bottom (white side).
			String row = ranks[7 - r];
			int file = 0;
			for (int i = 0; i < row.length(); i++) {
				char c = row.charAt(i);
				if (Character.isDigit(c)) {
					file += c - '0';
				} else {
					squares[Square.of(file, r)] = Piece.fromFenChar(c);
					file++;
				}
			}
		}

		Color side = parts[1].equals("w") ? Color.WHITE : Color.BLACK;
		String castling = parts.length > 2 ? parts[2] : "-";
		boolean wk = castling.contains("K");
		boolean wq = castling.contains("Q");
		boolean bk = castling.contains("k");
		boolean bq = castling.contains("q");
		int ep = parts.length > 3 && !parts[3].equals("-") ? Square.parse(parts[3]) : -1;
		int half = parts.length > 4 ? Integer.parseInt(parts[4]) : 0;
		int full = parts.length > 5 ? Integer.parseInt(parts[5]) : 1;

		return new Board(squares, side, wk, wq, bk, bq, ep, half, full);
	}

	public String toFen() {
		StringBuilder sb = new StringBuilder();
		for (int r = 7; r >= 0; r--) {
			int empty = 0;
			for (int f = 0; f < 8; f++) {
				Piece p = squares[Square.of(f, r)];
				if (p == null) {
					empty++;
				} else {
					if (empty > 0) {
						sb.append(empty);
						empty = 0;
					}
					sb.append(p.fenChar());
				}
			}
			if (empty > 0)
				sb.append(empty);
			if (r > 0)
				sb.append('/');
		}
		sb.append(sideToMove == Color.WHITE ? " w " : " b ");
		String castling = "" + (whiteKingSide ? "K" : "") + (whiteQueenSide ? "Q" : "") + (blackKingSide ? "k" : "")
				+ (blackQueenSide ? "q" : "");
		sb.append(castling.isEmpty() ? "-" : castling);
		sb.append(' ').append(enPassant == -1 ? "-" : Square.name(enPassant));
		sb.append(' ').append(halfmoveClock);
		sb.append(' ').append(fullmoveNumber);
		return sb.toString();
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Board b))
			return false;
		return sideToMove == b.sideToMove && whiteKingSide == b.whiteKingSide && whiteQueenSide == b.whiteQueenSide
				&& blackKingSide == b.blackKingSide && blackQueenSide == b.blackQueenSide && enPassant == b.enPassant
				&& Arrays.equals(squares, b.squares);
	}

	@Override
	public int hashCode() {
		return 31 * Arrays.hashCode(squares) + sideToMove.hashCode();
	}

	@Override
	public String toString() {
		return toFen();
	}
}
