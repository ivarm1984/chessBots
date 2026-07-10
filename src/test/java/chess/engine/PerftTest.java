package chess.engine;

import static org.assertj.core.api.Assertions.assertThat;

import chess.model.Board;
import chess.model.Move;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Perft (performance test) counts leaf nodes of the legal move tree to a fixed
 * depth. The reference counts below are the canonical values from the
 * chessprogramming wiki; any bug in move generation, castling, en passant or
 * promotion shifts them. This is the primary correctness guarantee for the
 * engine.
 */
class PerftTest {

	private static long perft(Board board, int depth) {
		if (depth == 0)
			return 1;
		List<Move> moves = MoveGenerator.generateLegal(board);
		if (depth == 1)
			return moves.size();
		long nodes = 0;
		for (Move m : moves)
			nodes += perft(board.apply(m), depth - 1);
		return nodes;
	}

	private static final String KIWIPETE = "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";
	private static final String POS3 = "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1";
	private static final String POS4 = "r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1";
	private static final String POS5 = "rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8";

	@Test
	void startingPosition() {
		Board b = Board.startingPosition();
		assertThat(perft(b, 1)).isEqualTo(20);
		assertThat(perft(b, 2)).isEqualTo(400);
		assertThat(perft(b, 3)).isEqualTo(8902);
	}

	@Test
	void kiwipete() {
		Board b = Board.fromFen(KIWIPETE);
		assertThat(perft(b, 1)).isEqualTo(48);
		assertThat(perft(b, 2)).isEqualTo(2039);
	}

	@Test
	void position3EnPassant() {
		Board b = Board.fromFen(POS3);
		assertThat(perft(b, 1)).isEqualTo(14);
		assertThat(perft(b, 2)).isEqualTo(191);
		assertThat(perft(b, 3)).isEqualTo(2812);
	}

	@Test
	void position4Promotions() {
		Board b = Board.fromFen(POS4);
		assertThat(perft(b, 1)).isEqualTo(6);
		assertThat(perft(b, 2)).isEqualTo(264);
		assertThat(perft(b, 3)).isEqualTo(9467);
	}

	@Test
	void position5() {
		Board b = Board.fromFen(POS5);
		assertThat(perft(b, 1)).isEqualTo(44);
		assertThat(perft(b, 2)).isEqualTo(1486);
	}

	@Test
	@Tag("slow")
	void deepPerft() {
		assertThat(perft(Board.startingPosition(), 4)).isEqualTo(197281);
		assertThat(perft(Board.startingPosition(), 5)).isEqualTo(4865609);
		assertThat(perft(Board.fromFen(KIWIPETE), 3)).isEqualTo(97862);
		assertThat(perft(Board.fromFen(POS3), 4)).isEqualTo(43238);
		assertThat(perft(Board.fromFen(POS5), 3)).isEqualTo(62379);
	}
}
