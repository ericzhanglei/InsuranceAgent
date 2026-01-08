<template>
  <div class="home-page">
    <!-- 九宫格产品布局 -->
    <el-card class="grid-card">
      <template #header>
        <div class="card-header">
          <span>产品服务</span>
        </div>
      </template>
      
      <!-- 第一行：4个模块 -->
      <div class="grid-row">
        <div class="grid-item" @click="handleGridClick('dividend')">
          <div class="grid-icon">
            <el-icon :size="40"><Folder /></el-icon>
          </div>
          <div class="grid-title">分红险</div>
          <div class="grid-desc">各大保险公司历年的分红险产品数据</div>
        </div>
        
        <div class="grid-item" @click="handleGridClick('universal')">
          <div class="grid-icon">
            <el-icon :size="40"><Files /></el-icon>
          </div>
          <div class="grid-title">万能险</div>
          <div class="grid-desc">各大保险公司历年的万能险产品数据</div>
        </div>
        
        <div class="grid-item" @click="handleGridClick('investment')">
          <div class="grid-icon">
            <el-icon :size="40"><List /></el-icon>
          </div>
          <div class="grid-title">投连险</div>
          <div class="grid-desc">各大保险公司历年的投连险产品数据</div>
        </div>
        
        <div class="grid-item" @click="handleGridClick('clause-generate')">
          <div class="grid-icon">
            <el-icon :size="40"><EditPen /></el-icon>
          </div>
          <div class="grid-title">产品条款自动生成</div>
          <div class="grid-desc">基于LLM的产品条款自动生成</div>
        </div>
      </div>
      
      <!-- 第二行：4个模块 -->
      <div class="grid-row">
        <div class="grid-item" @click="handleGridClick('clause-check')">
          <div class="grid-icon">
            <el-icon :size="40"><Document /></el-icon>
          </div>
          <div class="grid-title">产品条款检查</div>
          <div class="grid-desc">产品条款合规性检查</div>
        </div>
        
        <div class="grid-item" @click="handleGridClick('rate-check')">
          <div class="grid-icon">
            <el-icon :size="40"><Money /></el-icon>
          </div>
          <div class="grid-title">费率合规检查</div>
          <div class="grid-desc">费率合规性检查</div>
        </div>
        
        <div class="grid-item" @click="handleGridClick('parsing')">
          <div class="grid-icon">
            <el-icon :size="40"><Upload /></el-icon>
          </div>
          <div class="grid-title">文档解析</div>
          <div class="grid-desc">智能文档解析与提取</div>
        </div>
        
        <div class="grid-item" @click="handleGridClick('email')">
          <div class="grid-icon">
            <el-icon :size="40"><Message /></el-icon>
          </div>
          <div class="grid-title">邮件管理</div>
          <div class="grid-desc">邮件收发与管理</div>
        </div>
      </div>
      
      <!-- 第三行：4个模块 -->
      <div class="grid-row">
        <div class="grid-item" @click="handleGridClick('agent-custom')">
          <div class="grid-icon">
            <el-icon :size="40"><Setting /></el-icon>
          </div>
          <div class="grid-title">Agent定制</div>
          <div class="grid-desc">自定义AI Agent配置</div>
        </div>
        
        <div class="grid-item" @click="handleGridClick('claim-agent')">
          <div class="grid-icon">
            <el-icon :size="40"><Files /></el-icon>
          </div>
          <div class="grid-title">理赔Agent</div>
          <div class="grid-desc">理赔流程智能助手</div>
        </div>
        
        <div class="grid-item" @click="handleGridClick('preservation-agent')">
          <div class="grid-icon">
            <el-icon :size="40"><Lock /></el-icon>
          </div>
          <div class="grid-title">保全Agent</div>
          <div class="grid-desc">保全业务智能助手</div>
        </div>
        
        <div class="grid-item" @click="handleGridClick('finance-agent')">
          <div class="grid-icon">
            <el-icon :size="40"><Money /></el-icon>
          </div>
          <div class="grid-title">财务Agent</div>
          <div class="grid-desc">财务分析智能助手</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Folder,
  Files,
  List,
  EditPen,
  Document,
  Money,
  Upload,
  Message,
  Setting,
  Lock
} from '@element-plus/icons-vue'

const router = useRouter()

const handleGridClick = (type: string) => {
  switch (type) {
    case 'dividend':
      router.push('/product/dividend')
      break
    case 'universal':
      router.push('/product/universal')
      break
    case 'investment':
      router.push('/product/investment')
      break
    case 'clause-generate':
      router.push('/product/clause-generate')
      break
    case 'clause-check':
      // 跳转到合规检查页面，并自动选择产品条款检查
      router.push('/compliance')
      break
    case 'rate-check':
      // 跳转到合规检查页面，并自动选择费率合规检查
      router.push('/compliance')
      break
    case 'parsing':
      router.push('/parsing')
      break
    case 'email':
      ElMessage.info('邮件管理功能开发中...')
      break
    case 'agent-custom':
      ElMessage.info('Agent定制功能开发中...')
      break
    case 'claim-agent':
      ElMessage.info('理赔Agent功能开发中...')
      break
    case 'preservation-agent':
      ElMessage.info('保全Agent功能开发中...')
      break
    case 'finance-agent':
      ElMessage.info('财务Agent功能开发中...')
      break
    default:
      ElMessage.info('功能开发中...')
  }
}
</script>

<style scoped>
.home-page {
  padding: 0;
}

.grid-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.grid-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  gap: 20px;
}

.grid-row:last-child {
  margin-bottom: 0;
}

.grid-item {
  flex: 1;
  min-width: 0;
  padding: 30px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
  color: white;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.grid-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.1);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.grid-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.2);
}

.grid-item:hover::before {
  opacity: 1;
}

/* 不同模块使用不同的渐变色 */
.grid-row:nth-child(1) .grid-item:nth-child(1) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.grid-row:nth-child(1) .grid-item:nth-child(2) {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.grid-row:nth-child(1) .grid-item:nth-child(3) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.grid-row:nth-child(1) .grid-item:nth-child(4) {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.grid-row:nth-child(2) .grid-item:nth-child(1) {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.grid-row:nth-child(2) .grid-item:nth-child(2) {
  background: linear-gradient(135deg, #30cfd0 0%, #330867 100%);
}

.grid-row:nth-child(2) .grid-item:nth-child(3) {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  color: #333;
}

.grid-row:nth-child(2) .grid-item:nth-child(4) {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  color: #333;
}

.grid-row:nth-child(3) .grid-item:nth-child(1) {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  color: #333;
}

.grid-row:nth-child(3) .grid-item:nth-child(2) {
  background: linear-gradient(135deg, #a1c4fd 0%, #c2e9fb 100%);
  color: #333;
}

.grid-row:nth-child(3) .grid-item:nth-child(3) {
  background: linear-gradient(135deg, #ff9a56 0%, #ff6a88 100%);
}

.grid-row:nth-child(3) .grid-item:nth-child(4) {
  background: linear-gradient(135deg, #c471ed 0%, #f64f59 100%);
}

.grid-icon {
  margin-bottom: 15px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.grid-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.grid-desc {
  font-size: 12px;
  opacity: 0.9;
  line-height: 1.5;
}

@media (max-width: 1200px) {
  .grid-row {
    flex-wrap: wrap;
  }
  
  .grid-item {
    flex: 0 0 calc(50% - 10px);
    margin-bottom: 20px;
  }
}

@media (max-width: 768px) {
  .grid-item {
    flex: 0 0 100%;
  }
}
</style>
