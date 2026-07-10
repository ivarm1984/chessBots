package chess.model;

/**
 * A piece occupying a square. The board stores {@code null} for empty squares.
 */
public record Piece(Color color, PieceType type) {

	/** FEN letter: uppercase for white, lowercase for black. */
	public char fenChar() {
		char c = switch (type) {
			case PAWN -> 'p';
			case KNIGHT -> 'n';
			case BISHOP -> 'b';
			case ROOK -> 'r';
			case QUEEN -> 'q';
			case KING -> 'k';
		};
		return color == Color.WHITE ? Character.toUpperCase(c) : c;
	}

	public static Piece fromFenChar(char c) {
		Color color = Character.isUpperCase(c) ? Color.WHITE : Color.BLACK;
		PieceType type = switch (Character.toLowerCase(c)) {
			case 'p' -> PieceType.PAWN;
			case 'n' -> PieceType.KNIGHT;
			case 'b' -> PieceType.BISHOP;
			case 'r' -> PieceType.ROOK;
			case 'q' -> PieceType.QUEEN;
			case 'k' -> PieceType.KING;
			default -> throw new IllegalArgumentException("Bad FEN piece char: " + c);
		};
		return new Piece(color, type);
	}
}
