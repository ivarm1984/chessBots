# Chess Bots

A Spring Boot + Vue 3 playground for chess bots. Includes a from-scratch move
generator (perft-verified), a few basic bots, and a web UI to watch them play.

Scaffolded from the sibling `tournament sim` (poker) project, reusing its
Gradle + Spring Boot + Vite layout and `Bot` / `BotFactory` conventions.

## Quick start

```bash
# Run everything (builds the Vue frontend, starts the server on :8080)
./gradlew run
# open http://localhost:8080

# Frontend hot-reload during development (backend must be running on :8080)
cd frontend && npm run dev
```

## Bots

| Bot          | Strategy                                                    |
|--------------|-------------------------------------------------------------|
| `RandomBot`  | Uniform random legal move.                                  |
| `GreedyBot`  | One-ply material maximization — grabs hanging pieces.       |
| `MinimaxBot` | Depth-limited negamax + alpha-beta (`-2`, `-3`, `-4`).      |

Add a bot: implement `chess.api.Bot`, register it in `chess.bots.BotFactory`
(both the `create` switch and the `TYPES` list). It then shows up in the
Watch-a-Match dropdowns automatically.

## Engine

Immutable `Board` with FEN support, full legal move generation (castling, en
passant, promotion, check/checkmate/stalemate, 50-move & insufficient-material
draws). Correctness is pinned by `PerftTest` against the standard
chessprogramming-wiki node counts. Run the deep counts with:

```bash
./gradlew slowTest
```

## Layout

```
src/main/java/chess/
  model/    Board, Move, Piece, Square, Color, PieceType
  engine/   MoveGenerator, GameStatus
  api/      Bot
  bots/     RandomBot, GreedyBot, MinimaxBot, Evaluator, BotFactory
  web/      ChessApplication, GameController, GameService, RootController
frontend/   Vue 3 + Vite SPA (ChessBoard.vue, WatchView.vue)
```

## License

[MIT](LICENSE) © Ivar Mällas
