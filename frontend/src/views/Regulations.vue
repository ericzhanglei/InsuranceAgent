<template>
  <div class="regulations-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>法规知识库</span>
          <div>
            <el-button @click="handleImport" style="margin-right: 10px">
              <el-icon><Download /></el-icon>
              导入法规
            </el-button>
            <el-button type="primary" @click="handleUpload">
              <el-icon><Upload /></el-icon>
              上传法规文档
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchKeyword"
            placeholder="请输入法规名称或关键词"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="法规类型">
          <el-select v-model="regulationType" placeholder="请选择" clearable>
            <el-option label="法律" value="法律" />
            <el-option label="行政法规" value="行政法规" />
            <el-option label="部门规章" value="部门规章" />
            <el-option label="监管规定" value="监管规定" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 法规列表 -->
      <el-table
        :data="regulationList"
        v-loading="loading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="regulationName" label="法规名称" width="300" />
        <el-table-column prop="regulationType" label="法规类型" width="120" />
        <el-table-column prop="publishOrg" label="发布机构" width="200" />
        <el-table-column prop="publishDate" label="发布日期" width="120" />
        <el-table-column prop="effectiveDate" label="生效日期" width="120" />
        <el-table-column prop="version" label="版本" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="handleView(scope.row)">
              查看
            </el-button>
            <el-button link type="primary" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 导入法规对话框 -->
    <el-dialog
      v-model="importDialogVisible"
      title="导入法规"
      width="80%"
      :close-on-click-modal="false"
    >
      <div v-loading="importLoading">
        <!-- 选择解析任务 -->
        <div v-if="importStep === 1">
          <el-table
            :data="parsingTasks"
            stripe
            style="width: 100%"
            @selection-change="handleTaskSelection"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="fileName" label="文件名" width="300" />
            <el-table-column prop="fileFormat" label="格式" width="100" />
            <el-table-column prop="qualityScore" label="质量评分" width="120">
              <template #default="scope">
                <el-tag :type="scope.row.qualityScore >= 90 ? 'success' : 'warning'">
                  {{ scope.row.qualityScore || 0 }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="解析时间" width="180" />
            <el-table-column label="操作" width="120">
              <template #default="scope">
                <el-button link type="primary" @click="handlePreview(scope.row.taskId)">
                  预览
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 预览解析结果 -->
        <div v-if="importStep === 2">
          <el-descriptions title="法规基本信息" :column="2" border>
            <el-descriptions-item label="法规名称">
              {{ previewData.regulationInfo?.regulation_name || previewData.regulationInfo?.regulationName || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="法规类型">
              {{ previewData.regulationInfo?.regulation_type || previewData.regulationInfo?.regulationType || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="发布机构">
              {{ previewData.regulationInfo?.publish_org || previewData.regulationInfo?.publishOrg || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="发布日期">
              {{ previewData.regulationInfo?.publish_date || previewData.regulationInfo?.publishDate || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="生效日期">
              {{ previewData.regulationInfo?.effective_date || previewData.regulationInfo?.effectiveDate || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="法规文号">
              {{ previewData.regulationInfo?.regulation_no || previewData.regulationInfo?.regulationNo || '未知' }}
            </el-descriptions-item>
          </el-descriptions>
          <div style="margin-top: 20px">
            <el-tag type="info">提取条款数量: {{ previewData.articleCount || 0 }}</el-tag>
            <el-tag type="success" style="margin-left: 10px">
              质量评分: {{ previewData.qualityScore || 0 }}
            </el-tag>
            <el-tag v-if="previewData.isRawText" type="warning" style="margin-left: 10px">
              原始文本（未结构化）
            </el-tag>
          </div>
          <!-- 如果是原始文本，显示文本预览 -->
          <div v-if="previewData.isRawText && previewData.textPreview" style="margin-top: 20px">
            <el-alert type="info" :closable="false">
              <template #title>
                <div>
                  <strong>文本预览（前500字符）：</strong>
                  <pre style="white-space: pre-wrap; max-height: 200px; overflow-y: auto; margin-top: 10px;">{{ previewData.textPreview }}</pre>
                </div>
              </template>
            </el-alert>
          </div>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="importDialogVisible = false">取消</el-button>
          <el-button v-if="importStep === 1" type="primary" @click="handleNextStep" :disabled="selectedTasks.length === 0">
            下一步
          </el-button>
          <el-button v-if="importStep === 2" @click="importStep = 1">上一步</el-button>
          <el-button v-if="importStep === 2" type="primary" @click="handleConfirmImport" :loading="importing">
            确认导入
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Download } from '@element-plus/icons-vue'
import { getRegulations, searchRegulations, getParsingTasks, getParsingPreview, importFromParsing, deleteRegulation } from '../api/regulation'

const loading = ref(false)
const searchKeyword = ref('')
const regulationType = ref('')
const regulationList = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 导入相关
const importDialogVisible = ref(false)
const importStep = ref(1) // 1: 选择任务, 2: 预览
const parsingTasks = ref([])
const selectedTasks = ref([])
const previewData = ref({})
const importLoading = ref(false)
const importing = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const response = await getRegulations({
      page: currentPage.value - 1,
      size: pageSize.value
    })
    regulationList.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value) {
    loadData()
    return
  }
  
  loading.value = true
  try {
    const response = await searchRegulations({
      keyword: searchKeyword.value,
      page: currentPage.value - 1,
      size: pageSize.value
    })
    regulationList.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  searchKeyword.value = ''
  regulationType.value = ''
  currentPage.value = 1
  loadData()
}

const handleUpload = () => {
  ElMessage.info('上传功能开发中')
}

const handleImport = async () => {
  importDialogVisible.value = true
  importStep.value = 1
  selectedTasks.value = []
  previewData.value = {}
  
  importLoading.value = true
  try {
    const response = await getParsingTasks({ page: 0, size: 100 })
    parsingTasks.value = response.data.content || []
  } catch (error: any) {
    ElMessage.error('获取解析任务列表失败: ' + (error.response?.data?.message || error.message))
  } finally {
    importLoading.value = false
  }
}

const handleTaskSelection = (selection: any[]) => {
  selectedTasks.value = selection
}

const handlePreview = async (taskId: string) => {
  importLoading.value = true
  try {
    const response = await getParsingPreview(taskId)
    previewData.value = response.data
    console.log('预览数据:', JSON.stringify(previewData.value, null, 2)) // 调试用，输出完整JSON
    console.log('regulationInfo:', previewData.value.regulationInfo) // 调试用
    importStep.value = 2
  } catch (error: any) {
    ElMessage.error('获取预览失败: ' + (error.response?.data?.message || error.message))
  } finally {
    importLoading.value = false
  }
}

const handleNextStep = async () => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请至少选择一个解析任务')
    return
  }
  
  // 预览第一个选中的任务
  const firstTask = selectedTasks.value[0]
  await handlePreview(firstTask.taskId)
}

const handleConfirmImport = async () => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请选择要导入的任务')
    return
  }
  
  importing.value = true
  try {
    // 导入所有选中的任务
    for (const task of selectedTasks.value) {
      await importFromParsing(task.taskId)
    }
    ElMessage.success(`成功导入 ${selectedTasks.value.length} 个法规文档`)
    importDialogVisible.value = false
    loadData() // 刷新列表
  } catch (error: any) {
    ElMessage.error('导入失败: ' + (error.response?.data?.message || error.message))
  } finally {
    importing.value = false
  }
}

const handleView = (row: any) => {
  ElMessage.info('查看功能开发中')
}

const handleEdit = (row: any) => {
  ElMessage.info('编辑功能开发中')
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除该法规文档吗？', '提示', {
      type: 'warning'
    })
    
    // 调用删除API
    await deleteRegulation(row.id)
    ElMessage.success('删除成功')
    
    // 删除成功后刷新列表
    // 如果当前页删除后没有数据了，且不是第一页，则返回上一页
    if (regulationList.value.length === 1 && currentPage.value > 1) {
      currentPage.value--
    }
    loadData()
  } catch (error: any) {
    // 如果用户取消删除，不需要处理错误
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadData()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.regulations-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>


