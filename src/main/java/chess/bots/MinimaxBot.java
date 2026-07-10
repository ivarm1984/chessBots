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
 * Fixed-depth negamax search with alpha-beta pruning over {@link Evaluator}.
 * Depth 3 is a reasonable "basic" strength; higher depths cost exponentially
 * more time.
 */
public class MinimaxBot implements Bot {

	private static final int MATE = 1_000_000;

	private final String name;
	private final int depth;
	private final Random random;

	public MinimaxBot(String name) {
		this(name, 3, new Random());
	}

	public MinimaxBot(String name, int depth) {
		this(name, depth, new Random());
	}

	public MinimaxBot(String name, int depth, Random random) {
		this.name = name;
		this.depth = depth;
		this.random = random;
	}

	@Override
	public Move getMove(Board board) {
		List<Move> moves = MoveGenerator.generateLegal(board);
		Collections.shuffle(moves, random);

		Move best = null;
		int bestScore = Integer.MIN_VALUE;
		int alpha = -MATE * 2, beta = MATE * 2;
		for (Move m : moves) {
			int score = -negamax(board.apply(m), depth - 1, -beta, -alpha, 1);
			if (score > bestScore) {
				bestScore = score;
				best = m;
			}
			if (score > alpha)
				alpha = score;
		}
		return best;
	}

	private int negamax(Board board, int depth, int alpha, int beta, int ply) {
		List<Move> moves = MoveGenerator.generateLegal(board);
		if (moves.isEmpty()) {
			if (MoveGenerator.isInCheck(board, board.sideToMove()))
				return -MATE + ply; // mated; prefer slower mates against us / faster for us
			return 0; // stalemate
		}
		if (depth == 0 || board.halfmoveClock() >= 100)
			return evalForSideToMove(board);

		int best = -MATE * 2;
		for (Move m : moves) {
			int score = -negamax(board.apply(m), depth - 1, -beta, -alpha, ply + 1);
			if (score > best)
				best = score;
			if (best > alpha)
				alpha = best;
			if (alpha >= beta)
				break;
		}
		return best;
	}

	private static int evalForSideToMove(Board board) {
		int white = Evaluator.evaluate(board);
		return board.sideToMove() == Color.WHITE ? white : -white;
	}

	@Override
	public String name() {
		return name;
	}

	@Override
	public String getType() {
		return "MinimaxBot";
	}
}
