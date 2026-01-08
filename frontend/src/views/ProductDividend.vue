<template>
  <div class="product-dividend-page">
    <!-- 数据采集管理 -->
    <el-card class="section-card" style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span>数据采集管理</span>
          <el-button type="primary" @click="showImportDialog = true">
            <el-icon><Upload /></el-icon>
            导入产品数据
          </el-button>
        </div>
      </template>

      <!-- 采集任务列表 -->
      <el-table :data="collectionTasks" v-loading="loadingTasks" stripe>
        <el-table-column prop="taskName" label="任务名称" width="200" />
        <el-table-column prop="productType" label="产品类型" width="120">
          <template #default="scope">
            <el-tag>{{ getProductTypeName(scope.row.productType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalCount" label="总记录数" width="100" />
        <el-table-column prop="successCount" label="成功" width="100">
          <template #default="scope">
            <span style="color: #67c23a">{{ scope.row.successCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="failedCount" label="失败" width="100">
          <template #default="scope">
            <span style="color: #f56c6c">{{ scope.row.failedCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ scope.row.createTime ? new Date(scope.row.createTime).toLocaleString('zh-CN') : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="viewTaskDetail(scope.row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 产品搜索和筛选 -->
    <el-card class="section-card" style="margin-bottom: 20px">
      <template #header>
        <span>产品搜索</span>
      </template>

      <el-form :model="searchForm" :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="产品名称、产品代码"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="保险公司">
          <el-select 
            v-model="searchForm.companyId" 
            placeholder="请选择"
            clearable
            filterable
            style="width: 200px"
            @focus="loadCompanies"
          >
            <el-option
              v-for="company in companies"
              :key="company.id"
              :label="company.companyName"
              :value="company.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="产品状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 150px">
            <el-option label="在售" value="ACTIVE" />
            <el-option label="停售" value="INACTIVE" />
            <el-option label="已停用" value="DISCONTINUED" />
          </el-select>
        </el-form-item>
        <el-form-item label="上市时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :loading="loading">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 产品列表 -->
    <el-card class="section-card">
      <template #header>
        <div class="card-header">
          <span>产品列表</span>
          <div>
            <el-button 
              type="primary" 
              :disabled="selectedProducts.length < 2"
              @click="showComparisonDialog = true"
            >
              <el-icon><DataAnalysis /></el-icon>
              对比产品 ({{ selectedProducts.length }})
            </el-button>
          </div>
        </div>
      </template>

      <!-- 产品卡片列表 -->
      <div v-loading="loading" class="product-card-list">
        <div 
          v-for="product in productList" 
          :key="product.id" 
          class="product-card"
          :class="{ 'product-card-selected': isProductSelected(product.id) }"
        >
          <!-- 卡片头部：产品名称 + 保险公司标签 -->
          <div class="product-card-header">
            <div class="product-name" @click="viewProductDetail(product)">
              {{ product.productName }}
            </div>
            <el-tag type="primary" effect="plain" class="company-tag">
              {{ product.companyName || '-' }}
            </el-tag>
          </div>

          <!-- 卡片内容：产品信息 -->
          <div class="product-card-body">
            <div class="product-info-grid">
              <div class="info-item">
                <span class="info-label">产品代码:</span>
                <span class="info-value">{{ product.productCode || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">保险期限:</span>
                <span class="info-value">{{ product.coveragePeriod || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">缴费期限:</span>
                <span class="info-value">{{ product.paymentPeriod || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">分红方式:</span>
                <span class="info-value">{{ product.dividendType || '现金分红' }}</span>
              </div>
            </div>

            <!-- 历史分红率 -->
            <div class="dividend-history">
              <span class="history-label">历史分红率:</span>
              <div class="history-tags">
                <!-- 优先使用 dividendHistory -->
                <template v-if="product.dividendHistory && product.dividendHistory.length > 0">
                  <el-tag 
                    v-for="(item, index) in product.dividendHistory.slice(0, 4)" 
                    :key="index"
                    :type="index === 0 ? 'primary' : 'info'"
                    effect="dark"
                    class="history-tag"
                  >
                    {{ item.year }}年: {{ formatRate(item.rate) }}%
                  </el-tag>
                </template>
                <!-- 其次使用 benefits -->
                <template v-else-if="product.benefits && product.benefits.length > 0">
                  <el-tag 
                    v-for="(item, index) in product.benefits.slice(0, 4)" 
                    :key="index"
                    :type="index === 0 ? 'primary' : 'info'"
                    effect="dark"
                    class="history-tag"
                  >
                    {{ item.year }}年: {{ formatRate(item.dividendRealizationRate || item.dividendRate) }}%
                  </el-tag>
                </template>
                <!-- 最后使用最新年份数据 -->
                <template v-else-if="product.latestYear && (product.latestDividendRealizationRate || product.latestDividendRate)">
                  <el-tag type="primary" effect="dark" class="history-tag">
                    {{ product.latestYear }}年: {{ formatRate(product.latestDividendRealizationRate || product.latestDividendRate) }}%
                  </el-tag>
                </template>
                <span v-else class="no-data">暂无数据</span>
              </div>
            </div>
          </div>

          <!-- 卡片底部：操作按钮 -->
          <div class="product-card-footer">
            <el-button link type="primary" @click="viewProductDetail(product)">
              查看详情
            </el-button>
            <el-button 
              link 
              :type="isProductSelected(product.id) ? 'danger' : 'primary'" 
              @click="toggleProductSelection(product)"
            >
              {{ isProductSelected(product.id) ? '取消对比' : '加入对比' }}
            </el-button>
            <el-button link type="success" @click="generateClauseFromProduct(product)">
              <el-icon><Document /></el-icon>
              生成条款
            </el-button>
          </div>
        </div>

        <!-- 空状态 -->
        <el-empty v-if="!loading && productList.length === 0" description="暂无产品数据" />
      </div>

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

    <!-- 数据导入对话框 -->
    <el-dialog v-model="showImportDialog" title="导入产品数据" width="800px">
      <el-form :model="importForm" label-width="120px">
        <el-form-item label="任务名称" required>
          <el-input v-model="importForm.taskName" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="产品类型" required>
          <el-select v-model="importForm.productType" disabled>
            <el-option label="分红险" value="DIVIDEND" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据来源" required>
          <el-select v-model="importForm.dataSource">
            <el-option label="手动导入（JSON）" value="MANUAL" />
            <el-option label="Excel/CSV文件导入" value="EXCEL" />
            <el-option label="API接口" value="API" />
          </el-select>
        </el-form-item>
        <el-form-item label="上传文件" v-if="importForm.dataSource === 'EXCEL'">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :on-change="handleFileChange"
            :limit="1"
            accept=".xlsx,.xls,.csv"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              选择文件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">支持 .xlsx、.xls 和 .csv 格式文件</div>
            </template>
          </el-upload>
          <div v-if="selectedFile" style="margin-top: 10px">
            <el-tag>{{ selectedFile.name }}</el-tag>
            <el-button link type="danger" @click="selectedFile = null" style="margin-left: 10px">移除</el-button>
          </div>
        </el-form-item>
        <el-form-item label="产品数据" required v-if="importForm.dataSource === 'MANUAL'">
          <el-input
            v-model="importForm.jsonData"
            type="textarea"
            :rows="15"
            placeholder='请输入JSON格式的产品数据，例如：
[
  {
    "companyCode": "PICC",
    "companyName": "中国人民保险",
    "productCode": "DIV-001",
    "productName": "稳健分红型保险A",
    "launchDate": "2024-01-01",
    "minCoverage": 100000,
    "maxCoverage": 1000000,
    "benefits": [
      {
        "year": 2024,
        "dividendRate": 3.5,
        "yieldRate": 4.2
      }
    ]
  }
]'
          />
          <div style="margin-top: 10px">
            <el-button @click="showJsonTemplate = true">查看JSON模板</el-button>
            <el-button @click="validateJson">验证JSON格式</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showImportDialog = false">取消</el-button>
        <el-button type="primary" @click="handleImport" :loading="importing">
          开始导入
        </el-button>
      </template>
    </el-dialog>

    <!-- 产品对比对话框 -->
    <el-dialog v-model="showComparisonDialog" title="产品对比分析" width="90%" :close-on-click-modal="false">
      <div v-if="comparisonResult">
        <el-tabs v-model="comparisonTab">
          <el-tab-pane label="基本信息对比" name="basic">
            <el-table :data="comparisonResult.products" border>
              <el-table-column prop="productName" label="产品名称" width="200" fixed="left" />
              <el-table-column prop="companyName" label="保险公司" width="150" />
              <el-table-column prop="productCode" label="产品代码" width="150" />
              <el-table-column prop="launchDate" label="上市日期" width="120" />
              <el-table-column label="年份" width="100" align="center">
                <template #default="scope">
                  <el-tag v-if="scope.row.latestYear" type="success" effect="dark" size="large">
                    {{ scope.row.latestYear }}年
                  </el-tag>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column label="分红比例" width="140" align="center">
                <template #default="scope">
                  <div v-if="scope.row.latestDividendRealizationRate || scope.row.latestDividendRate" class="dividend-rate-cell">
                    <span class="dividend-rate-value">
                      {{ formatRate(scope.row.latestDividendRealizationRate || scope.row.latestDividendRate) }}
                    </span>
                    <span class="dividend-rate-unit">%</span>
                    <div v-if="scope.row.cumulativeDividendRate" class="cumulative-rate-hint" title="累计红利实现率">
                      (累计: {{ formatRate(scope.row.cumulativeDividendRate) }}%)
                    </div>
                  </div>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column prop="minCoverage" label="最低保额" width="120">
                <template #default="scope">
                  {{ formatAmount(scope.row.minCoverage) }}
                </template>
              </el-table-column>
              <el-table-column prop="maxCoverage" label="最高保额" width="120">
                <template #default="scope">
                  {{ formatAmount(scope.row.maxCoverage) }}
                </template>
              </el-table-column>
              <el-table-column prop="paymentPeriod" label="缴费期" width="120" />
              <el-table-column prop="coveragePeriod" label="保障期" width="120" />
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="收益对比" name="benefit">
            <el-empty description="收益对比功能开发中..." />
          </el-tab-pane>
          <el-tab-pane label="费率对比" name="rate">
            <el-empty description="费率对比功能开发中..." />
          </el-tab-pane>
          <el-tab-pane label="条款对比" name="clause">
            <el-empty description="条款对比功能开发中..." />
          </el-tab-pane>
        </el-tabs>
        <div style="margin-top: 20px; text-align: right">
          <el-button @click="exportComparison">导出对比结果</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 产品详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="产品详情" width="80%">
      <div v-if="currentProduct">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="产品代码">{{ currentProduct.productCode }}</el-descriptions-item>
          <el-descriptions-item label="产品名称">{{ currentProduct.productName }}</el-descriptions-item>
          <el-descriptions-item label="保险公司">{{ currentProduct.companyName }}</el-descriptions-item>
          <el-descriptions-item label="产品类型">{{ getProductTypeName(currentProduct.productType) }}</el-descriptions-item>
          <el-descriptions-item label="上市日期">{{ currentProduct.launchDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="产品状态">
            <el-tag :type="getStatusType(currentProduct.status)">
              {{ getStatusName(currentProduct.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="保额范围">
            {{ formatAmount(currentProduct.minCoverage) }} - {{ formatAmount(currentProduct.maxCoverage) }}
          </el-descriptions-item>
          <el-descriptions-item label="保费范围">
            {{ formatAmount(currentProduct.minPremium) }} - {{ formatAmount(currentProduct.maxPremium) }}
          </el-descriptions-item>
          <el-descriptions-item label="缴费期">{{ currentProduct.paymentPeriod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="保障期">{{ currentProduct.coveragePeriod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="投保年龄">{{ currentProduct.ageRange || '-' }}</el-descriptions-item>
          <el-descriptions-item label="产品描述" :span="2">
            {{ currentProduct.productDescription || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- JSON模板对话框 -->
    <el-dialog v-model="showJsonTemplate" title="JSON数据模板" width="600px">
      <pre style="background: #f5f5f5; padding: 15px; border-radius: 4px; overflow-x: auto;">{{ jsonTemplate }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Search, DataAnalysis, Document } from '@element-plus/icons-vue'
import { 
  searchProducts, 
  compareProducts, 
  importProducts, 
  getCollectionTask,
  getCollectionTasks,
  getCompanies,
  getProduct
} from '../api/product'
import type { Product, ProductSearchRequest, DataCollectionTask, InsuranceCompany } from '../api/product'

const loading = ref(false)
const loadingTasks = ref(false)
const importing = ref(false)
const productList = ref<Product[]>([])
const collectionTasks = ref<DataCollectionTask[]>([])
const companies = ref<InsuranceCompany[]>([])
const selectedProducts = ref<Product[]>([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const dateRange = ref<string[]>([])
const selectedFile = ref<File | null>(null)
const uploadRef = ref()

const searchForm = ref<ProductSearchRequest>({
  keyword: '',
  productType: 'DIVIDEND',
  companyId: undefined,
  status: undefined,
  startDate: undefined,
  endDate: undefined,
  page: 0,
  size: 20,
  sortBy: 'launchDate',
  sortOrder: 'DESC'
})

const importForm = ref({
  taskName: '',
  productType: 'DIVIDEND',
  dataSource: 'MANUAL',
  jsonData: ''
})

const showImportDialog = ref(false)
const showComparisonDialog = ref(false)
const showDetailDialog = ref(false)
const showJsonTemplate = ref(false)
const comparisonTab = ref('basic')
const currentProduct = ref<Product | null>(null)
const comparisonResult = ref<any>(null)
const router = useRouter()

const jsonTemplate = `[
  {
    "companyCode": "PICC",
    "companyName": "中国人民保险集团股份有限公司",
    "companyType": "综合",
    "productCode": "DIV-001",
    "productName": "稳健分红型保险A",
    "productCategory": "分红险",
    "approvalNumber": "保监许可[2024]001号",
    "launchDate": "2024-01-01",
    "minCoverage": 100000,
    "maxCoverage": 1000000,
    "minPremium": 5000,
    "maxPremium": 50000,
    "paymentPeriod": "趸交、5年、10年、20年",
    "coveragePeriod": "终身",
    "ageRange": "0-65岁",
    "productDescription": "稳健分红型保险产品",
    "benefits": [
      {
        "year": 2024,
        "dividendRate": 3.5,
        "dividendAmount": 3500,
        "yieldRate": 4.2,
        "cashValue": 105000,
        "surrenderValue": 100000
      },
      {
        "year": 2023,
        "dividendRate": 3.2,
        "dividendAmount": 3200,
        "yieldRate": 3.8,
        "cashValue": 103000,
        "surrenderValue": 98000
      }
    ]
  }
]`

onMounted(() => {
  loadProducts()
  loadCollectionTasks()
  loadCompanies()
})

const loadProducts = async () => {
  loading.value = true
  try {
    const request = {
      ...searchForm.value,
      page: currentPage.value - 1,
      size: pageSize.value,
      startDate: dateRange.value?.[0],
      endDate: dateRange.value?.[1]
    }
    const response = await searchProducts(request)
    productList.value = response.data.content || []
    total.value = response.data.totalElements || 0
    
    // 调试：检查 benefits 数据
    if (productList.value.length > 0) {
      console.log('第一个产品的完整数据:', JSON.stringify(productList.value[0], null, 2))
      console.log('第一个产品的 benefits:', productList.value[0].benefits)
    }
  } catch (error: any) {
    console.error('加载产品列表失败:', error)
    ElMessage.error('加载产品列表失败: ' + (error.response?.data?.message || error.message))
  } finally {
    loading.value = false
  }
}

const loadCollectionTasks = async () => {
  loadingTasks.value = true
  try {
    const response = await getCollectionTasks({ productType: 'DIVIDEND' })
    collectionTasks.value = response.data || []
  } catch (error: any) {
    console.error('加载采集任务失败:', error)
    collectionTasks.value = []
  } finally {
    loadingTasks.value = false
  }
}

const loadCompanies = async () => {
  try {
    const response = await getCompanies()
    companies.value = response.data || []
  } catch (error: any) {
    console.error('加载保险公司列表失败:', error)
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadProducts()
}

const handleReset = () => {
  searchForm.value = {
    keyword: '',
    productType: 'DIVIDEND',
    companyId: undefined,
    status: undefined,
    startDate: undefined,
    endDate: undefined,
    page: 0,
    size: 20,
    sortBy: 'launchDate',
    sortOrder: 'DESC'
  }
  dateRange.value = []
  handleSearch()
}

const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  currentPage.value = 1
  loadProducts()
}

const handlePageChange = (newPage: number) => {
  currentPage.value = newPage
  loadProducts()
}

const handleSelectionChange = (selection: Product[]) => {
  selectedProducts.value = selection
}

const toggleProductSelection = (product: Product) => {
  const index = selectedProducts.value.findIndex(p => p.id === product.id)
  if (index >= 0) {
    selectedProducts.value.splice(index, 1)
  } else {
    selectedProducts.value.push(product)
  }
}

const isProductSelected = (productId: number) => {
  return selectedProducts.value.some(p => p.id === productId)
}

const handleFileChange = (file: any) => {
  selectedFile.value = file.raw
}

const handleImport = async () => {
  if (!importForm.value.taskName?.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }

  importing.value = true

  try {
    if (importForm.value.dataSource === 'EXCEL') {
      // Excel文件导入
      if (!selectedFile.value) {
        ElMessage.warning('请选择Excel文件')
        importing.value = false
        return
      }

      const formData = new FormData()
      formData.append('file', selectedFile.value)
      formData.append('productType', importForm.value.productType)

      const response = await fetch('/api/v1/excel-import/import', {
        method: 'POST',
        body: formData
      })

      const result = await response.json()
      
      if (!response.ok) {
        throw new Error(result.error || '导入失败')
      }

      ElMessage.success(
        `Excel导入完成！成功: ${result.successCount}条，失败: ${result.failedCount}条`
      )
      
      if (result.errors && result.errors.length > 0) {
        console.warn('导入错误:', result.errors)
        if (result.errors.length <= 10) {
          ElMessage.warning('部分数据导入失败，请查看控制台')
        }
      }

      showImportDialog.value = false
      selectedFile.value = null
      importForm.value = {
        taskName: '',
        productType: 'DIVIDEND',
        dataSource: 'MANUAL',
        jsonData: ''
      }
      
      // 刷新产品列表
      loadProducts()
      loadCollectionTasks()
    } else {
      // JSON手动导入
      if (!importForm.value.jsonData?.trim()) {
        ElMessage.warning('请输入产品数据')
        importing.value = false
        return
      }

      let products
      try {
        products = JSON.parse(importForm.value.jsonData)
      } catch (e) {
        ElMessage.error('JSON格式错误，请检查数据格式')
        importing.value = false
        return
      }

      const request = {
        taskName: importForm.value.taskName,
        productType: importForm.value.productType,
        dataSource: importForm.value.dataSource,
        products: products
      }

      const response = await importProducts(request)
      ElMessage.success('数据导入任务已创建，任务ID: ' + response.data.taskId)
      showImportDialog.value = false
      importForm.value = {
        taskName: '',
        productType: 'DIVIDEND',
        dataSource: 'MANUAL',
        jsonData: ''
      }
      
      // 轮询任务状态
      pollTaskStatus(response.data.taskId)
      loadCollectionTasks()
    }
  } catch (error: any) {
    console.error('导入产品数据失败:', error)
    ElMessage.error('导入产品数据失败: ' + (error.message || error.response?.data?.message || '未知错误'))
  } finally {
    importing.value = false
  }
}

const pollTaskStatus = async (taskId: string) => {
  const maxAttempts = 30
  let attempts = 0

  const poll = setInterval(async () => {
    attempts++
    try {
      const response = await getCollectionTask(taskId)
      const task = response.data
      
      if (task.status === 'SUCCESS' || task.status === 'FAILED') {
        clearInterval(poll)
        if (task.status === 'SUCCESS') {
          ElMessage.success(`数据导入完成，成功: ${task.successCount}, 失败: ${task.failedCount}`)
          loadProducts()
        } else {
          ElMessage.error('数据导入失败: ' + (task.errorMessage || '未知错误'))
        }
        loadCollectionTasks()
      } else if (attempts >= maxAttempts) {
        clearInterval(poll)
        ElMessage.warning('数据导入超时，请稍后查看结果')
        loadCollectionTasks()
      }
    } catch (error) {
      clearInterval(poll)
      console.error('获取任务状态失败:', error)
    }
  }, 2000)
}

const validateJson = () => {
  try {
    JSON.parse(importForm.value.jsonData)
    ElMessage.success('JSON格式正确')
  } catch (e: any) {
    ElMessage.error('JSON格式错误: ' + e.message)
  }
}

const viewProductDetail = async (product: Product) => {
  try {
    const response = await getProduct(product.id)
    currentProduct.value = response.data
    showDetailDialog.value = true
  } catch (error: any) {
    console.error('获取产品详情失败:', error)
    ElMessage.error('获取产品详情失败')
  }
}

const generateClauseFromProduct = (product: Product) => {
  // 跳转到条款生成页面，并传递产品ID
  router.push({
    path: '/product/clause-generate',
    query: {
      productId: product.id.toString(),
      productType: product.productType || 'DIVIDEND'
    }
  })
}

const viewTaskDetail = (task: DataCollectionTask) => {
  ElMessageBox.alert(
    `任务名称: ${task.taskName}\n` +
    `状态: ${getStatusName(task.status)}\n` +
    `总记录数: ${task.totalCount}\n` +
    `成功: ${task.successCount}\n` +
    `失败: ${task.failedCount}\n` +
    (task.errorMessage ? `错误信息: ${task.errorMessage}` : ''),
    '任务详情'
  )
}

watch(showComparisonDialog, async (newVal) => {
  if (newVal && selectedProducts.value.length >= 2) {
    try {
      const request = {
        productIds: selectedProducts.value.map(p => p.id),
        comparisonType: 'ALL'
      }
      const response = await compareProducts(request)
      comparisonResult.value = response.data
    } catch (error: any) {
      console.error('产品对比失败:', error)
      ElMessage.error('产品对比失败: ' + (error.response?.data?.message || error.message))
      showComparisonDialog.value = false
    }
  }
})

const exportComparison = () => {
  ElMessage.info('导出功能开发中...')
}

const getProductTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    'DIVIDEND': '分红险',
    'UNIVERSAL': '万能险',
    'INVESTMENT': '投连险'
  }
  return typeMap[type] || type
}

const getStatusName = (status: string) => {
  const statusMap: Record<string, string> = {
    'ACTIVE': '在售',
    'INACTIVE': '停售',
    'DISCONTINUED': '已停用',
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'SUCCESS': '成功',
    'FAILED': '失败'
  }
  return statusMap[status] || status
}

const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    'ACTIVE': 'success',
    'INACTIVE': 'warning',
    'DISCONTINUED': 'info',
    'PENDING': 'info',
    'PROCESSING': 'warning',
    'SUCCESS': 'success',
    'FAILED': 'danger'
  }
  return statusMap[status] || 'info'
}

const formatAmount = (amount?: number) => {
  if (!amount) return '-'
  if (amount >= 10000) {
    return (amount / 10000).toFixed(2) + '万'
  }
  return amount.toFixed(2)
}

const formatRate = (rate?: number) => {
  if (!rate) return '-'
  return rate.toFixed(2)
}
</script>

<style scoped>
.product-dividend-page {
  padding: 0;
}

.section-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 0;
}

/* 产品卡片列表样式 */
.product-card-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.product-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  background: #fff;
  transition: all 0.3s ease;
}

.product-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
}

.product-card-selected {
  border-color: #409eff;
  background: #f0f9ff;
}

/* 卡片头部 */
.product-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.product-name {
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
  cursor: pointer;
  flex: 1;
  margin-right: 16px;
}

.product-name:hover {
  color: #66b1ff;
  text-decoration: underline;
}

.company-tag {
  flex-shrink: 0;
  font-size: 14px;
  padding: 8px 16px;
  border-radius: 20px;
}

/* 卡片内容 */
.product-card-body {
  margin-bottom: 16px;
}

.product-info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 40px;
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: center;
}

.info-label {
  color: #909399;
  font-size: 14px;
  min-width: 70px;
}

.info-value {
  color: #303133;
  font-size: 14px;
}

/* 历史分红率 */
.dividend-history {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.history-label {
  color: #909399;
  font-size: 14px;
  white-space: nowrap;
  line-height: 28px;
}

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.history-tag {
  font-size: 13px;
  padding: 6px 12px;
  border-radius: 16px;
}

.no-data {
  color: #c0c4cc;
  font-size: 14px;
  line-height: 28px;
}

/* 卡片底部操作 */
.product-card-footer {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.product-card-footer .el-button {
  font-size: 14px;
}

/* 保留旧的分红率单元格样式（用于对比弹窗） */
.dividend-rate-cell {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 2px;
}

.dividend-rate-value {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
  line-height: 1;
}

.dividend-rate-unit {
  font-size: 14px;
  color: #f56c6c;
  font-weight: 600;
}

.cumulative-rate-hint {
  font-size: 11px;
  color: #909399;
  margin-top: 2px;
  line-height: 1.2;
}
</style>
