# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build (also builds the Vue frontend into src/main/resources/static)
.\gradlew build

# Run web server (UI at http://localhost:8080)
.\gradlew run

# Run all tests (excludes @Tag("slow"))
.\gradlew test

# Run a single test class
.\gradlew test --tests "chess.engine.PerftTest"

# Run the slow tests (deep perft: 4.8M-node counts)
.\gradlew slowTest

# Format code (Eclipse-style via Spotless)
.\gradlew spotlessApply

# Frontend dev server with hot reload (proxies /api to :8080)
cd frontend && npm run dev
```

## Architecture

Spring Boot backend (`chess.web.ChessApplication`) serving a Vue 3 SPA. The
frontend is built by Gradle (`buildFrontend` task) into
`src/main/resources/static` and served as static resources; `RootController`
forwards SPA routes to `index.html`.

### Engine core (`chess.model`, `chess.engine`)

- **`Board`** — immutable position. `apply(Move)` returns a *new* board and
  handles castling (moves the rook), en passant capture, promotion, castling-
  rights updates, the en-passant target square, and the halfmove/fullmove
  clocks. FEN parse/serialize via `fromFen` / `toFen`. Squares are indexed
  0..63 with `index = rank * 8 + file`, a1 = 0, h8 = 63; white advances toward
  higher ranks (see `Square`).
- **`Move`** — `record(from, to, promotion)`. Castling is a normal two-file king
  move (e1g1 etc.); `Board.apply` recognizes it. UCI string via `uci()`.
- **`MoveGenerator`** — stateless. `generatePseudoLegal` then filters moves that
  leave the mover's king in check to produce `generateLegal`. `isSquareAttacked`
  powers both check detection and castling legality.
- **`GameStatus`** — terminal detection: checkmate, stalemate, 50-move,
  insufficient material.

Move-generation correctness is guarded by **`PerftTest`** — leaf-node counts
against the canonical chessprogramming-wiki positions (starting position,
Kiwipete, en-passant/promotion positions). If you touch move generation, these
must stay green; add the deep counts (`slowTest`) before shipping engine
changes.

### Bots (`chess.api`, `chess.bots`)

Implement `chess.api.Bot`: `Move getMove(Board)` — return a legal move for the
side to move (the board always has at least one legal move when called).

- `RandomBot` — uniform random legal move.
- `GreedyBot` — one-ply material maximization (`Evaluator`).
- `MinimaxBot` — fixed-depth negamax + alpha-beta over `Evaluator`
  (material + small central-control bonus).

`BotFactory.create(type, name)` is the central registry. **When adding a bot,
add a case here AND an entry to `BotFactory.TYPES` (drives the frontend
dropdown, served via `GET /api/bots`).**

### Web (`chess.web`)

`GameService` drives one bot-vs-bot game one move at a time (step-based, like
the poker project's spectate mode). `GameController` exposes:
- `GET  /api/bots` — bot type list
- `POST /api/game/start` — body `{white, black}`, resets and returns snapshot
- `POST /api/game/next` — plays the side-to-move bot's move, returns snapshot
- `GET  /api/game/state` — current snapshot (204 if no game)
- `POST /api/game/stop` — clears the game

`GameSnapshot` carries the FEN, move list (UCI), last move, bot names/types,
side to move, check flag, and result/reason. The frontend renders the board
purely from the FEN (`ChessBoard.vue`) and auto-plays by calling `/api/game/next`
on a timer (`WatchView.vue`).

### Test style

- AssertJ assertions (`assertThat(...)`)
- No comments in tests
- Heavy/long-running tests tagged `@Tag("slow")` and excluded from `test`

## Origin

Scaffolded from the sibling `tournament sim` (poker) project — same Gradle +
Spring Boot + Vue 3 + Vite layout, `Bot`/`BotFactory` pattern, and step-based
spectate flow.
