package chess.bots;

import static org.assertj.core.api.Assertions.assertThat;

import chess.api.Bot;
import chess.engine.GameStatus;
import chess.engine.MoveGenerator;
import chess.model.Board;
import chess.model.Move;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class BotSmokeTest {

	@Test
	void everyBotReturnsALegalMove() {
		Board board = Board.startingPosition();
		for (String type : BotFactory.TYPES) {
			Bot bot = BotFactory.create(type, type);
			Move move = bot.getMove(board);
			assertThat(MoveGenerator.generateLegal(board)).as(type).contains(move);
		}
	}

	@Test
	void greedyBotGrabsAHangingQueen() {
		Board board = Board.fromFen("4k3/8/8/3q4/8/8/8/3QK3 w - - 0 1");
		Move move = new GreedyBot("g", new Random(1)).getMove(board);
		assertThat(move).isEqualTo(new Move(chess.model.Square.parse("d1"), chess.model.Square.parse("d5")));
	}

	@Test
	void randomGameTerminates() {
		Bot white = new RandomBot("w", new Random(1));
		Bot black = new RandomBot("b", new Random(2));
		Board board = Board.startingPosition();
		int plies = 0;
		GameStatus.Status status = GameStatus.of(board);
		while (status.result() == GameStatus.Result.ONGOING && plies < 6000) {
			Move move = (plies % 2 == 0 ? white : black).getMove(board);
			board = board.apply(move);
			status = GameStatus.of(board);
			plies++;
		}
		assertThat(status.result()).isNotEqualTo(GameStatus.Result.ONGOING);
	}

	@Test
	void minimaxFindsMateInOne() {
		Board board = Board.fromFen("6k1/5ppp/8/8/8/8/8/R3K2R w KQ - 0 1");
		Bot bot = new MinimaxBot("m", 3, new Random(1));
		Move move = bot.getMove(board);
		Board after = board.apply(move);
		List<Move> legal = MoveGenerator.generateLegal(board);
		assertThat(legal).contains(move);
		assertThat(GameStatus.of(after).reason()).isEqualTo(GameStatus.Reason.CHECKMATE);
	}
}
