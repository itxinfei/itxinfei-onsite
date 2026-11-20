<template>
  <div class="forbidden">
    <el-result
      icon="warning"
      title="403"
      sub-title="暂无访问权限，请联系管理员分配权限"
    >
      <template #extra>
        <el-button type="primary" @click="$router.replace('/dashboard')">
          返回首页
        </el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup lang="ts">
defineOptions({ name: 'ForbiddenPage' })
</script>

<style scoped>
.forbidden {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: var(--el-bg-color-page);
}
</style>
