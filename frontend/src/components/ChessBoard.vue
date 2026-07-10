<template>
  <div class="board">
    <div v-for="sq in squares" :key="sq.name" class="square" :class="{
        light: sq.light,
        dark: !sq.light,
        highlight: sq.highlight,
      }">
      <span v-if="sq.glyph" class="piece" :class="sq.white ? 'white-piece' : 'black-piece'">{{ sq.glyph }}</span>
      <span v-if="sq.file0" class="coord rank-coord">{{ sq.rankLabel }}</span>
      <span v-if="sq.rank0" class="coord file-coord">{{ sq.fileLabel }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  fen: { type: String, default: 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1' },
  lastMove: { type: String, default: null },
})

const GLYPHS = {
  P: '♙', N: '♘', B: '♗', R: '♖', Q: '♕', K: '♔',
  p: '♟', n: '♞', b: '♝', r: '♜', q: '♛', k: '♚',
}

// Parse the piece-placement field of the FEN into a rank-8-first grid.
function parseFen(fen) {
  const rows = fen.split(' ')[0].split('/')
  const grid = []
  for (const row of rows) {
    const cells = []
    for (const c of row) {
      if (/\d/.test(c)) {
        for (let i = 0; i < Number(c); i++) cells.push(null)
      } else {
        cells.push(c)
      }
    }
    grid.push(cells)
  }
  return grid // grid[0] is rank 8
}

const highlightSquares = computed(() => {
  if (!props.lastMove) return new Set()
  return new Set([props.lastMove.slice(0, 2), props.lastMove.slice(2, 4)])
})

const squares = computed(() => {
  const grid = parseFen(props.fen)
  const out = []
  for (let r = 7; r >= 0; r--) {       // rank 8 (index 0) rendered first
    for (let f = 0; f < 8; f++) {
      const piece = grid[7 - r][f]
      const name = String.fromCharCode(97 + f) + (r + 1)
      out.push({
        name,
        glyph: piece ? GLYPHS[piece] : null,
        white: piece ? piece === piece.toUpperCase() : false,
        light: (f + r) % 2 === 1,
        highlight: highlightSquares.value.has(name),
        file0: f === 0,
        rank0: r === 0,
        rankLabel: r + 1,
        fileLabel: String.fromCharCode(97 + f),
      })
    }
  }
  return out
})
</script>

<style scoped>
.board {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  grid-template-rows: repeat(8, 1fr);
  width: min(80vw, 560px);
  aspect-ratio: 1;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.5);
  user-select: none;
}

.square {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  aspect-ratio: 1;
}

.light { background: #b9c4d4; }
.dark { background: #5a6b85; }

.highlight { background: #b7c85a; }
.highlight.dark { background: #8a9a3f; }

.piece {
  font-size: min(9vw, 62px);
  line-height: 1;
  font-family: 'Segoe UI Symbol', 'Noto Sans Symbols 2', 'Apple Symbols', 'DejaVu Sans', sans-serif;
}

.white-piece {
  color: #fbfbfb;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.55);
}

.black-piece {
  color: #16181d;
  text-shadow: 0 1px 1px rgba(255, 255, 255, 0.15);
}

.coord {
  position: absolute;
  font-size: 0.62rem;
  font-weight: 700;
  color: rgba(0, 0, 0, 0.4);
}

.rank-coord { top: 2px; left: 3px; }
.file-coord { bottom: 1px; right: 4px; }
</style>
