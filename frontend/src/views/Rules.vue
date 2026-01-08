<template>
  <div class="rules-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>规则引擎</span>
          <div>
            <el-button v-if="activeTab === 'list'" type="primary" @click="showAddDialog = true">
              <el-icon><Plus /></el-icon>
              新增规则
            </el-button>
            <el-button v-if="activeTab === 'match'" type="primary" @click="handleStartMatch" :loading="matching">
              <el-icon><Search /></el-icon>
              开始匹配
            </el-button>
          </div>
        </div>
      </template>

      <!-- Tab切换 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="规则列表" name="list">
          <!-- 搜索栏 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="规则分类">
          <el-select v-model="ruleCategory" placeholder="请选择" clearable @change="loadRules">
            <el-option label="条款合规" value="条款合规" />
            <el-option label="费率合规" value="费率合规" />
            <el-option label="文档合规" value="文档合规" />
            <el-option label="信息披露" value="信息披露" />
            <el-option label="销售行为规则" value="销售行为规则" />
            <el-option label="数据真实性规则" value="数据真实性规则" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadRules">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 规则列表 -->
      <el-table
        :data="ruleList"
        v-loading="loading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="ruleCode" label="规则编码" width="150" />
        <el-table-column prop="ruleName" label="规则名称" width="250" />
        <el-table-column prop="ruleCategory" label="规则分类" width="150" />
        <el-table-column prop="ruleType" label="规则类型" width="120" />
        <el-table-column prop="priority" label="优先级" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">
              {{ scope.row.status === 'ACTIVE' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="effectiveDate" label="生效日期" width="120" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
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
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
        </el-tab-pane>

        <el-tab-pane label="规则匹配" name="match">
          <!-- 规则匹配界面 -->
          <el-alert
            type="info"
            :closable="false"
            style="margin-bottom: 20px"
          >
            <template #title>
              <span>提示：文档解析功能请在"法规知识库"页面进行，本页面仅用于规则匹配</span>
            </template>
          </el-alert>
          
          <el-form :model="matchForm" label-width="120px" style="margin-top: 20px">
            <el-form-item label="选择已解析文档" required>
              <el-select
                v-model="matchForm.parsingTaskId"
                placeholder="请选择已解析的文档"
                filterable
                style="width: 100%"
                @change="handleParsingTaskSelect"
              >
                <el-option
                  v-for="task in parsingTasks"
                  :key="task.taskId"
                  :label="`${task.fileName} (${task.taskStatus})`"
                  :value="task.taskId"
                />
              </el-select>
              <div style="font-size: 12px; color: #909399; margin-top: 5px">
                提示：请先在"法规知识库"页面上传并解析文档，然后在此处选择已解析的文档进行规则匹配
              </div>
            </el-form-item>

            <el-form-item label="规则分类" required>
              <el-checkbox-group v-model="matchForm.ruleCategories">
                <el-checkbox value="条款合规">条款合规</el-checkbox>
                <el-checkbox value="费率合规">费率合规</el-checkbox>
                <el-checkbox value="文档合规">文档合规</el-checkbox>
                <el-checkbox value="信息披露">信息披露</el-checkbox>
                <el-checkbox value="销售行为规则">销售行为规则</el-checkbox>
                <el-checkbox value="数据真实性规则">数据真实性规则</el-checkbox>
              </el-checkbox-group>
            </el-form-item>

            <el-form-item label="匹配模式">
              <el-radio-group v-model="matchForm.matchMode">
                <el-radio value="keyword">关键词匹配</el-radio>
                <el-radio value="semantic">语义匹配</el-radio>
                <el-radio value="both">双重匹配</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-form>

          <!-- 匹配结果 -->
          <el-card v-if="matchResults.length > 0" style="margin-top: 20px">
            <template #header>
              <div class="card-header">
                <span>匹配结果</span>
                <el-tag type="success">匹配到 {{ matchResults.length }} 条规则</el-tag>
              </div>
            </template>
            <el-table :data="matchResults" stripe>
              <el-table-column prop="ruleCode" label="规则编码" width="180" />
              <el-table-column prop="ruleName" label="规则名称" width="300" />
              <el-table-column prop="ruleCategory" label="规则分类" width="150" />
              <el-table-column prop="ruleType" label="规则类型" width="120" />
              <el-table-column label="风险等级" width="120">
                <template #default="scope">
                  <el-tag :type="getRiskLevelType(scope.row.riskLevel)">
                    {{ scope.row.riskLevel || '中风险' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="匹配位置" width="200">
                <template #default="scope">
                  <el-button link type="primary" @click="showMatchDetail(scope.row)">
                    查看详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 新增/编辑规则对话框 -->
    <el-dialog
      v-model="showAddDialog"
      :title="editingRule ? '编辑规则' : '新增规则'"
      width="800px"
    >
      <el-form :model="ruleForm" label-width="120px">
        <el-form-item label="规则编码" required>
          <el-input v-model="ruleForm.ruleCode" placeholder="请输入规则编码" />
        </el-form-item>
        <el-form-item label="规则名称" required>
          <el-input v-model="ruleForm.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="规则分类" required>
          <el-select v-model="ruleForm.ruleCategory" placeholder="请选择规则分类">
            <el-option label="条款合规" value="条款合规">
              <span>条款合规</span>
              <span style="float: right; color: #8492a6; font-size: 13px">检查产品条款是否符合监管要求</span>
            </el-option>
            <el-option label="费率合规" value="费率合规">
              <span>费率合规</span>
              <span style="float: right; color: #8492a6; font-size: 13px">检查保险费率是否合规</span>
            </el-option>
            <el-option label="文档合规" value="文档合规">
              <span>文档合规</span>
              <span style="float: right; color: #8492a6; font-size: 13px">检查业务文档是否符合要求</span>
            </el-option>
            <el-option label="信息披露" value="信息披露">
              <span>信息披露</span>
              <span style="float: right; color: #8492a6; font-size: 13px">检查信息披露是否完整准确</span>
            </el-option>
            <el-option label="销售行为规则" value="销售行为规则">
              <span>销售行为规则</span>
              <span style="float: right; color: #8492a6; font-size: 13px">检查销售行为是否合规</span>
            </el-option>
            <el-option label="数据真实性规则" value="数据真实性规则">
              <span>数据真实性规则</span>
              <span style="float: right; color: #8492a6; font-size: 13px">检查数据是否真实准确</span>
            </el-option>
          </el-select>
          <div style="font-size: 12px; color: #909399; margin-top: 5px">
            提示：规则分类用于在合规检查时筛选适用的规则
          </div>
        </el-form-item>
        <el-form-item label="规则类型">
          <el-select v-model="ruleForm.ruleType" placeholder="请选择">
            <el-option label="禁止性" value="禁止性" />
            <el-option label="义务性" value="义务性" />
            <el-option label="处罚性" value="处罚性" />
          </el-select>
        </el-form-item>
        <el-form-item label="规则表达式">
          <el-input 
            v-model="ruleForm.ruleExpression" 
            type="textarea" 
            :rows="3"
            placeholder="请输入正则表达式，例如：(费率表|条款费率).*?(未备案|未经批准)"
          />
          <div style="font-size: 12px; color: #909399; margin-top: 5px">
            支持正则表达式，用于精确匹配违规内容
          </div>
        </el-form-item>
        <el-form-item label="规则内容">
          <el-input v-model="ruleForm.ruleContent" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="优先级">
          <el-input-number v-model="ruleForm.priority" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="ruleForm.status">
            <el-radio value="ACTIVE">启用</el-radio>
            <el-radio value="INACTIVE">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="submitRule">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { getRules, getRulesByCategory, createRule, updateRule, deleteRule, matchRules } from '../api/rule'
import { getParsingTasks, getParsingResult } from '../api/parsing'
import type { Rule } from '../api/rule'
import type { ParsingTask } from '../api/parsing'

const loading = ref(false)
const ruleCategory = ref('')
const ruleList = ref<Rule[]>([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const showAddDialog = ref(false)
const editingRule = ref<Rule | null>(null)

// 规则匹配相关
const activeTab = ref('list')
const matching = ref(false)
const matchResults = ref<any[]>([])
const parsingTasks = ref<ParsingTask[]>([])
const matchForm = ref({
  parsingTaskId: '',
  ruleCategories: [] as string[],
  matchMode: 'keyword' // keyword, semantic, both
})

const ruleForm = ref({
  ruleCode: '',
  ruleName: '',
  ruleCategory: '',
  ruleType: '',
  ruleExpression: '',
  ruleContent: '',
  priority: 0,
  status: 'ACTIVE'
})

const loadRules = async () => {
  loading.value = true
  const startTime = Date.now()
  try {
    console.log('开始加载规则列表...')
    if (ruleCategory.value) {
      console.log('按分类查询:', ruleCategory.value)
      const response = await getRulesByCategory(ruleCategory.value)
      ruleList.value = response.data || []
      total.value = response.data?.length || 0
      console.log('按分类查询完成，耗时:', Date.now() - startTime, 'ms, 结果数量:', ruleList.value.length)
    } else {
      console.log('分页查询，page:', currentPage.value - 1, 'size:', pageSize.value)
      const response = await getRules({
        page: currentPage.value - 1,
        size: pageSize.value
      })
      ruleList.value = response.data?.content || []
      total.value = response.data?.totalElements || 0
      console.log('分页查询完成，耗时:', Date.now() - startTime, 'ms, 结果数量:', ruleList.value.length)
    }
  } catch (error: any) {
    console.error('加载规则列表失败:', error)
    
    let errorMsg = '加载规则列表失败'
    
    // 判断错误类型
    if (error?.code === 'ECONNABORTED' || error?.message?.includes('timeout')) {
      // 超时错误
      errorMsg = '请求超时，规则引擎服务可能未启动或响应缓慢。请检查：\n1. 规则引擎服务（端口8083）是否已启动\n2. 网络连接是否正常'
    } else if (error?.response?.status === 404) {
      // 404错误
      errorMsg = '规则引擎服务未启动，请检查后端服务（端口8083）'
    } else if (error?.response?.status === 500) {
      // 服务器错误
      errorMsg = '服务器内部错误，请查看后端日志'
    } else if (error?.response?.status) {
      // 其他HTTP错误
      errorMsg = `请求失败 (${error.response.status}): ${error?.response?.data?.message || error.message}`
    } else if (error?.message) {
      // 网络错误或其他错误
      if (error.message.includes('Network Error') || error.message.includes('ERR_CONNECTION_REFUSED')) {
        errorMsg = '无法连接到规则引擎服务，请确认服务已启动（端口8083）'
      } else {
        errorMsg = error.message
      }
    }
    
    ElMessage.error(errorMsg)
    // 设置默认值，避免页面崩溃
    ruleList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  ruleCategory.value = ''
  currentPage.value = 1
  loadRules()
}

const handleEdit = (row: Rule) => {
  editingRule.value = row
  ruleForm.value = {
    ruleCode: row.ruleCode,
    ruleName: row.ruleName,
    ruleCategory: row.ruleCategory,
    ruleType: row.ruleType || '',
    ruleExpression: row.ruleExpression || '',
    ruleContent: row.ruleContent || '',
    priority: row.priority || 0,
    status: row.status
  }
  showAddDialog.value = true
}

const handleDelete = async (row: Rule) => {
  try {
    await ElMessageBox.confirm('确定要删除该规则吗？', '提示', {
      type: 'warning'
    })
    await deleteRule(row.id)
    ElMessage.success('删除成功')
    loadRules()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除规则失败:', error)
      const errorMsg = error?.response?.data?.message || error?.message || '删除规则失败'
      ElMessage.error(`删除规则失败: ${errorMsg}`)
    }
  }
}

const submitRule = async () => {
  if (!ruleForm.value.ruleCode || !ruleForm.value.ruleName) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  try {
    if (editingRule.value) {
      // 更新规则
      await updateRule(editingRule.value.id, ruleForm.value as Rule)
      ElMessage.success('更新成功')
    } else {
      // 创建规则
      await createRule(ruleForm.value as Rule)
      ElMessage.success('创建成功')
    }
    
    showAddDialog.value = false
    editingRule.value = null
    ruleForm.value = {
      ruleCode: '',
      ruleName: '',
      ruleCategory: '',
      ruleType: '',
      ruleExpression: '',
      ruleContent: '',
      priority: 0,
      status: 'ACTIVE'
    }
    loadRules()
  } catch (error: any) {
    console.error('保存规则失败:', error)
    const errorMsg = error?.response?.data?.message || error?.message || '保存规则失败'
    ElMessage.error(`保存规则失败: ${errorMsg}`)
  }
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadRules()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  loadRules()
}

const handleTabChange = (tabName: string) => {
  if (tabName === 'match' && parsingTasks.value.length === 0) {
    loadParsingTasks()
  }
}

const loadParsingTasks = async () => {
  try {
    const response = await getParsingTasks({ page: 0, size: 100 })
    parsingTasks.value = response.data?.content || []
  } catch (error: any) {
    console.error('加载解析任务失败:', error)
    // 静默失败，不影响页面使用
    parsingTasks.value = []
    if (error?.response?.status !== 404) {
      // 404错误不显示提示（可能是服务未启动）
      ElMessage.warning('加载解析任务列表失败，请稍后重试')
    }
  }
}

const handleParsingTaskSelect = async (taskId: string) => {
  try {
    const response = await getParsingResult(taskId)
    if (!response.data.parsedContent) {
      ElMessage.warning('该解析任务没有内容，请选择其他文档')
    }
  } catch (error) {
    ElMessage.error('获取解析内容失败')
  }
}

const handleStartMatch = async () => {
  // 验证输入
  if (matchForm.value.ruleCategories.length === 0) {
    ElMessage.warning('请至少选择一个规则分类')
    return
  }

  // 验证是否选择了已解析文档
  if (!matchForm.value.parsingTaskId) {
    ElMessage.warning('请选择已解析的文档')
    return
  }
  
  // 获取解析内容
  let content = ''
  try {
    const response = await getParsingResult(matchForm.value.parsingTaskId)
    content = response.data.parsedContent || ''
    if (!content) {
      ElMessage.warning('该解析任务没有内容，请选择其他文档')
      return
    }
  } catch (error) {
    ElMessage.error('获取解析内容失败')
    return
  }

  matching.value = true
  try {
    console.log('开始规则匹配，内容长度:', content.length, '规则分类:', matchForm.value.ruleCategories)
    const response = await matchRules({
      content: content,
      ruleCategories: matchForm.value.ruleCategories
    })
    console.log('规则匹配响应:', response)
    matchResults.value = response.data || []
    
    if (matchResults.value.length === 0) {
      ElMessage.info('未匹配到任何规则')
    } else {
      ElMessage.success(`匹配到 ${matchResults.value.length} 条规则`)
    }
  } catch (error: any) {
    console.error('规则匹配错误:', error)
    const errorMessage = error.response?.data?.message || error.message || '规则匹配失败'
    if (error.response?.status === 404) {
      ElMessage.error('规则匹配接口不存在，请检查后端服务是否启动')
    } else if (error.response?.status === 500) {
      ElMessage.error('服务器内部错误: ' + errorMessage)
    } else if (error.code === 'ECONNREFUSED' || error.message?.includes('Network Error')) {
      ElMessage.error('无法连接到规则引擎服务，请检查服务是否启动（端口8083）')
    } else {
      ElMessage.error('规则匹配失败: ' + errorMessage)
    }
  } finally {
    matching.value = false
  }
}

const getRiskLevelType = (level: string) => {
  if (level === '高风险') return 'danger'
  if (level === '中风险') return 'warning'
  return 'info'
}

const showMatchDetail = (rule: any) => {
  ElMessage.info('匹配详情功能开发中')
}

// 检查服务是否可用
const checkServiceHealth = async () => {
  try {
    // 尝试一个简单的请求来检查服务是否可用
    const response = await getRules({ page: 0, size: 1 })
    return true
  } catch (error: any) {
    return false
  }
}

onMounted(async () => {
  // 延迟加载，给服务启动时间
  await new Promise(resolve => setTimeout(resolve, 500))
  loadRules()
})
</script>

<style scoped>
.rules-page {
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

