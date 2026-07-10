<template>
  <div class="page">
    <header class="top">
      <RouterLink to="/" class="back">&larr; Home</RouterLink>
      <h1>Watch a Match</h1>
    </header>

    <div class="layout">
      <section class="board-col">
        <div class="player black-tag" :class="{ active: snapshot && snapshot.whiteToMove === false && !gameOver }">
          {{ snapshot ? snapshot.blackType : blackType }} &mdash; Black
        </div>

        <ChessBoard :fen="fen" :lastMove="snapshot ? snapshot.lastMove : null" />

        <div class="player white-tag" :class="{ active: snapshot && snapshot.whiteToMove && !gameOver }">
          {{ snapshot ? snapshot.whiteType : whiteType }} &mdash; White
        </div>
      </section>

      <section class="panel">
        <div class="controls">
          <label>
            White
            <select v-model="whiteType" :disabled="running">
              <option v-for="b in bots" :key="b" :value="b">{{ b }}</option>
            </select>
          </label>
          <label>
            Black
            <select v-model="blackType" :disabled="running">
              <option v-for="b in bots" :key="b" :value="b">{{ b }}</option>
            </select>
          </label>

          <div class="buttons">
            <button class="primary" @click="start">New Game</button>
            <button @click="step" :disabled="!snapshot || gameOver || autoplay">Step</button>
            <button @click="toggleAuto" :disabled="!snapshot || gameOver">
              {{ autoplay ? 'Pause' : 'Auto-play' }}
            </button>
          </div>

          <label class="speed">
            Speed
            <input type="range" min="100" max="1500" step="100" v-model.number="delay" />
            <span>{{ delay }}ms</span>
          </label>
        </div>

        <div class="status" :class="statusClass">{{ statusText }}</div>

        <div class="moves">
          <h3>Moves</h3>
          <ol>
            <li v-for="(pair, i) in movePairs" :key="i">
              <span class="num">{{ i + 1 }}.</span>
              <span class="mv">{{ pair[0] }}</span>
              <span class="mv">{{ pair[1] || '' }}</span>
            </li>
          </ol>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'
import ChessBoard from '../components/ChessBoard.vue'

const START_FEN = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1'

const bots = ref([])
const whiteType = ref('MinimaxBot-3')
const blackType = ref('GreedyBot')
const snapshot = ref(null)
const autoplay = ref(false)
const running = ref(false)
const delay = ref(500)
let timer = null

const fen = computed(() => (snapshot.value ? snapshot.value.fen : START_FEN))
const gameOver = computed(() => snapshot.value && snapshot.value.gameOver)

const movePairs = computed(() => {
  const moves = snapshot.value ? snapshot.value.moves : []
  const pairs = []
  for (let i = 0; i < moves.length; i += 2) pairs.push([moves[i], moves[i + 1]])
  return pairs
})

const statusText = computed(() => {
  const s = snapshot.value
  if (!s) return 'Pick two bots and start a game.'
  if (!s.gameOver) {
    const side = s.whiteToMove ? 'White' : 'Black'
    return s.inCheck ? `${side} to move — check!` : `${side} to move`
  }
  const reason = s.reason.replace(/_/g, ' ').toLowerCase()
  if (s.result === 'WHITE_WINS') return `White wins by ${reason}`
  if (s.result === 'BLACK_WINS') return `Black wins by ${reason}`
  return `Draw — ${reason}`
})

const statusClass = computed(() => {
  const s = snapshot.value
  if (!s || !s.gameOver) return ''
  if (s.result === 'DRAW') return 'draw'
  return 'win'
})

async function loadBots() {
  const res = await fetch('/api/bots')
  bots.value = await res.json()
}
loadBots()

async function start() {
  stopAuto()
  running.value = true
  const res = await fetch('/api/game/start', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ white: whiteType.value, black: blackType.value }),
  })
  snapshot.value = await res.json()
}

async function step() {
  if (!snapshot.value || snapshot.value.gameOver) return
  const res = await fetch('/api/game/next', { method: 'POST' })
  snapshot.value = await res.json()
  if (snapshot.value.gameOver) stopAuto()
}

function toggleAuto() {
  autoplay.value ? stopAuto() : startAuto()
}

function startAuto() {
  if (!snapshot.value || snapshot.value.gameOver) return
  autoplay.value = true
  const tick = async () => {
    if (!autoplay.value) return
    await step()
    if (autoplay.value && snapshot.value && !snapshot.value.gameOver) {
      timer = setTimeout(tick, delay.value)
    } else {
      autoplay.value = false
    }
  }
  timer = setTimeout(tick, delay.value)
}

function stopAuto() {
  autoplay.value = false
  if (timer) {
    clearTimeout(timer)
    timer = null
  }
}

onUnmounted(stopAuto)
</script>

<style scoped>
.page { max-width: 1100px; margin: 0 auto; padding: 1.5rem; }

.top { display: flex; align-items: center; gap: 1.2rem; margin-bottom: 1.5rem; }
.top h1 { font-size: 1.6rem; font-weight: 700; }
.back { color: rgba(255, 255, 255, 0.55); font-size: 0.95rem; }
.back:hover { color: #74b9ff; }

.layout { display: flex; gap: 2.5rem; flex-wrap: wrap; align-items: flex-start; }

.board-col { display: flex; flex-direction: column; gap: 0.7rem; }

.player {
  font-weight: 600;
  font-size: 0.95rem;
  padding: 0.5rem 0.8rem;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid transparent;
  transition: border-color 0.2s, background 0.2s;
}
.player.active {
  border-color: rgba(116, 185, 255, 0.6);
  background: rgba(116, 185, 255, 0.1);
}

.panel { flex: 1; min-width: 280px; display: flex; flex-direction: column; gap: 1.5rem; }

.controls { display: flex; flex-direction: column; gap: 1rem; }

.controls label { display: flex; flex-direction: column; gap: 0.35rem; font-size: 0.85rem; color: rgba(255, 255, 255, 0.6); }

select {
  background: #1a2133;
  color: #e8e8e8;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 6px;
  padding: 0.5rem;
  font-size: 0.95rem;
}

.buttons { display: flex; gap: 0.6rem; flex-wrap: wrap; }

button {
  background: rgba(255, 255, 255, 0.08);
  color: #e8e8e8;
  padding: 0.55rem 1rem;
  border-radius: 6px;
  font-size: 0.9rem;
  transition: background 0.15s;
}
button:hover:not(:disabled) { background: rgba(255, 255, 255, 0.16); }
button:disabled { opacity: 0.4; cursor: default; }
button.primary { background: #2f6bd8; }
button.primary:hover:not(:disabled) { background: #3a7bef; }

.speed { flex-direction: row !important; align-items: center; gap: 0.6rem !important; }
.speed input { flex: 1; }

.status {
  padding: 0.8rem 1rem;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.05);
  font-weight: 600;
  font-size: 0.95rem;
}
.status.win { background: rgba(52, 211, 121, 0.15); color: #6ee7a0; }
.status.draw { background: rgba(243, 156, 18, 0.15); color: #f6c065; }

.moves h3 { font-size: 0.9rem; color: rgba(255, 255, 255, 0.5); margin-bottom: 0.5rem; }
.moves ol { list-style: none; max-height: 300px; overflow-y: auto; font-family: 'SFMono-Regular', Consolas, monospace; font-size: 0.85rem; }
.moves li { display: flex; gap: 0.6rem; padding: 0.15rem 0; }
.num { color: rgba(255, 255, 255, 0.35); width: 2rem; }
.mv { width: 4.5rem; }
</style>
