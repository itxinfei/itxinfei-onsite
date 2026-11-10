<script setup lang="ts">
</script>

<template>
  <div class="login-page">
    <el-card class="login-page__card">
      <h1 class="login-page__title">心飞到家 · 商户后台</h1>
      <p class="login-page__tip">Week0 占位路由，登录页待 39 定稿施工</p>
    </el-card>
  </div>
</template>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  align-items: center;
  justify-content: center;
}

.login-page__card {
  width: 360px;
}

.login-page__title {
  margin: 0 0 12px;
  font-size: var(--el-font-size-large);
}

.login-page__tip {
  margin: 0;
  color: var(--el-text-color-secondary);
  font-size: var(--el-font-size-base);
}
</style>
