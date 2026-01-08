<template>
  <div class="compliance-page">
    <!-- 快速入口 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="8">
        <el-card class="quick-card" @click="showProductClauseDialog = true">
          <div class="quick-content">
            <el-icon size="40" color="#409eff"><Document /></el-icon>
            <div class="quick-title">产品条款检查</div>
            <div class="quick-desc">检查产品条款合规性</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="quick-card" @click="showRateDialog = true">
          <div class="quick-content">
            <el-icon size="40" color="#67c23a"><Money /></el-icon>
            <div class="quick-title">费率合规检查</div>
            <div class="quick-desc">检查费率使用合规性</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="quick-card" @click="showDocumentDialog = true">
          <div class="quick-content">
            <el-icon size="40" color="#e6a23c"><Files /></el-icon>
            <div class="quick-title">文档合规检查</div>
            <div class="quick-desc">检查业务文档合规性</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 检查任务列表 -->
    <el-card>
      <template #header>
        <span>检查任务列表</span>
      </template>
      <el-table
        :data="taskList"
        v-loading="loading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="taskId" label="任务ID" width="200" />
        <el-table-column prop="taskType" label="任务类型" width="150">
          <template #default="scope">
            <el-tag>{{ getTaskTypeName(scope.row.taskType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="taskStatus" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.taskStatus)">
              {{ scope.row.taskStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="complianceScore" label="合规评分" width="120">
          <template #default="scope">
            {{ scope.row.complianceScore ? scope.row.complianceScore.toFixed(1) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="120">
          <template #default="scope">
            <el-tag :type="getRiskType(scope.row.riskLevel)">
              {{ scope.row.riskLevel || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ scope.row.createTime ? new Date(scope.row.createTime).toLocaleString('zh-CN') : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="handleView(scope.row)">
              查看结果
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 产品条款检查对话框 -->
    <el-dialog v-model="showProductClauseDialog" title="产品条款合规性检查" width="600px">
      <el-form :model="productClauseForm" label-width="120px">
        <el-form-item label="产品名称" required>
          <el-input v-model="productClauseForm.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="条款文件" required>
          <el-upload
            :auto-upload="false"
            :on-change="handleClauseUpload"
            :on-remove="() => { productClauseForm.file = null; clauseFileList.value = [] }"
            :file-list="clauseFileList"
            :limit="1"
            ref="clauseUploadRef"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div v-if="productClauseForm.file" style="margin-top: 8px; color: #67c23a">
                已选择：{{ productClauseForm.file.name }}
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showProductClauseDialog = false">取消</el-button>
        <el-button type="primary" @click="submitProductClauseCheck">提交检查</el-button>
      </template>
    </el-dialog>

    <!-- 费率检查对话框 -->
    <el-dialog v-model="showRateDialog" title="费率合规性检查" width="600px">
      <el-form :model="rateForm" label-width="120px">
        <el-form-item label="产品ID" required>
          <el-input v-model="rateForm.productId" placeholder="请输入产品ID" />
        </el-form-item>
        <el-form-item label="费率值">
          <el-input-number v-model="rateForm.rateValue" :precision="4" :step="0.0001" />
        </el-form-item>
        <el-form-item label="费率类型" required>
          <el-select v-model="rateForm.rateType" placeholder="请选择">
            <el-option label="基础费率" value="BASE" />
            <el-option label="附加费率" value="ADDITIONAL" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitRateCheck">提交检查</el-button>
      </template>
    </el-dialog>

    <!-- 文档检查对话框 -->
    <el-dialog v-model="showDocumentDialog" title="文档合规性检查" width="600px">
      <el-form :model="documentForm" label-width="120px">
        <el-form-item label="文档类型" required>
          <el-select v-model="documentForm.documentType" placeholder="请选择">
            <el-option label="业务报告" value="BUSINESS_REPORT" />
            <el-option label="财务报表" value="FINANCIAL_REPORT" />
            <el-option label="其他文档" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="文档文件" required>
          <el-upload
            :auto-upload="false"
            :on-change="handleDocumentUpload"
            :on-remove="() => { documentForm.file = null; documentFileList.value = [] }"
            :file-list="documentFileList"
            :limit="1"
            ref="documentUploadRef"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div v-if="documentForm.file" style="margin-top: 8px; color: #67c23a">
                已选择：{{ documentForm.file?.name || '文件' }}
              </div>
              <div class="el-upload__tip">请上传业务文档</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDocumentDialog = false">取消</el-button>
        <el-button type="primary" @click="submitDocumentCheck">提交检查</el-button>
      </template>
    </el-dialog>

    <!-- 检查结果对话框 -->
    <el-dialog v-model="showResultDialog" title="检查结果" width="80%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务ID">{{ currentTask?.taskId }}</el-descriptions-item>
        <el-descriptions-item label="任务类型">{{ getTaskTypeName(currentTask?.taskType || '') }}</el-descriptions-item>
        <el-descriptions-item label="合规评分">
          {{ currentTask?.complianceScore ? currentTask.complianceScore.toFixed(1) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="风险等级">
          <el-tag :type="getRiskType(currentTask?.riskLevel || '')">
            {{ currentTask?.riskLevel || '-' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentTask?.taskStatus || '')">
            {{ currentTask?.taskStatus }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <div style="margin-top: 20px; text-align: right">
        <el-button type="primary" @click="showReportDialog = true" :disabled="currentTask?.taskStatus !== 'SUCCESS'">
          <el-icon><Document /></el-icon>
          生成报告
        </el-button>
      </div>
    </el-dialog>

    <!-- 报告生成对话框 -->
    <el-dialog v-model="showReportDialog" title="生成检查报告" width="600px">
      <el-form :model="reportForm" label-width="120px">
        <el-form-item label="报告标题">
          <el-input v-model="reportForm.reportTitle" placeholder="请输入报告标题" />
        </el-form-item>
        <el-form-item label="公司名称">
          <el-input v-model="reportForm.companyName" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="报告格式">
          <el-radio-group v-model="reportForm.reportFormat">
            <el-radio value="PDF">PDF</el-radio>
            <el-radio value="WORD" disabled>Word (暂未开放)</el-radio>
            <el-radio value="EXCEL" disabled>Excel (暂未开放)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="报告视图">
          <el-radio-group v-model="reportForm.reportView">
            <el-radio value="SUMMARY">摘要视图</el-radio>
            <el-radio value="DETAILED">详细技术视图</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="报告内容">
          <el-checkbox-group v-model="reportForm.sections">
            <el-checkbox value="cover">封面</el-checkbox>
            <el-checkbox value="summary">执行摘要</el-checkbox>
            <el-checkbox value="details">详细检查结果</el-checkbox>
            <el-checkbox value="appendix">附录</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button type="primary" @click="handleGenerateReport" :loading="generatingReport">
          生成并下载
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Money, Files } from '@element-plus/icons-vue'
import { createComplianceTask, getComplianceResult, generateReport, getAllComplianceTasks, getComplianceTasks } from '../api/compliance'
import { parseDocument, getParsingResult } from '../api/parsing'
import type { ComplianceTask } from '../api/compliance'

const loading = ref(false)
const taskList = ref<ComplianceTask[]>([])
const showProductClauseDialog = ref(false)
const showRateDialog = ref(false)
const showDocumentDialog = ref(false)
const showResultDialog = ref(false)
const showReportDialog = ref(false)
const currentTask = ref<ComplianceTask | null>(null)
const clauseUploadRef = ref()
const documentUploadRef = ref()
const generatingReport = ref(false)
const clauseFileList = ref<any[]>([])
const documentFileList = ref<any[]>([])

const productClauseForm = ref({
  productName: '',
  file: null as File | null
})

const rateForm = ref({
  productId: '',
  rateValue: 0,
  rateType: ''
})

const documentForm = ref({
  documentType: '',
  file: null as File | null
})

const reportForm = ref({
  reportTitle: '合规检查报告',
  companyName: '保险公司',
  reportFormat: 'PDF',
  reportView: 'DETAILED',
  sections: ['cover', 'summary', 'details', 'appendix'] as string[]
})

const loadTasks = async () => {
  loading.value = true
  try {
    // 先尝试使用分页接口（这个接口应该已经存在）
    console.log('开始加载任务列表，尝试使用分页接口...')
    try {
      const response = await getComplianceTasks({ page: 0, size: 100 })
      taskList.value = response.data?.content || []
      console.log('使用分页接口加载成功，任务数量:', taskList.value.length)
    } catch (error1: any) {
      // 如果分页接口失败，尝试使用 /all 接口
      console.log('分页接口失败，尝试使用 /all 接口...', error1?.response?.status)
      if (error1?.response?.status === 404 || error1?.response?.status === 405) {
        const response = await getAllComplianceTasks()
        taskList.value = response.data || []
        console.log('使用 /all 接口加载成功，任务数量:', taskList.value.length)
      } else {
        throw error1 // 重新抛出错误
      }
    }
    
    // 按创建时间倒序排列（最新的在前）
    taskList.value = taskList.value.sort((a, b) => {
      const timeA = a.createTime ? new Date(a.createTime).getTime() : 0
      const timeB = b.createTime ? new Date(b.createTime).getTime() : 0
      return timeB - timeA
    })
    console.log('任务列表排序完成，最终任务数量:', taskList.value.length)
  } catch (error: any) {
    console.error('加载任务列表失败:', error)
    const status = error?.response?.status
    const statusText = error?.response?.statusText
    const message = error?.response?.data?.message || error?.message || '未知错误'
    
    if (status === 404) {
      ElMessage.warning('任务列表接口不存在（404）。请重启合规检查服务（端口8084）以加载最新代码。')
    } else if (status === 405) {
      ElMessage.warning('请求方法不允许（405）。请重启合规检查服务（端口8084）以加载最新代码。')
    } else if (status === 500) {
      ElMessage.error('服务器内部错误（500），请查看后端日志')
    } else if (!status) {
      ElMessage.warning('无法连接到合规检查服务（端口8084），请确认服务已启动')
    } else {
      ElMessage.warning(`加载任务列表失败: ${status} ${statusText} - ${message}`)
    }
    taskList.value = []
  } finally {
    loading.value = false
  }
}

const handleClauseUpload = (file: any, fileList: any[]) => {
  console.log('选择文件:', file.name, file.raw)
  // file.raw 是原始的 File 对象
  if (file.raw) {
    productClauseForm.value.file = file.raw
    clauseFileList.value = [file]
  } else {
    // 如果是已存在的文件对象
    productClauseForm.value.file = file
    clauseFileList.value = [file]
  }
}

const handleDocumentUpload = (file: any, fileList: any[]) => {
  console.log('选择文件:', file?.name, file?.raw)
  // file.raw 是原始的 File 对象
  if (file?.raw && file.raw instanceof File) {
    documentForm.value.file = file.raw
    documentFileList.value = [file]
    console.log('已设置文件对象（raw）:', file.raw.name)
  } else if (file instanceof File) {
    // 如果file本身就是File对象
    documentForm.value.file = file
    documentFileList.value = [file]
    console.log('已设置文件对象（直接）:', file.name)
  } else {
    // 如果file有name属性，可能是UploadFile对象
    console.warn('文件对象格式异常:', file)
    ElMessage.warning('文件选择异常，请重新选择文件')
    documentForm.value.file = null
    documentFileList.value = []
  }
}

const submitProductClauseCheck = async () => {
  // 详细验证
  if (!productClauseForm.value.productName?.trim()) {
    ElMessage.warning('请输入产品名称')
    return
  }
  if (!productClauseForm.value.file) {
    ElMessage.warning('请选择条款文件')
    return
  }

  try {
    // TODO: 先上传文件，获取文件内容
    const response = await createComplianceTask({
      taskType: 'PRODUCT_CLAUSE',
      targetType: 'PRODUCT',
      targetContent: JSON.stringify({
        productName: productClauseForm.value.productName,
        fileName: productClauseForm.value.file.name
      })
    })

    ElMessage.success('检查任务已创建，任务ID: ' + response.data.taskId)
    showProductClauseDialog.value = false
    productClauseForm.value = { productName: '', file: null }
    clauseFileList.value = []
    
    // 重新加载任务列表
    await loadTasks()

    // 轮询检查结果
    pollResult(response.data.taskId)
  } catch (error) {
    ElMessage.error('创建检查任务失败')
  }
}

const submitRateCheck = async () => {
  // 详细验证
  if (!rateForm.value.productId?.trim()) {
    ElMessage.warning('请输入产品ID')
    return
  }
  if (!rateForm.value.rateType) {
    ElMessage.warning('请选择费率类型')
    return
  }

  try {
    const response = await createComplianceTask({
      taskType: 'RATE',
      targetType: 'RATE',
      targetContent: JSON.stringify(rateForm.value)
    })

    ElMessage.success('检查任务已创建，任务ID: ' + response.data.taskId)
    showRateDialog.value = false
    rateForm.value = { productId: '', rateValue: 0, rateType: '' }
    
    // 重新加载任务列表
    await loadTasks()

    pollResult(response.data.taskId)
  } catch (error) {
    ElMessage.error('创建检查任务失败')
  }
}

const submitDocumentCheck = async () => {
  // 详细验证
  console.log('提交文档检查，当前文件:', documentForm.value.file)
  console.log('文档类型:', documentForm.value.documentType)
  
  if (!documentForm.value.documentType) {
    ElMessage.warning('请选择文档类型')
    return
  }
  if (!documentForm.value.file) {
    console.error('文件未选择，file值为:', documentForm.value.file)
    ElMessage.warning('请选择文档文件')
    return
  }

  // 获取文件对象（可能是原生File或UploadFile对象）
  const fileObj = documentForm.value.file
  const actualFile = fileObj instanceof File ? fileObj : (fileObj?.raw || fileObj)
  const fileName = actualFile?.name || fileObj?.name || '未知文件'
  
  if (!actualFile || !(actualFile instanceof File)) {
    console.error('文件对象无效:', fileObj, actualFile)
    ElMessage.error('文件对象无效，请重新选择文件')
    return
  }

  // 显示加载提示（使用loading状态，更明显）
  const loadingMessage = ElMessage({
    message: '正在上传文档并解析，请稍候...',
    type: 'info',
    duration: 0, // 不自动关闭
    showClose: false
  })

  try {
    // 步骤1: 先上传文档到解析服务，获取解析任务ID
    console.log('开始上传文档到解析服务，文件名:', fileName)
    const parseResponse = await parseDocument(actualFile, 'full')
    const parsingTaskId = parseResponse.data.taskId
    console.log('文档解析任务已创建，解析任务ID:', parsingTaskId)
    
    // 更新提示信息
    loadingMessage.close()
    const parsingMessage = ElMessage({
      message: `文档已上传，正在解析中... (任务ID: ${parsingTaskId})`,
      type: 'info',
      duration: 0,
      showClose: false
    })
    
    // 步骤2: 等待解析完成（轮询解析结果）
    let parsingCompleted = false
    let attempts = 0
    const maxAttempts = 30 // 最多等待60秒（每2秒检查一次）
    
    while (!parsingCompleted && attempts < maxAttempts) {
      await new Promise(resolve => setTimeout(resolve, 2000)) // 等待2秒
      attempts++
      
      try {
        const parsingResult = await getParsingResult(parsingTaskId)
        const status = parsingResult.data.status
        
        if (status === 'SUCCESS') {
          parsingCompleted = true
          parsingMessage.close()
          ElMessage.success('文档解析完成')
          console.log('文档解析完成，解析任务ID:', parsingTaskId)
        } else if (status === 'FAILED') {
          parsingCompleted = true
          parsingMessage.close()
          ElMessage.warning('文档解析失败，将使用文件名进行规则匹配')
        }
        // 如果状态是PROCESSING，继续等待
      } catch (error) {
        console.warn('获取解析结果失败，继续等待...', error)
        // 如果连续多次失败，可能是服务不可用
        if (attempts >= 5) {
          parsingMessage.close()
          ElMessage.warning('无法连接到解析服务，将使用文件名进行规则匹配')
          parsingCompleted = true
        }
      }
    }
    
    if (!parsingCompleted) {
      parsingMessage.close()
      ElMessage.warning('文档解析超时，将使用文件名进行规则匹配')
    }
    
    // 步骤3: 创建合规检查任务，传递解析任务ID
    const checkMessage = ElMessage({
      message: '正在创建合规检查任务...',
      type: 'info',
      duration: 0,
      showClose: false
    })
    
    const response = await createComplianceTask({
      taskType: 'DOCUMENT',
      targetType: 'DOCUMENT',
      targetContent: JSON.stringify({
        documentType: documentForm.value.documentType,
        fileName: fileName,
        parsingTaskId: parsingTaskId // 传递解析任务ID，后端会获取解析内容
      })
    })

    checkMessage.close()
    ElMessage.success({
      message: `检查任务已创建，任务ID: ${response.data.taskId}`,
      duration: 5000
    })
    
    showDocumentDialog.value = false
    documentForm.value = { documentType: '', file: null }
    documentFileList.value = []
    
    // 重新加载任务列表
    await loadTasks()

    pollResult(response.data.taskId)
  } catch (error: any) {
    loadingMessage.close()
    console.error('创建检查任务失败:', error)
    
    // 提供更详细的错误信息
    let errorMsg = '创建检查任务失败'
    if (error?.response) {
      const status = error.response.status
      if (status === 404) {
        errorMsg = '解析服务不可用（404），请确认解析服务已启动（端口8082）'
      } else if (status === 500) {
        errorMsg = '服务器内部错误（500），请查看后端日志'
      } else {
        errorMsg = `创建检查任务失败: ${error.response.data?.message || error.response.statusText || '未知错误'}`
      }
    } else if (error?.message) {
      errorMsg = `创建检查任务失败: ${error.message}`
    }
    
    ElMessage.error({
      message: errorMsg,
      duration: 6000
    })
  }
}

const pollResult = async (taskId: string) => {
  const maxAttempts = 30
  let attempts = 0

  const poll = setInterval(async () => {
    attempts++
    try {
      const response = await getComplianceResult(taskId)
      if (response.data.taskStatus === 'SUCCESS' || response.data.taskStatus === 'FAILED') {
        clearInterval(poll)
        currentTask.value = response.data
        showResultDialog.value = true
      } else if (attempts >= maxAttempts) {
        clearInterval(poll)
        ElMessage.warning('检查超时，请稍后查看结果')
      }
    } catch (error) {
      clearInterval(poll)
    }
  }, 2000)
}

const handleView = async (row: ComplianceTask) => {
  try {
    const response = await getComplianceResult(row.taskId)
    currentTask.value = response.data
    showResultDialog.value = true
  } catch (error) {
    ElMessage.error('获取检查结果失败')
  }
}

const getTaskTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    'PRODUCT_CLAUSE': '产品条款检查',
    'RATE': '费率检查',
    'DOCUMENT': '文档检查'
  }
  return typeMap[type] || type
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

const getRiskType = (risk: string) => {
  const riskMap: Record<string, string> = {
    '高风险': 'danger',
    '中风险': 'warning',
    '低风险': 'success'
  }
  return riskMap[risk] || 'info'
}

const handleGenerateReport = async () => {
  if (!currentTask.value) {
    ElMessage.warning('请先选择检查任务')
    return
  }

  generatingReport.value = true
  try {
    const options = {
      reportTitle: reportForm.value.reportTitle,
      companyName: reportForm.value.companyName,
      includeCover: reportForm.value.sections.includes('cover'),
      includeSummary: reportForm.value.sections.includes('summary'),
      includeDetails: reportForm.value.sections.includes('details'),
      includeAppendix: reportForm.value.sections.includes('appendix')
    }

    const response = await generateReport(currentTask.value.taskId, options)
    
    // 创建下载链接
    const blob = new Blob([response.data], { type: 'application/pdf' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `compliance_report_${currentTask.value.taskId}_${Date.now()}.pdf`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    ElMessage.success('报告生成成功')
    showReportDialog.value = false
  } catch (error: any) {
    console.error('生成报告失败:', error)
    ElMessage.error('生成报告失败: ' + (error.response?.data?.message || error.message))
  } finally {
    generatingReport.value = false
  }
}

onMounted(() => {
  loadTasks()
})
</script>

<style scoped>
.compliance-page {
  padding: 20px;
}

.quick-card {
  cursor: pointer;
  transition: all 0.3s;
}

.quick-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.quick-content {
  text-align: center;
  padding: 20px;
}

.quick-title {
  font-size: 18px;
  font-weight: bold;
  margin: 10px 0;
  color: #333;
}

.quick-desc {
  font-size: 14px;
  color: #666;
}
</style>


