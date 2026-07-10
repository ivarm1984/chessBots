package chess.bots;

import chess.api.Bot;
import java.util.List;

/**
 * Central registry of bot types. When adding a new bot class, add a case here
 * and an entry to {@code BOT_TYPES} in
 * {@code frontend/src/views/WatchView.vue}.
 */
public class BotFactory {

	public static final List<String> TYPES = List.of("RandomBot", "GreedyBot", "MinimaxBot-2", "MinimaxBot-3",
			"MinimaxBot-4");

	public static Bot create(String type, String name) {
		return switch (type) {
			case "RandomBot" -> new RandomBot(name);
			case "GreedyBot" -> new GreedyBot(name);
			case "MinimaxBot", "MinimaxBot-3" -> new MinimaxBot(name, 3);
			case "MinimaxBot-2" -> new MinimaxBot(name, 2);
			case "MinimaxBot-4" -> new MinimaxBot(name, 4);
			default -> throw new IllegalArgumentException("Unknown bot type: " + type);
		};
	}
}
