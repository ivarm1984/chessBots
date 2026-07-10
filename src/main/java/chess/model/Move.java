package chess.model;

/**
 * An immutable move. {@code promotion} is non-null only for pawn promotions.
 * Castling is encoded as a normal king move of two files (e1g1, e1c1, ...);
 * {@link chess.engine.MoveGenerator} and {@link Board#apply} recognize it.
 */
public record Move(int from, int to, PieceType promotion) {

	public Move(int from, int to) {
		this(from, to, null);
	}

	public boolean isPromotion() {
		return promotion != null;
	}

	/** Long algebraic notation, e.g. "e2e4" or "e7e8q". */
	public String uci() {
		String s = Square.name(from) + Square.name(to);
		if (promotion != null) {
			s += Character.toLowerCase(new Piece(Color.WHITE, promotion).fenChar());
		}
		return s;
	}

	public static Move fromUci(String uci) {
		int from = Square.parse(uci.substring(0, 2));
		int to = Square.parse(uci.substring(2, 4));
		PieceType promo = null;
		if (uci.length() > 4) {
			promo = Piece.fromFenChar(uci.charAt(4)).type();
		}
		return new Move(from, to, promo);
	}

	@Override
	public String toString() {
		return uci();
	}
}
