<template>
  <router-view />
</template>

<script setup>
</script>

<style>
/* Google M3 / Chrome 风格 */
:root {
  --m3-primary: #1A73E8;
  --m3-surface: #FFFFFF;
  --m3-background: #FDFCFB;
  --m3-elevation: 0 1px 3px rgba(0,0,0,0.12);
  --m3-elevation-hover: 0 4px 8px rgba(0,0,0,0.18);
  /* 首页 */
  --page-bg: #F9FAFB;
  --card-bg: #FFFFFF;
  --card-border: 1px solid rgba(0,0,0,0.06);
  --card-gap: 20px;
  --card-radius: 12px;
}
html, body, #app {
  height: 100%;
  margin: 0;
  background: var(--m3-background);
}
/* Element Plus 主色与 Google Blue 一致 */
.el-button--primary { --el-button-bg-color: #1A73E8; --el-button-border-color: #1A73E8; }
.el-button--primary:hover { --el-button-bg-color: #1557b0; --el-button-border-color: #1557b0; }
</style>
