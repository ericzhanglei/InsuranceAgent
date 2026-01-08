<template>
  <div class="parsing-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>文档解析</span>
          <el-button type="primary" @click="loadTasks">
            <el-icon><Refresh /></el-icon>
            刷新任务列表
          </el-button>
        </div>
      </template>

      <el-alert
        title="支持格式：PDF、Word、Excel、HTML"
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      />

      <!-- 文件上传 -->
      <el-upload
        class="upload-demo"
        drag
        :before-upload="handleBeforeUpload"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :action="uploadUrl"
        :data="{ parseType: 'full' }"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持上传最大100MB的文件
          </div>
        </template>
      </el-upload>

      <!-- 解析任务列表 -->
      <el-divider />
      <h3>解析任务列表</h3>
      <el-table
        :data="taskList"
        v-loading="loading"
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="taskId" label="任务ID" width="200" />
        <el-table-column prop="fileName" label="文件名" width="200" />
        <el-table-column prop="fileFormat" label="文件格式" width="100" />
        <el-table-column prop="taskStatus" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.taskStatus)">
              {{ getStatusText(scope.row.taskStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="qualityScore" label="质量评分" width="100">
          <template #default="scope">
            {{ scope.row.qualityScore ? scope.row.qualityScore.toFixed(1) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button 
              link 
              type="primary" 
              @click="handleView(scope.row)"
              :disabled="scope.row.taskStatus === 'PENDING' || scope.row.taskStatus === 'PROCESSING'"
            >
              {{ scope.row.taskStatus === 'SUCCESS' ? '查看结果' : scope.row.taskStatus === 'FAILED' ? '查看错误' : '解析中...' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 解析结果对话框 -->
    <el-dialog v-model="resultDialogVisible" :title="currentTask?.taskStatus === 'FAILED' ? '解析错误' : '解析结果'" width="90%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务ID">{{ currentTask?.taskId }}</el-descriptions-item>
        <el-descriptions-item label="文件名">{{ currentTask?.fileName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentTask?.taskStatus || '')">
            {{ getStatusText(currentTask?.taskStatus || '') }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="质量评分">
          {{ currentTask?.qualityScore ? currentTask.qualityScore.toFixed(1) : '-' }}
        </el-descriptions-item>
      </el-descriptions>
      <el-divider />
      
      <!-- 错误信息显示 -->
      <div v-if="currentTask?.taskStatus === 'FAILED'">
        <h4>错误信息：</h4>
        <el-input
          v-model="parsedContent"
          type="textarea"
          :rows="10"
          readonly
          style="margin-top: 10px"
        />
      </div>
      
      <!-- 结构化提取结果显示 -->
      <div v-else-if="extractedData">
        <!-- 法规基本信息 -->
        <div v-if="extractedData.regulation_info" style="margin-bottom: 20px">
          <h4>法规基本信息</h4>
          <el-descriptions :column="2" border style="margin-top: 10px">
            <el-descriptions-item label="法规名称" v-if="extractedData.regulation_info.regulation_name">
              {{ extractedData.regulation_info.regulation_name }}
            </el-descriptions-item>
            <el-descriptions-item label="法规类型" v-if="extractedData.regulation_info.regulation_type">
              {{ extractedData.regulation_info.regulation_type }}
            </el-descriptions-item>
            <el-descriptions-item label="发布机构" v-if="extractedData.regulation_info.publish_org">
              {{ extractedData.regulation_info.publish_org }}
            </el-descriptions-item>
            <el-descriptions-item label="发布时间" v-if="extractedData.regulation_info.publish_date">
              {{ extractedData.regulation_info.publish_date }}
            </el-descriptions-item>
            <el-descriptions-item label="生效时间" v-if="extractedData.regulation_info.effective_date">
              {{ extractedData.regulation_info.effective_date }}
            </el-descriptions-item>
            <el-descriptions-item label="法规文号" v-if="extractedData.regulation_info.regulation_no">
              {{ extractedData.regulation_info.regulation_no }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 法规条款列表 -->
        <div v-if="extractedData.articles && extractedData.articles.length > 0">
          <h4>法规条款（共 {{ extractedData.articles.length }} 条）</h4>
          <el-table :data="extractedData.articles" stripe style="margin-top: 10px" max-height="500">
            <el-table-column prop="article_number" label="条款编号" width="120" />
            <el-table-column prop="article_title" label="条款标题" width="200" />
            <el-table-column prop="article_type" label="条款类型" width="120">
              <template #default="scope">
                <el-tag size="small">{{ scope.row.article_type || '-' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="article_content" label="条款内容" min-width="300" show-overflow-tooltip />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="scope">
                <el-button link type="primary" @click="viewArticleDetail(scope.row)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        
        <!-- 如果没有结构化数据，显示原始文本 -->
        <div v-else>
          <h4>解析内容（原始文本）：</h4>
          <el-input
            v-model="parsedContent"
            type="textarea"
            :rows="15"
            readonly
            style="margin-top: 10px"
          />
        </div>
      </div>
      
      <!-- 原始文本显示（如果没有结构化数据） -->
      <div v-else>
        <h4>解析内容（原始文本）：</h4>
        <el-input
          v-model="parsedContent"
          type="textarea"
          :rows="15"
          readonly
          style="margin-top: 10px"
        />
      </div>
    </el-dialog>
    
    <!-- 条款详情对话框 -->
    <el-dialog v-model="articleDetailVisible" title="条款详情" width="70%">
      <el-descriptions :column="1" border v-if="currentArticle">
        <el-descriptions-item label="条款编号">{{ currentArticle.article_number }}</el-descriptions-item>
        <el-descriptions-item label="条款标题">{{ currentArticle.article_title || '-' }}</el-descriptions-item>
        <el-descriptions-item label="条款类型">{{ currentArticle.article_type || '-' }}</el-descriptions-item>
        <el-descriptions-item label="适用对象">{{ currentArticle.subject || '-' }}</el-descriptions-item>
        <el-descriptions-item label="条款内容">
          <div style="white-space: pre-wrap;">{{ currentArticle.article_content }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled, Refresh } from '@element-plus/icons-vue'
import { parseDocument, getParsingTasks, getParsingResult } from '../api/parsing'
import type { ParsingTask } from '../api/parsing'

const loading = ref(false)
const uploadUrl = ref('/api/v1/parsing/documents/parse')
const taskList = ref<ParsingTask[]>([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const resultDialogVisible = ref(false)
const currentTask = ref<ParsingTask | null>(null)
const parsedContent = ref('')
const extractedData = ref<any>(null)
const articleDetailVisible = ref(false)
const currentArticle = ref<any>(null)
let refreshTimer: number | null = null

const loadTasks = async () => {
  loading.value = true
  try {
    const response = await getParsingTasks({
      page: currentPage.value - 1,
      size: pageSize.value
    })
    taskList.value = response.data.content || []
    total.value = response.data.totalElements || 0
  } catch (error) {
    ElMessage.error('加载任务列表失败')
  } finally {
    loading.value = false
  }
}

const handleBeforeUpload = (file: File) => {
  const isValidType = ['pdf', 'doc', 'docx', 'xls', 'xlsx'].includes(
    file.name.substring(file.name.lastIndexOf('.') + 1).toLowerCase()
  )
  if (!isValidType) {
    ElMessage.error('不支持的文件格式')
    return false
  }
  if (file.size > 100 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过100MB')
    return false
  }
  return true
}

const handleUploadSuccess = (response: any) => {
  ElMessage.success('上传成功，解析任务已创建，正在解析中...')
  loadTasks()
  // 确保自动刷新已启动
  startAutoRefresh()
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const handleView = async (row: ParsingTask) => {
  try {
    const response = await getParsingResult(row.taskId)
    currentTask.value = row
    extractedData.value = null
    parsedContent.value = ''
    
    if (row.taskStatus === 'FAILED') {
      // 如果有错误信息，显示错误信息；否则显示通用错误提示
      parsedContent.value = (response.data as any).errorMessage || '解析失败，请查看错误信息'
    } else {
      const content = response.data.parsedContent || ''
      // 尝试解析JSON格式的结构化数据
      try {
        const parsed = JSON.parse(content)
        if (parsed.regulation_info || parsed.articles) {
          // 是结构化数据
          extractedData.value = parsed
        } else {
          // 不是结构化数据，显示原始文本
          parsedContent.value = content
        }
      } catch (e) {
        // 不是JSON格式，显示原始文本
        parsedContent.value = content
      }
    }
    resultDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取解析结果失败')
    console.error('获取解析结果失败:', error)
  }
}

const viewArticleDetail = (article: any) => {
  currentArticle.value = article
  articleDetailVisible.value = true
}

// 检查是否有正在处理的任务
const hasProcessingTasks = () => {
  return taskList.value.some(task => 
    task.taskStatus === 'PENDING' || task.taskStatus === 'PROCESSING'
  )
}

// 自动刷新任务列表
const startAutoRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
  refreshTimer = window.setInterval(() => {
    if (hasProcessingTasks()) {
      loadTasks()
    }
  }, 3000) // 每3秒刷新一次
}

const stopAutoRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    'SUCCESS': 'success',
    'FAILED': 'danger',
    'PROCESSING': 'warning',
    'PENDING': 'info'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'SUCCESS': '成功',
    'FAILED': '失败',
    'PROCESSING': '处理中',
    'PENDING': '等待中'
  }
  return statusMap[status] || status
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadTasks()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadTasks()
}

onMounted(() => {
  loadTasks()
  startAutoRefresh()
})

onUnmounted(() => {
  stopAutoRefresh()
})
</script>

<style scoped>
.parsing-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

