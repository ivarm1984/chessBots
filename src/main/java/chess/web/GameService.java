package chess.web;

import chess.api.Bot;
import chess.bots.BotFactory;
import chess.engine.GameStatus;
import chess.engine.MoveGenerator;
import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Drives a single bot-vs-bot game one move at a time. Step-based (like the
 * poker project's spectate mode): the frontend calls {@code next} on a timer to
 * animate the game, or steps through by hand.
 */
@Component
public class GameService {

	public record GameSnapshot(String fen, List<String> moves, String lastMove, String whiteName, String blackName,
			String whiteType, String blackType, boolean whiteToMove, String result, String reason, boolean inCheck,
			boolean gameOver) {
	}

	private Board board;
	private Bot white;
	private Bot black;
	private String whiteType;
	private String blackType;
	private final List<String> moves = new ArrayList<>();
	private String lastMove;

	public synchronized GameSnapshot start(String whiteType, String blackType) {
		this.whiteType = whiteType;
		this.blackType = blackType;
		white = BotFactory.create(whiteType, whiteType);
		black = BotFactory.create(blackType, blackType);
		board = Board.startingPosition();
		moves.clear();
		lastMove = null;
		return snapshot();
	}

	public synchronized GameSnapshot next() {
		if (board == null)
			throw new IllegalStateException("No game in progress");
		GameStatus.Status status = GameStatus.of(board);
		if (status.result() != GameStatus.Result.ONGOING)
			return snapshot();

		Bot toMove = board.sideToMove() == Color.WHITE ? white : black;
		Move move = toMove.getMove(board);
		board = board.apply(move);
		moves.add(move.uci());
		lastMove = move.uci();
		return snapshot();
	}

	public synchronized GameSnapshot state() {
		return board == null ? null : snapshot();
	}

	public synchronized void stop() {
		board = null;
	}

	private GameSnapshot snapshot() {
		GameStatus.Status status = GameStatus.of(board);
		boolean gameOver = status.result() != GameStatus.Result.ONGOING;
		boolean inCheck = MoveGenerator.isInCheck(board, board.sideToMove());
		return new GameSnapshot(board.toFen(), List.copyOf(moves), lastMove, white.name(), black.name(), whiteType,
				blackType, board.sideToMove() == Color.WHITE, status.result().name(), status.reason().name(), inCheck,
				gameOver);
	}
}
