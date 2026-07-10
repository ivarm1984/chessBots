package chess.bots;

import chess.api.Bot;
import chess.engine.MoveGenerator;
import chess.model.Board;
import chess.model.Move;
import java.util.List;
import java.util.Random;

/** Plays a uniformly random legal move. */
public class RandomBot implements Bot {

	private final String name;
	private final Random random;

	public RandomBot(String name) {
		this(name, new Random());
	}

	public RandomBot(String name, Random random) {
		this.name = name;
		this.random = random;
	}

	@Override
	public Move getMove(Board board) {
		List<Move> moves = MoveGenerator.generateLegal(board);
		return moves.get(random.nextInt(moves.size()));
	}

	@Override
	public String name() {
		return name;
	}

	@Override
	public String getType() {
		return "RandomBot";
	}
}
