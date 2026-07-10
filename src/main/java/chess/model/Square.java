package chess.model;

/**
 * Square index helpers. Squares are numbered 0..63 with a1=0, h1=7, a8=56,
 * h8=63 &mdash; i.e. {@code index = rank * 8 + file} where rank and file are
 * 0-based. White pawns advance toward higher ranks.
 */
public final class Square {

	private Square() {
	}

	public static int of(int file, int rank) {
		return rank * 8 + file;
	}

	public static int file(int square) {
		return square & 7;
	}

	public static int rank(int square) {
		return square >> 3;
	}

	public static boolean onBoard(int file, int rank) {
		return file >= 0 && file < 8 && rank >= 0 && rank < 8;
	}

	/** e.g. 12 -&gt; "e2". */
	public static String name(int square) {
		return "" + (char) ('a' + file(square)) + (char) ('1' + rank(square));
	}

	/** e.g. "e2" -&gt; 12. */
	public static int parse(String name) {
		int file = name.charAt(0) - 'a';
		int rank = name.charAt(1) - '1';
		return of(file, rank);
	}
}
