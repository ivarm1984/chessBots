package chess.engine;

import static org.assertj.core.api.Assertions.assertThat;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import chess.model.PieceType;
import chess.model.Square;
import org.junit.jupiter.api.Test;

class BoardTest {

	@Test
	void fenRoundTrip() {
		String[] fens = {Board.START_FEN, "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1",
				"8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1",
				"rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8"};
		for (String fen : fens)
			assertThat(Board.fromFen(fen).toFen()).isEqualTo(fen);
	}

	@Test
	void doublePushSetsEnPassant() {
		Board b = Board.startingPosition().apply(new Move(Square.parse("e2"), Square.parse("e4")));
		assertThat(b.enPassant()).isEqualTo(Square.parse("e3"));
		assertThat(b.sideToMove()).isEqualTo(Color.BLACK);
	}

	@Test
	void whiteKingSideCastlingMovesRook() {
		Board b = Board.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
		Board after = b.apply(new Move(Square.parse("e1"), Square.parse("g1")));
		assertThat(after.pieceAt(Square.parse("g1")).type()).isEqualTo(PieceType.KING);
		assertThat(after.pieceAt(Square.parse("f1")).type()).isEqualTo(PieceType.ROOK);
		assertThat(after.pieceAt(Square.parse("h1"))).isNull();
		assertThat(after.canCastle(Color.WHITE, true)).isFalse();
		assertThat(after.canCastle(Color.WHITE, false)).isFalse();
	}

	@Test
	void enPassantCaptureRemovesPawn() {
		Board b = Board.fromFen("8/8/8/3pP3/8/8/8/4K2k w - d6 0 1");
		Board after = b.apply(new Move(Square.parse("e5"), Square.parse("d6")));
		assertThat(after.pieceAt(Square.parse("d6")).type()).isEqualTo(PieceType.PAWN);
		assertThat(after.pieceAt(Square.parse("d5"))).isNull();
	}

	@Test
	void promotionReplacesPawn() {
		Board b = Board.fromFen("8/P7/8/8/8/8/8/4K2k w - - 0 1");
		Board after = b.apply(new Move(Square.parse("a7"), Square.parse("a8"), PieceType.QUEEN));
		assertThat(after.pieceAt(Square.parse("a8")).type()).isEqualTo(PieceType.QUEEN);
		assertThat(after.pieceAt(Square.parse("a8")).color()).isEqualTo(Color.WHITE);
	}

	@Test
	void detectsCheckmate() {
		Board foolsMate = Board.fromFen("rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3");
		GameStatus.Status status = GameStatus.of(foolsMate);
		assertThat(status.result()).isEqualTo(GameStatus.Result.BLACK_WINS);
		assertThat(status.reason()).isEqualTo(GameStatus.Reason.CHECKMATE);
	}

	@Test
	void detectsStalemate() {
		Board b = Board.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1");
		GameStatus.Status status = GameStatus.of(b);
		assertThat(status.result()).isEqualTo(GameStatus.Result.DRAW);
		assertThat(status.reason()).isEqualTo(GameStatus.Reason.STALEMATE);
	}
}
