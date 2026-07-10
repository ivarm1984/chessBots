package chess.engine;

import static org.assertj.core.api.Assertions.assertThat;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import chess.model.Square;
import org.junit.jupiter.api.Test;

class CastlingTest {

	private static final Move WHITE_KING_SIDE = Move.fromUci("e1g1");
	private static final Move WHITE_QUEEN_SIDE = Move.fromUci("e1c1");

	private static final String BOTH_SIDES_CLEAR = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1";

	@Test
	void bothCastlesAvailableWhenClear() {
		assertThat(MoveGenerator.generateLegal(Board.fromFen(BOTH_SIDES_CLEAR))).contains(WHITE_KING_SIDE,
				WHITE_QUEEN_SIDE);
	}

	@Test
	void kingMoveClearsBothRights() {
		Board after = Board.fromFen(BOTH_SIDES_CLEAR).apply(Move.fromUci("e1d1"));
		assertThat(after.canCastle(Color.WHITE, true)).isFalse();
		assertThat(after.canCastle(Color.WHITE, false)).isFalse();
		assertThat(after.canCastle(Color.BLACK, true)).isTrue();
		assertThat(after.canCastle(Color.BLACK, false)).isTrue();
	}

	@Test
	void rookMoveClearsOnlyThatSide() {
		Board after = Board.fromFen(BOTH_SIDES_CLEAR).apply(Move.fromUci("h1g1"));
		assertThat(after.canCastle(Color.WHITE, true)).isFalse();
		assertThat(after.canCastle(Color.WHITE, false)).isTrue();
	}

	@Test
	void capturingARookOnItsHomeSquareClearsThatRight() {
		Board b = Board.fromFen("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1");
		Board after = b.apply(Move.fromUci("h8h1"));
		assertThat(after.canCastle(Color.WHITE, true)).isFalse();
		assertThat(after.canCastle(Color.WHITE, false)).isTrue();
	}

	@Test
	void noCastlingWithoutRights() {
		Board b = Board.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w kq - 0 1");
		assertThat(MoveGenerator.generateLegal(b)).doesNotContain(WHITE_KING_SIDE, WHITE_QUEEN_SIDE);
	}

	@Test
	void cannotCastleOutOfCheck() {
		Board b = Board.fromFen("r3k2r/8/8/8/8/8/4r3/R3K2R w KQkq - 0 1");
		assertThat(MoveGenerator.generateLegal(b)).doesNotContain(WHITE_KING_SIDE, WHITE_QUEEN_SIDE);
	}

	@Test
	void cannotCastleThroughAnAttackedSquare() {
		Board b = Board.fromFen("r3k2r/8/8/8/8/8/5r2/R3K2R w KQkq - 0 1");
		assertThat(MoveGenerator.generateLegal(b)).doesNotContain(WHITE_KING_SIDE).contains(WHITE_QUEEN_SIDE);
	}

	@Test
	void cannotCastleIntoAnAttackedSquare() {
		Board b = Board.fromFen("r3k2r/8/8/8/8/8/6r1/R3K2R w KQkq - 0 1");
		assertThat(MoveGenerator.generateLegal(b)).doesNotContain(WHITE_KING_SIDE).contains(WHITE_QUEEN_SIDE);
	}

	@Test
	void cannotCastleThroughAnOccupiedSquare() {
		Board b = Board.fromFen("r3k1nr/8/8/8/8/8/8/R3K1NR w KQkq - 0 1");
		assertThat(MoveGenerator.generateLegal(b)).doesNotContain(WHITE_KING_SIDE).contains(WHITE_QUEEN_SIDE);
	}

	@Test
	void queenSideAllowedEvenWhenTheBFileSquareIsAttacked() {
		Board b = Board.fromFen("1r2k3/8/8/8/8/8/8/R3K3 w Q - 0 1");
		assertThat(MoveGenerator.isSquareAttacked(b, Square.parse("b1"), Color.BLACK)).isTrue();
		assertThat(MoveGenerator.generateLegal(b)).contains(WHITE_QUEEN_SIDE);
	}

	@Test
	void castlingMovesTheRookAndUpdatesTheKing() {
		Board after = Board.fromFen(BOTH_SIDES_CLEAR).apply(WHITE_KING_SIDE);
		assertThat(after.pieceAt(Square.parse("g1")).type()).isEqualTo(chess.model.PieceType.KING);
		assertThat(after.pieceAt(Square.parse("f1")).type()).isEqualTo(chess.model.PieceType.ROOK);
		assertThat(after.pieceAt(Square.parse("e1"))).isNull();
		assertThat(after.pieceAt(Square.parse("h1"))).isNull();
	}
}
