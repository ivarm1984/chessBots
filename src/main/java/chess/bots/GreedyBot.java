package chess.bots;

import chess.api.Bot;
import chess.engine.MoveGenerator;
import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * One-ply greedy bot: plays the move that leaves the best immediate material
 * evaluation for its own side. Ties are broken randomly. Grabs hanging pieces
 * but has no foresight about recaptures.
 */
public class GreedyBot implements Bot {

	private final String name;
	private final Random random;

	public GreedyBot(String name) {
		this(name, new Random());
	}

	public GreedyBot(String name, Random random) {
		this.name = name;
		this.random = random;
	}

	@Override
	public Move getMove(Board board) {
		Color us = board.sideToMove();
		int sign = us == Color.WHITE ? 1 : -1;
		List<Move> moves = MoveGenerator.generateLegal(board);
		Collections.shuffle(moves, random);

		Move best = null;
		int bestScore = Integer.MIN_VALUE;
		for (Move m : moves) {
			int score = sign * Evaluator.evaluate(board.apply(m));
			if (score > bestScore) {
				bestScore = score;
				best = m;
			}
		}
		return best;
	}

	@Override
	public String name() {
		return name;
	}

	@Override
	public String getType() {
		return "GreedyBot";
	}
}
