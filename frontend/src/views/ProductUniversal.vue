<template>
  <div class="product-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>万能险产品数据分析</span>
        </div>
      </template>
      <el-empty description="功能开发中，敬请期待...">
        <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.product-page {
  padding: 0;
}

.card-header {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
</style>

