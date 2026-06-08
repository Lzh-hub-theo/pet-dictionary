<script setup lang="ts">
</script>

<template>
  <footer class="app-footer">
    <div class="footer-inner container">
      <div class="footer-brand">
        <span class="footer-icon">🐾</span>
        <span class="footer-name">校园宠物图鉴</span>
      </div>
      <p class="footer-desc">记录校园里每一只可爱的小生命</p>
      <div class="footer-bottom">
        <span>Campus Pet Dictionary &copy; 2025</span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.app-footer {
  margin-top: auto;
  background: var(--color-text);
  color: rgba(255, 255, 255, 0.7);
  padding: 48px 0 32px;
}

.footer-inner {
  text-align: center;
}

.footer-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 12px;
}

.footer-icon {
  font-size: 1.5rem;
}

.footer-name {
  font-family: var(--font-display);
  font-size: 1.2rem;
  font-weight: 700;
  color: #fff;
}

.footer-desc {
  font-size: 0.9rem;
  margin-bottom: 24px;
  color: rgba(255, 255, 255, 0.5);
}

.footer-bottom {
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.35);
}
</style>
