package chess.web;

import chess.bots.BotFactory;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GameController {

	public record StartRequest(String white, String black) {
	}

	private final GameService gameService;

	public GameController(GameService gameService) {
		this.gameService = gameService;
	}

	@GetMapping("/api/bots")
	public List<String> bots() {
		return BotFactory.TYPES;
	}

	@PostMapping("/api/game/start")
	public GameService.GameSnapshot start(@RequestBody StartRequest req) {
		return gameService.start(req.white(), req.black());
	}

	@PostMapping("/api/game/next")
	public GameService.GameSnapshot next() {
		return gameService.next();
	}

	@GetMapping("/api/game/state")
	public ResponseEntity<GameService.GameSnapshot> state() {
		GameService.GameSnapshot snap = gameService.state();
		if (snap == null)
			return ResponseEntity.noContent().build();
		return ResponseEntity.ok(snap);
	}

	@PostMapping("/api/game/stop")
	public ResponseEntity<Void> stop() {
		gameService.stop();
		return ResponseEntity.ok().build();
	}
}
