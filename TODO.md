# Roadmap

The plan: climb a **10-bot escalation ladder**, each bot beating the last, from
random moves up to a neural net + search "final boss." Improve slowly — one
rung at a time, each new bot validated by beating the previous ones in a match.

## Current status

| # | Ladder bot            | Class in `chess.bots`        | Status |
|---|-----------------------|------------------------------|--------|
| 1 | Chaos Monkey          | `RandomBot`                  | ✅ done |
| 2 | The Materialist       | `GreedyBot` (1-ply material) | ✅ done |
| 3 | Minimax Tactician     | `MinimaxBot` (negamax + α-β) | ✅ done |

`MinimaxBot` already carries alpha-beta pruning and a small central-control
bonus in `Evaluator`, so it reaches slightly into Tiers 4–5. Depths 2/3/4 are
exposed as `MinimaxBot-2/-3/-4`.

Infrastructure in place: perft-verified move generator (castling, en passant,
promotion, draws), `Bot` interface, `BotFactory`, step-based bot-vs-bot
`GameService`, and a Vue "Watch a Match" UI.

---

## Tiers 1–3 — Code-based novices (done)

- [x] **Bot 1 — Chaos Monkey**: random legal move.
- [x] **Bot 2 — The Materialist**: 1-ply material eval (P1 N3 B3 R5 Q9).
- [x] **Bot 3 — Minimax Tactician**: 2–3 ply minimax, opponent plays best reply.

## Tiers 4–6 — Heuristic masters

- [ ] **Bot 4 — The Strategist**: real **piece-square tables** (knights toward
  the center, advanced/passed pawns, king safety in the opening) — replace the
  placeholder `centerBonus` in `Evaluator` with per-piece PSTs. Consider a
  tapered eval (separate middlegame/endgame tables).
- [ ] **Bot 5 — The Deep Thinker**: push search depth to 5–6 ply in the same
  time budget. Needs, roughly in order:
  - [ ] Move ordering (MVV-LVA for captures, killer/history heuristics)
  - [ ] Quiescence search (extend on captures to kill the horizon effect)
  - [ ] Iterative deepening + a per-move time budget
  - [ ] Transposition table (Zobrist hashing on `Board`)
- [ ] **Bot 6 — The Opening Book Bot**: Bot 5's search wired to a book of
  grandmaster openings (e.g. a Polyglot `.bin`, or a small curated set keyed by
  Zobrist hash). Falls back to search once out of book.

## Tiers 7–10 — The AI evolution

- [ ] **Bot 7 — The Evaluation Predictor**: train a small model (linear /
  shallow NN) to predict "who's winning" from board features, learned from
  millions of grandmaster positions. Swap it in as the leaf eval.
  - [ ] Data pipeline: parse PGN → (position features, result/eval) samples
  - [ ] Feature encoding for a board (piece bitboards / one-hot planes)
- [ ] **Bot 8 — The "Flawed" Neural Net**: AlphaZero-style deep net, but
  deliberately under-trained or node-capped — brilliant intuition, tactical
  blunders. Good for a "human-like" opponent tier.
- [ ] **Bot 9 — The Specialized Personality**: train on one player's games
  (aggressive Tal vs. defensive Petrosian) to get a distinct style.
- [ ] **Bot 10 — The Unshackled Engine**: full NN eval + MCTS (or deep α-β) at
  max budget. The final boss.

---

## Cross-cutting engine work (unlocks the higher tiers)

- [ ] **Zobrist hashing** on `Board` (needed for transposition table + book +
  repetition detection).
- [ ] **Threefold-repetition** and proper draw-claim handling (currently only
  50-move + insufficient material).
- [ ] **Perf**: the immutable `Board.apply` clones a 64-array each node. Fine to
  ~depth 4; for depth 5–6 + search, add make/unmake or bitboards.
- [ ] **Bot-vs-bot tournament runner** + Elo/rating so each new rung can be
  proven to beat the previous ones (mirror the poker project's batch sim).
- [ ] **Human-vs-bot** mode in the UI (click-to-move, legal-move highlighting).

(Surfacing the engine's evaluation in the UI lives in **Analysis & insight**
below.)

---

## Analysis & insight (beyond the bots)

An **analysis layer** that narrates a game by surfacing what the search already
computes — run independently of the two playing bots, on every position.

- [ ] **Advantage bar** beside the board showing who stands better. Drive it
  from a **search-based** evaluation (a fixed-depth search used purely as an
  analyzer), *not* the crude static material eval — the static number misreads
  tactics (e.g. "up a pawn" while getting mated). Format in pawns (`+2.5`,
  `-1.3`) and render a forced mate as `M3` rather than a huge number.
- [ ] **Evaluation-over-time chart** — a small line/sparkline of eval vs. move
  number for the whole game. Blunders show up as a cliff in the line, which is
  exactly what makes a weak bot's loss legible.
- [ ] **Move-quality markers** — derive an inaccuracy / mistake / blunder tag
  (and a "strong move" tag) from the eval swing between consecutive positions.
- [ ] **Principal variation** — show the best line the analyzer expects from the
  current position (the search already produces it).
- [ ] **Candidate moves** — the top few moves with their evals, so you can see
  *why* a bot's choice was strong or weak versus the best available.
- [ ] **Average centipawn loss per bot** as a strength metric — pairs with the
  tournament runner (a lower average loss = a stronger rung).

Board overlays and telemetry:

- [ ] Overlays: arrows for the last move / main threat, highlight the side in
  check, mark hanging (attacked-and-undefended) pieces, square-control heatmap.
- [ ] Engine telemetry in the UI: nodes searched, depth reached, time per move.

Game utilities:

- [ ] Export **PGN**, load a position from **FEN**, flip the board, take back a
  move.

Implementation sketch: add an `Analyzer` (returns score + principal variation +
mate flag from a fixed-depth search), extend `GameSnapshot` with
`eval` / `pv` / `mate`, and render the advantage bar + chart in `WatchView`.

---

## Beyond chess — other games to grow bots on

The `Bot` + move-generator + `GameService` split should generalize. Each of
these is a self-contained arena for the same laddering exercise; ordered here
roughly easiest-first.

- [ ] **Breakthrough** (standard board, two rows of pawns; first pawn to the far
  rank wins). ~10 lines of rules; easy eval ("how advanced are my pawns"), hard
  to defend a coordinated breakthrough. The natural *next* game after chess.
- [ ] **Othello / Reversi** (8×8, flip trapped discs). The "evaluation trap":
  greedy flipping loses; corners/edges and mobility dominate — a pure lesson in
  positional evaluation tables (Tiers 4–5).
- [ ] **Quoridor** (9×9, move your pawn or drop a wall; never fully block the
  opponent). Needs A*/Dijkstra pathfinding every turn to score wall placements.
- [ ] **Connect6** (19×19, place 2 stones per turn, 6-in-a-row). Huge branching
  factor — a playground for MCTS + neural nets (Tiers 8–10).

---

## Near-term next steps (suggested order)

1. Piece-square tables in `Evaluator` → ship **Bot 4 (Strategist)**.
2. Analysis layer: `Analyzer` + advantage bar + eval-over-time chart in the
   Watch UI (reuses existing search; most visible upgrade beyond the bots).
3. Bot-vs-bot tournament runner + win-rate table, so improvements are provable.
4. Move ordering + quiescence + iterative deepening → **Bot 5 (Deep Thinker)**.
5. Zobrist hashing → transposition table, then the opening book → **Bot 6**.
6. Then decide: start the ML track (Bot 7), or branch into **Breakthrough** to
   re-run Tiers 1–5 on a simpler game.
