<template>
  <div class="home">
    <div class="hero">
      <h1 class="title">Chess Bots</h1>
      <p class="subtitle">Pit chess bots against each other and watch them play</p>
    </div>

    <div class="cards">
      <RouterLink to="/watch" class="card">
        <div class="card-icon">&#9819;</div>
        <div class="card-body">
          <div class="card-title">Watch a Match</div>
          <div class="card-desc">
            Pick a bot for White and a bot for Black, then step through the game
            or let it auto-play. See every move on a live board.
          </div>
        </div>
      </RouterLink>
    </div>
  </div>
</template>

<style scoped>
.home {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  gap: 3rem;
}

.hero { text-align: center; }

.title {
  font-size: 2.6rem;
  font-weight: 800;
  color: #e8e8e8;
  letter-spacing: -0.5px;
  margin-bottom: 0.6rem;
}

.subtitle {
  font-size: 1.1rem;
  color: rgba(255, 255, 255, 0.45);
}

.cards {
  display: flex;
  gap: 2rem;
  flex-wrap: wrap;
  justify-content: center;
}

.card {
  display: flex;
  align-items: flex-start;
  gap: 1.2rem;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 2rem;
  width: 360px;
  cursor: pointer;
  transition: background 0.2s, border-color 0.2s, transform 0.15s;
}

.card:hover {
  background: rgba(116, 185, 255, 0.08);
  border-color: rgba(116, 185, 255, 0.3);
  transform: translateY(-2px);
}

.card-icon {
  font-size: 2.4rem;
  flex-shrink: 0;
  color: #74b9ff;
  line-height: 1;
}

.card-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: #e8e8e8;
  margin-bottom: 0.5rem;
}

.card-desc {
  font-size: 0.9rem;
  color: rgba(255, 255, 255, 0.5);
  line-height: 1.5;
}
</style>
