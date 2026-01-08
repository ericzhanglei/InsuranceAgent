<template>
  <el-container class="app-container">
    <el-aside class="app-aside" width="200px">
      <div class="logo">
        <h2>Jeremi Copilot</h2>
        <p>For Insurance Agent</p>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        
        <el-menu-item index="/parsing">
          <el-icon><Document /></el-icon>
          <span>文档解析</span>
        </el-menu-item>
        
        <el-sub-menu index="compliance">
          <template #title>
            <el-icon><Lock /></el-icon>
            <span>风控合规</span>
          </template>
          <el-menu-item index="/regulations">
            <el-icon><Collection /></el-icon>
            <span>法规知识库</span>
          </el-menu-item>
          <el-menu-item index="/rules">
            <el-icon><Setting /></el-icon>
            <span>规则引擎</span>
          </el-menu-item>
          <el-menu-item index="/compliance">
            <el-icon><Search /></el-icon>
            <span>合规检查</span>
          </el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="product-analysis">
          <template #title>
            <el-icon><Grid /></el-icon>
            <span>产品数据分析</span>
          </template>
          <el-menu-item index="/product/dividend">
            <el-icon><Folder /></el-icon>
            <span>分红险</span>
          </el-menu-item>
          <el-menu-item index="/product/universal">
            <el-icon><Files /></el-icon>
            <span>万能险</span>
          </el-menu-item>
          <el-menu-item index="/product/investment">
            <el-icon><List /></el-icon>
            <span>投连险</span>
          </el-menu-item>
          <el-menu-item index="/product/clause-generate">
            <el-icon><EditPen /></el-icon>
            <span>产品条款自动生成</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="app-header">
        <div class="header-content">
          <h1>Jeremi Copilot For Insurance Agent</h1>
        </div>
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { 
  HomeFilled, 
  Document, 
  Lock, 
  Collection, 
  Setting, 
  Search,
  Grid,
  Folder,
  Files,
  List,
  EditPen
} from '@element-plus/icons-vue'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.app-container {
  height: 100vh;
}

.app-aside {
  background-color: #304156;
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #2b3a4a;
  color: white;
  padding: 10px;
}

.logo h2 {
  margin: 0;
  font-size: 18px;
  font-weight: bold;
}

.logo p {
  margin: 0;
  font-size: 12px;
  color: #bfcbd9;
}

.sidebar-menu {
  border: none;
  height: calc(100vh - 60px);
  overflow-y: auto;
}

.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu__title) {
  height: 50px;
  line-height: 50px;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background-color: #409eff !important;
  color: white !important;
}

.app-header {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0;
  height: 60px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 20px;
}

.header-content h1 {
  margin: 0;
  font-size: 20px;
  color: #303133;
  font-weight: 500;
}

.app-main {
  padding: 20px;
  background-color: #f5f7fa;
  overflow-y: auto;
  height: calc(100vh - 60px);
}
</style>
