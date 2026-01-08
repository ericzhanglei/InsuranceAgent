<template>
  <div class="clause-generation-page">
    <!-- 已生成的条款列表 -->
    <el-card class="section-card" style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span>已生成的条款</span>
          <el-button type="primary" size="small" @click="loadGeneratedClauses" :loading="loadingClauses">
            刷新列表
          </el-button>
        </div>
      </template>

      <el-table 
        v-if="generatedClauses.length > 0"
        :data="generatedClauses" 
        stripe
        style="width: 100%"
        @row-click="loadClause"
      >
        <el-table-column prop="productName" label="产品名称" width="200" />
        <el-table-column prop="productType" label="产品类型" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.productType === 'DIVIDEND'" type="success">分红险</el-tag>
            <el-tag v-else-if="scope.row.productType === 'UNIVERSAL'" type="warning">万能险</el-tag>
            <el-tag v-else-if="scope.row.productType === 'INVESTMENT'" type="info">投连险</el-tag>
            <span v-else>{{ scope.row.productType }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="insuranceCompany" label="保险公司" width="150" />
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 'DRAFT'" type="info">草稿</el-tag>
            <el-tag v-else-if="scope.row.status === 'APPROVED'" type="success">已批准</el-tag>
            <el-tag v-else>{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="generateTime" label="生成时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.generateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click.stop="loadClause(scope.row)">
              查看
            </el-button>
            <el-button type="success" size="small" @click.stop="exportClause(scope.row.clauseId, 'word')">
              导出Word
            </el-button>
            <el-button type="success" size="small" @click.stop="exportClause(scope.row.clauseId, 'pdf')">
              导出PDF
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无已生成的条款" />
    </el-card>

    <!-- 生成方式选择 -->
    <el-card class="section-card" style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span>产品条款自动生成</span>
        </div>
      </template>

      <el-radio-group v-model="generationMode" @change="handleModeChange">
        <el-radio-button value="from-product">从现有产品选择</el-radio-button>
        <el-radio-button value="manual">手动输入</el-radio-button>
      </el-radio-group>
    </el-card>

    <!-- 从现有产品选择 -->
    <el-card v-if="generationMode === 'from-product'" class="section-card" style="margin-bottom: 20px">
      <template #header>
        <span>选择参考产品</span>
      </template>

      <!-- 已选择产品提示 -->
      <el-alert
        v-if="selectedProductId"
        type="success"
        :closable="false"
        style="margin-bottom: 15px"
      >
        <template #title>
          <span>已选择产品（ID: {{ selectedProductId }}）</span>
          <el-button 
            link
            type="primary" 
            size="small" 
            @click="selectedProductId = null"
            style="margin-left: 10px"
          >
            清除选择
          </el-button>
        </template>
      </el-alert>

      <el-form :model="productSelectForm" :inline="true">
        <el-form-item label="产品类型">
          <el-select v-model="productSelectForm.productType" placeholder="请选择" style="width: 200px">
            <el-option label="分红险" value="DIVIDEND" />
            <el-option label="万能险" value="UNIVERSAL" />
            <el-option label="投连险" value="INVESTMENT" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadProducts">加载产品列表</el-button>
        </el-form-item>
      </el-form>

      <el-table 
        v-if="products.length > 0"
        :data="products" 
        stripe
        style="margin-top: 20px"
        @row-click="selectProduct"
      >
        <el-table-column prop="productName" label="产品名称" width="250" />
        <el-table-column prop="companyName" label="保险公司" width="150" />
        <el-table-column prop="productCode" label="产品代码" width="150" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" size="small" @click="selectProduct(scope.row)">
              选择此产品
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 参数输入表单 -->
    <el-card class="section-card" style="margin-bottom: 20px">
      <template #header>
        <span>产品参数配置</span>
      </template>

      <el-form :model="parameterForm" label-width="150px" ref="parameterFormRef">
        <!-- 产品基本信息 -->
        <el-divider content-position="left">产品基本信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="产品名称" prop="productName" :rules="[{ required: true, message: '请输入产品名称' }]">
              <el-input v-model="parameterForm.productName" placeholder="请输入产品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品代码" prop="productCode">
              <el-input v-model="parameterForm.productCode" placeholder="请输入产品代码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="产品类型" prop="productType" :rules="[{ required: true, message: '请选择产品类型' }]">
              <el-select v-model="parameterForm.productType" placeholder="请选择" style="width: 100%">
                <el-option label="分红险" value="DIVIDEND" />
                <el-option label="万能险" value="UNIVERSAL" />
                <el-option label="投连险" value="INVESTMENT" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保险公司" prop="insuranceCompany">
              <el-input v-model="parameterForm.insuranceCompany" placeholder="请输入保险公司" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 分红险参数 -->
        <template v-if="parameterForm.productType === 'DIVIDEND'">
          <el-divider content-position="left">分红险参数</el-divider>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="初始保额">
                <el-input-number v-model="parameterForm.initialCoverage" :min="0" :precision="2" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="分红比例（红利实现率）">
                <el-input-number 
                  v-model="parameterForm.dividendRate" 
                  :min="0" 
                  :max="1" 
                  :precision="4" 
                  style="width: 100%"
                />
                <span style="color: #909399; font-size: 12px; margin-left: 10px">例如：0.035 表示 3.5%</span>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="累计红利实现率">
                <el-input-number 
                  v-model="parameterForm.cumulativeDividendRate" 
                  :min="0" 
                  :max="1" 
                  :precision="4" 
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="红利分配方式">
                <el-select v-model="parameterForm.dividendAllocationMethod" placeholder="请选择" style="width: 100%">
                  <el-option label="增额" value="INCREASE" />
                  <el-option label="现金领取" value="CASH" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </template>

        <!-- 万能险参数 -->
        <template v-if="parameterForm.productType === 'UNIVERSAL'">
          <el-divider content-position="left">万能险参数</el-divider>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="最低保证利率">
                <el-input-number 
                  v-model="parameterForm.minGuaranteedRate" 
                  :min="0" 
                  :max="1" 
                  :precision="4" 
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="结算利率">
                <el-input-number 
                  v-model="parameterForm.settlementRate" 
                  :min="parameterForm.minGuaranteedRate || 0" 
                  :max="1" 
                  :precision="4" 
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="初始费用率">
                <el-input-number 
                  v-model="parameterForm.initialFeeRate" 
                  :min="0" 
                  :max="1" 
                  :precision="4" 
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="账户管理费率">
                <el-input-number 
                  v-model="parameterForm.accountManagementFeeRate" 
                  :min="0" 
                  :max="1" 
                  :precision="4" 
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </template>

        <!-- 投连险参数 -->
        <template v-if="parameterForm.productType === 'INVESTMENT'">
          <el-divider content-position="left">投连险参数</el-divider>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="投资账户类型">
                <el-select v-model="parameterForm.investmentAccountType" placeholder="请选择" style="width: 100%">
                  <el-option label="激进型" value="AGGRESSIVE" />
                  <el-option label="稳健型" value="BALANCED" />
                  <el-option label="保守型" value="CONSERVATIVE" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="初始费用率">
                <el-input-number 
                  v-model="parameterForm.initialFeeRate" 
                  :min="0" 
                  :max="1" 
                  :precision="4" 
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="账户管理费率">
                <el-input-number 
                  v-model="parameterForm.accountManagementFeeRate" 
                  :min="0" 
                  :max="1" 
                  :precision="4" 
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="风险保险费率">
                <el-input-number 
                  v-model="parameterForm.riskPremiumRate" 
                  :min="0" 
                  :max="1" 
                  :precision="4" 
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </template>

        <!-- 保障责任 -->
        <el-divider content-position="left">保障责任</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身故保险金">
              <el-input-number v-model="parameterForm.deathBenefit" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="全残保险金">
              <el-input-number v-model="parameterForm.disabilityBenefit" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item>
          <el-button type="primary" @click="generateClause" :loading="generating">
            <el-icon v-if="!generating"><Document /></el-icon>
            {{ generating ? '生成中...' : '生成条款' }}
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 生成的条款预览 -->
    <el-card v-if="generatedClause" class="section-card" ref="clausePreviewCard">
      <template #header>
        <div class="card-header">
          <span>生成的条款</span>
          <div>
            <el-button 
              type="primary" 
              @click="performComplianceCheck" 
              :loading="checkingCompliance"
              :disabled="!generatedClause?.clauseId"
            >
              <el-icon><CircleCheck /></el-icon>
              {{ checkingCompliance ? '检查中...' : '合规检查' }}
            </el-button>
            <el-button type="success" @click="exportToWord" :loading="exporting">
              <el-icon><Download /></el-icon>
              导出Word
            </el-button>
            <el-button type="primary" @click="exportToPdf" :loading="exporting">
              <el-icon><Printer /></el-icon>
              打印/导出PDF
            </el-button>
          </div>
        </div>
      </template>

      <div class="clause-preview">
        <div class="clause-header">
          <h2>{{ generatedClause.productName }}条款</h2>
          <p v-if="generatedClause.productCode">产品代码：{{ generatedClause.productCode }}</p>
          <p v-if="generatedClause.insuranceCompany">保险公司：{{ generatedClause.insuranceCompany }}</p>
        </div>

        <div class="clause-content" v-html="formatClauseContent(generatedClause.clauseContent)"></div>

        <!-- 利益演示表 -->
        <div v-if="generatedClause.benefitDemo" class="benefit-demo-section">
          <h3>利益演示表</h3>
          <div v-html="formatBenefitDemo(generatedClause.benefitDemo)"></div>
        </div>

        <!-- 风险提示 -->
        <div v-if="generatedClause.riskPrompt" class="risk-prompt-section">
          <h3>风险提示</h3>
          <div class="risk-prompt-content" v-html="formatText(generatedClause.riskPrompt)"></div>
        </div>

        <!-- 风险告知问卷 -->
        <div v-if="generatedClause.riskQuestionnaire" class="risk-questionnaire-section">
          <h3>风险告知问卷</h3>
          <div v-html="formatRiskQuestionnaire(generatedClause.riskQuestionnaire)"></div>
        </div>

        <!-- 合规检查结果 -->
        <div v-if="generatedClause.complianceCheckResult" class="compliance-section">
          <h3>合规检查结果</h3>
          <el-card shadow="never">
            <div v-if="generatedClause.complianceCheckResult.status === 'SUCCESS'">
              <el-alert
                type="success"
                title="合规检查通过"
                :description="`合规评分: ${generatedClause.complianceCheckResult.complianceScore || 0}分，风险等级: ${generatedClause.complianceCheckResult.riskLevel || '低风险'}`"
                show-icon
                :closable="false"
              />
              <div v-if="generatedClause.complianceCheckResult.matchedRules && generatedClause.complianceCheckResult.matchedRules.length > 0" style="margin-top: 15px">
                <p><strong>匹配到的规则 ({{ generatedClause.complianceCheckResult.matchedRulesCount || 0 }}条):</strong></p>
                <ul>
                  <li v-for="(rule, index) in generatedClause.complianceCheckResult.matchedRules" :key="index">
                    {{ rule.ruleName || rule.ruleCode }} - {{ rule.riskLevel }}
                  </li>
                </ul>
              </div>
            </div>
            <div v-else>
              <el-alert
                :type="generatedClause.complianceCheckResult.status === 'ERROR' ? 'error' : 'warning'"
                :title="generatedClause.complianceCheckResult.status === 'ERROR' ? '合规检查失败' : '合规检查未通过'"
                :description="generatedClause.complianceCheckResult.message || '请重新进行合规检查'"
                show-icon
                :closable="false"
              />
            </div>
          </el-card>
        </div>
        <div v-else class="compliance-section">
          <el-alert
            type="info"
            title="未进行合规检查"
            description='请点击上方的"合规检查"按钮进行合规检查'
            show-icon
            :closable="false"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Download, CircleCheck, Printer } from '@element-plus/icons-vue'
import * as clauseApi from '../api/clause'
import * as productApi from '../api/product'
import type { Product } from '../api/product'
import type { ClauseGenerationResponse } from '../api/clause'

const route = useRoute()

const generationMode = ref<'from-product' | 'manual'>('from-product')
const productSelectForm = reactive({
  productType: 'DIVIDEND'
})
const products = ref<Product[]>([])
const parameterForm = reactive({
  productType: 'DIVIDEND',
  productName: '',
  productCode: '',
  insuranceCompany: '',
  // 分红险参数
  initialCoverage: 100000,
  dividendRate: 0.035,
  cumulativeDividendRate: 0.85,
  dividendAllocationMethod: 'INCREASE',
  // 万能险参数
  minGuaranteedRate: 0.025,
  settlementRate: 0.038,
  initialFeeRate: 0.45,
  accountManagementFeeRate: 0.01,
  // 投连险参数
  investmentAccountType: 'BALANCED',
  riskPremiumRate: 0.005,
  // 保障责任
  deathBenefit: 100000,
  disabilityBenefit: 100000
})
const parameterFormRef = ref()
const generating = ref(false)
const generatedClause = ref<ClauseGenerationResponse | null>(null)
const exporting = ref(false)
const checkingCompliance = ref(false)
const selectedProductId = ref<number | null>(null)
const generatedClauses = ref<ClauseGenerationResponse[]>([])
const loadingClauses = ref(false)
const clausePreviewCard = ref<InstanceType<typeof ElCard> | null>(null)

// 加载产品列表
async function loadProducts() {
  try {
    const searchParams: any = {
      productType: productSelectForm.productType === 'DIVIDEND' ? 'DIVIDEND' : 
                   productSelectForm.productType === 'UNIVERSAL' ? 'UNIVERSAL' : 'INVESTMENT'
    }
    const response = await productApi.searchProducts(searchParams)
    products.value = response.content || []
    ElMessage.success(`加载了 ${products.value.length} 个产品`)
  } catch (error: any) {
    ElMessage.error('加载产品列表失败: ' + (error.message || '未知错误'))
  }
}

// 从URL参数加载产品
async function loadProductFromQuery() {
  const productId = route.query.productId as string
  const productType = route.query.productType as string
  
  if (productId) {
    try {
      generationMode.value = 'from-product'
      productSelectForm.productType = productType || 'DIVIDEND'
      parameterForm.productType = productType || 'DIVIDEND'
      
      const response = await productApi.getProduct(parseInt(productId))
      const product = response.data
      
      if (product) {
        selectedProductId.value = product.id
        parameterForm.productName = product.productName || ''
        parameterForm.productCode = product.productCode || ''
        parameterForm.insuranceCompany = product.companyName || ''
        parameterForm.productType = product.productType || 'DIVIDEND'
        
        // 如果是分红险，填充分红相关参数
        if (product.productType === 'DIVIDEND') {
          if (product.latestDividendRealizationRate) {
            parameterForm.dividendRate = product.latestDividendRealizationRate / 100 // 转换为小数
          }
          if (product.cumulativeDividendRate) {
            parameterForm.cumulativeDividendRate = product.cumulativeDividendRate / 100 // 转换为小数
          }
          // 如果有初始保额信息，也填充
          if (product.minCoverage) {
            parameterForm.initialCoverage = product.minCoverage
          } else if (product.maxCoverage) {
            parameterForm.initialCoverage = product.maxCoverage
          }
        }
        
        // 如果是万能险，填充相关参数
        if (product.productType === 'UNIVERSAL') {
          // 可以根据产品数据填充万能险参数
          if (product.minCoverage) {
            parameterForm.initialCoverage = product.minCoverage
          }
        }
        
        // 如果是投连险，填充相关参数
        if (product.productType === 'INVESTMENT') {
          // 可以根据产品数据填充投连险参数
          if (product.minCoverage) {
            parameterForm.initialCoverage = product.minCoverage
          }
        }
        
        ElMessage.success(`已加载产品：${product.productName}，参数已自动填充`)
      }
    } catch (error: any) {
      ElMessage.error('加载产品信息失败: ' + (error.message || '未知错误'))
    }
  }
}

// 选择产品
async function selectProduct(product: Product) {
  try {
    selectedProductId.value = product.id
    
    // 填充参数
    parameterForm.productName = product.productName || ''
    parameterForm.productCode = product.productCode || ''
    parameterForm.insuranceCompany = product.companyName || ''
    parameterForm.productType = product.productType || 'DIVIDEND'
    
    // 如果是分红险，填充分红相关参数
    if (product.productType === 'DIVIDEND') {
      if (product.latestDividendRealizationRate) {
        parameterForm.dividendRate = product.latestDividendRealizationRate / 100 // 转换为小数
      }
      if (product.cumulativeDividendRate) {
        parameterForm.cumulativeDividendRate = product.cumulativeDividendRate / 100 // 转换为小数
      }
      if (product.minCoverage) {
        parameterForm.initialCoverage = product.minCoverage
      } else if (product.maxCoverage) {
        parameterForm.initialCoverage = product.maxCoverage
      }
    }
    
    // 如果是万能险，填充相关参数
    if (product.productType === 'UNIVERSAL') {
      if (product.minCoverage) {
        parameterForm.initialCoverage = product.minCoverage
      }
    }
    
    // 如果是投连险，填充相关参数
    if (product.productType === 'INVESTMENT') {
      if (product.minCoverage) {
        parameterForm.initialCoverage = product.minCoverage
      }
    }
    
    ElMessage.success(`已选择产品：${product.productName}，参数已自动填充`)
  } catch (error: any) {
    ElMessage.error('选择产品失败: ' + (error.message || '未知错误'))
  }
}

// 生成条款
async function generateClause() {
  try {
    await parameterFormRef.value?.validate()
    
    generating.value = true
    
    let response: ClauseGenerationResponse
    
    if (generationMode.value === 'from-product' && selectedProductId.value) {
      // 从产品生成
      response = await clauseApi.generateClauseFromProduct(
        selectedProductId.value,
        parameterForm
      )
    } else {
      // 手动输入生成
      response = await clauseApi.generateClauseFromManual(
        parameterForm.productType,
        parameterForm
      )
    }
    
    generatedClause.value = response
    ElMessage.success('条款生成成功！')
    
    // 刷新已生成的条款列表
    await loadGeneratedClauses()
    
  } catch (error: any) {
    ElMessage.error('生成条款失败: ' + (error.message || '未知错误'))
  } finally {
    generating.value = false
  }
}

// 合规检查
async function performComplianceCheck() {
  if (!generatedClause.value?.clauseId) {
    ElMessage.warning('请先生成条款')
    return
  }
  
  try {
    checkingCompliance.value = true
    ElMessage.info('开始进行合规检查，请稍候...')
    
    const response = await clauseApi.performComplianceCheck(generatedClause.value.clauseId)
    
    // 更新条款的合规检查结果
    if (generatedClause.value) {
      generatedClause.value.complianceCheckResult = response.complianceCheckResult
    }
    
    if (response.complianceCheckResult?.status === 'SUCCESS') {
      ElMessage.success(`合规检查完成！评分: ${response.complianceCheckResult.complianceScore || 0}分，风险等级: ${response.complianceCheckResult.riskLevel || '低风险'}`)
    } else {
      ElMessage.warning('合规检查完成，但存在一些问题，请查看详细结果')
    }
    
  } catch (error: any) {
    ElMessage.error('合规检查失败: ' + (error.message || '未知错误'))
  } finally {
    checkingCompliance.value = false
  }
}

// 导出条款（通用函数）
async function exportClause(clauseId: string, format: 'word' | 'pdf') {
  try {
    exporting.value = true
    const blob = format === 'word' 
      ? await clauseApi.exportToWord(clauseId)
      : await clauseApi.exportToPdf(clauseId)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${clauseId}_条款.${format === 'word' ? 'docx' : 'pdf'}`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
    ElMessage.success(`导出${format === 'word' ? 'Word' : 'PDF'}成功！`)
  } catch (error: any) {
    ElMessage.error(`导出${format === 'word' ? 'Word' : 'PDF'}失败: ` + (error.message || '未知错误'))
  } finally {
    exporting.value = false
  }
}

// 导出Word
async function exportToWord() {
  if (!generatedClause.value) return
  await exportClause(generatedClause.value.clauseId, 'word')
}

// 导出PDF - 使用浏览器打印功能
async function exportToPdf() {
  if (!generatedClause.value) return
  
  // 使用浏览器打印功能，可以保持与网页版完全一致的样式
  printClauseAsPdf()
}

// 使用浏览器打印功能导出PDF
function printClauseAsPdf() {
  if (!generatedClause.value) return
  
  // 创建一个新窗口用于打印
  const printWindow = window.open('', '_blank')
  if (!printWindow) {
    ElMessage.warning('无法打开打印窗口，请检查浏览器弹窗设置')
    return
  }
  
  // 构建打印内容HTML
  const printContent = buildPrintContent()
  
  printWindow.document.write(printContent)
  printWindow.document.close()
  
  // 等待内容加载完成后打印
  printWindow.onload = () => {
    setTimeout(() => {
      printWindow.print()
      // 打印后可以选择关闭窗口
      // printWindow.close()
    }, 250)
  }
}

// 构建打印内容HTML
function buildPrintContent(): string {
  if (!generatedClause.value) return ''
  
  const clause = generatedClause.value
  
  return `
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>${clause.productName || '保险条款'}条款</title>
  <style>
    @page {
      size: A4;
      margin: 2.5cm 2.5cm 2cm 2.5cm;
    }
    
    * {
      margin: 0;
      padding: 0;
      box-sizing: border-box;
    }
    
    body {
      font-family: "SimSun", "宋体", "Microsoft YaHei", "微软雅黑", Arial, sans-serif;
      font-size: 11pt;
      line-height: 1.5;
      color: #000;
      background: #fff;
    }
    
    .print-container {
      max-width: 100%;
      margin: 0 auto;
    }
    
    .clause-header {
      text-align: center;
      margin-bottom: 30px;
      padding-bottom: 20px;
      border-bottom: 2px solid #333;
    }
    
    .clause-header h1 {
      font-size: 20pt;
      font-weight: bold;
      margin-bottom: 15px;
      font-family: "SimHei", "黑体", Arial, sans-serif;
    }
    
    .clause-header p {
      font-size: 11pt;
      margin: 5px 0;
    }
    
    .important-notice {
      background: #f5f5f5;
      border: 1px solid #999;
      padding: 12px;
      margin-bottom: 20px;
      font-size: 11pt;
      line-height: 1.6;
    }
    
    .important-notice p {
      margin: 5px 0;
    }
    
    .product-info {
      margin-bottom: 25px;
    }
    
    .product-info h2 {
      font-size: 14pt;
      font-weight: bold;
      margin-bottom: 10px;
      font-family: "SimHei", "黑体", Arial, sans-serif;
    }
    
    .product-info p {
      margin: 5px 0;
      font-size: 11pt;
    }
    
    .clause-content {
      margin-bottom: 25px;
    }
    
    .clause-content h2 {
      font-size: 14pt;
      font-weight: bold;
      margin: 20px 0 10px 0;
      font-family: "SimHei", "黑体", Arial, sans-serif;
    }
    
    .clause-content h3 {
      font-size: 13pt;
      font-weight: bold;
      margin: 15px 0 8px 0;
      font-family: "SimHei", "黑体", Arial, sans-serif;
    }
    
    .clause-content h4 {
      font-size: 12pt;
      font-weight: bold;
      margin: 12px 0 6px 0;
      font-family: "SimHei", "黑体", Arial, sans-serif;
    }
    
    .clause-content p {
      margin: 8px 0;
      text-indent: 2em;
      text-align: justify;
      font-size: 11pt;
      line-height: 1.5;
    }
    
    .clause-content ul,
    .clause-content ol {
      margin: 10px 0 10px 2em;
      line-height: 1.5;
    }
    
    .clause-content li {
      margin: 5px 0;
      font-size: 11pt;
    }
    
    .benefit-demo-section,
    .risk-prompt-section,
    .risk-questionnaire-section {
      margin-top: 30px;
      page-break-inside: avoid;
    }
    
    .benefit-demo-section h3,
    .risk-prompt-section h3,
    .risk-questionnaire-section h3 {
      font-size: 14pt;
      font-weight: bold;
      margin-bottom: 15px;
      font-family: "SimHei", "黑体", Arial, sans-serif;
    }
    
    .benefit-demo-section table {
      width: 100%;
      border-collapse: collapse;
      margin: 15px 0;
      font-size: 10pt;
    }
    
    .benefit-demo-section table th,
    .benefit-demo-section table td {
      border: 1px solid #333;
      padding: 8px;
      text-align: left;
    }
    
    .benefit-demo-section table th {
      background: #e8e8e8;
      font-weight: bold;
    }
    
    .risk-prompt-content p {
      margin: 8px 0;
      text-indent: 0;
    }
    
    .risk-questionnaire-section p {
      margin: 8px 0;
      text-indent: 0;
    }
    
    .risk-questionnaire-section ul {
      margin-left: 2em;
    }
    
    @media print {
      .no-print {
        display: none;
      }
      
      body {
        print-color-adjust: exact;
        -webkit-print-color-adjust: exact;
      }
      
      .clause-content h2,
      .clause-content h3,
      .clause-content h4 {
        page-break-after: avoid;
      }
      
      .clause-content p {
        orphans: 3;
        widows: 3;
      }
    }
  </style>
</head>
<body>
  <div class="print-container">
    <div class="clause-header">
      <h1>${escapeHtml(clause.productName || '保险产品')}条款</h1>
      ${clause.productCode ? `<p>产品代码：${escapeHtml(clause.productCode)}</p>` : ''}
      ${clause.insuranceCompany ? `<p>保险公司：${escapeHtml(clause.insuranceCompany)}</p>` : ''}
    </div>
    
    <div class="important-notice">
      <p><strong>重要提示：</strong></p>
      <p>1. 本保险合同由保险条款、保险单或其他保险凭证、投保单、与本合同有关的投保文件、合法有效的声明、批注等构成。凡涉及本合同的约定，均应采用书面形式。</p>
      <p>2. 本产品为分红保险，其红利分配是不确定的。保单红利可能为零。</p>
      <p>3. 请您仔细阅读保险条款，特别是以粗体字标注的"责任免除"部分。</p>
    </div>
    
    <div class="product-info">
      <h2>产品信息</h2>
      <p>产品名称：${escapeHtml(clause.productName || '')}</p>
      ${clause.productCode ? `<p>产品代码：${escapeHtml(clause.productCode)}</p>` : ''}
      ${clause.insuranceCompany ? `<p>保险公司：${escapeHtml(clause.insuranceCompany)}</p>` : ''}
    </div>
    
    <div class="clause-content">
      <h2>条款内容</h2>
      ${formatClauseContentForPrint(clause.clauseContent || '')}
    </div>
    
    ${clause.benefitDemo ? `
    <div class="benefit-demo-section">
      <h3>利益演示说明书</h3>
      <p><strong>声明：</strong>本利益演示基于公司的精算假设，不代表公司的历史经营业绩，也不代表对公司未来经营业绩的预期。</p>
      ${formatBenefitDemoForPrint(clause.benefitDemo)}
    </div>
    ` : ''}
    
    ${clause.riskPrompt ? `
    <div class="risk-prompt-section">
      <h3>风险提示</h3>
      <div class="risk-prompt-content">
        ${formatTextForPrint(clause.riskPrompt)}
      </div>
    </div>
    ` : ''}
    
    ${clause.riskQuestionnaire ? `
    <div class="risk-questionnaire-section">
      <h3>风险告知问卷</h3>
      ${formatRiskQuestionnaireForPrint(clause.riskQuestionnaire)}
    </div>
    ` : ''}
  </div>
</body>
</html>
  `
}

// HTML转义函数
function escapeHtml(text: string): string {
  if (!text) return ''
  const div = document.createElement('div')
  div.textContent = text
  return div.innerHTML
}

// 格式化条款内容用于打印
function formatClauseContentForPrint(content: string): string {
  if (!content) return ''
  
  // 按段落分割
  const paragraphs = content.split(/\n\n+/)
  let html = ''
  
  paragraphs.forEach(para => {
    para = para.trim()
    if (!para) return
    
    // 识别条款编号（第一条、第二条等）
    if (/^第[一二三四五六七八九十\d]+条/.test(para)) {
      html += `<h2>${escapeHtml(para)}</h2>`
    }
    // 识别二级标题（一、二、等）
    else if (/^[一二三四五六七八九十\d]+[、．]/.test(para)) {
      html += `<h3>${escapeHtml(para)}</h3>`
    }
    // 识别三级标题（（一）、（二）等）
    else if (/^[（(][一二三四五六七八九十\d]+[）)]/.test(para)) {
      html += `<h4>${escapeHtml(para)}</h4>`
    }
    // 普通段落
    else {
      const lines = para.split('\n')
      lines.forEach(line => {
        line = line.trim()
        if (line) {
          if (/^[-*•]\s/.test(line)) {
            html += `<li>${escapeHtml(line.replace(/^[-*•]\s*/, ''))}</li>`
          } else {
            html += `<p>${escapeHtml(line)}</p>`
          }
        }
      })
    }
  })
  
  return html
}

// 格式化利益演示表用于打印
function formatBenefitDemoForPrint(benefitDemo: string): string {
  if (!benefitDemo) return ''
  
  try {
    const demo = JSON.parse(benefitDemo)
    if (demo.data && Array.isArray(demo.data)) {
      let html = '<table>'
      // 表头
      const firstRow = demo.data[0]
      if (firstRow) {
        html += '<thead><tr>'
        Object.keys(firstRow).forEach(key => {
          html += `<th>${escapeHtml(key)}</th>`
        })
        html += '</tr></thead>'
      }
      // 数据行
      html += '<tbody>'
      demo.data.forEach((row: any) => {
        html += '<tr>'
        Object.values(row).forEach((value: any) => {
          html += `<td>${escapeHtml(String(value))}</td>`
        })
        html += '</tr>'
      })
      html += '</tbody></table>'
      return html
    }
    return `<pre>${escapeHtml(JSON.stringify(demo, null, 2))}</pre>`
  } catch (e) {
    return `<p>${escapeHtml(benefitDemo)}</p>`
  }
}

// 格式化文本用于打印
function formatTextForPrint(text: string): string {
  if (!text) return ''
  return text.split('\n')
    .filter(line => line.trim())
    .map(line => `<p>${escapeHtml(line.trim())}</p>`)
    .join('')
}

// 格式化风险告知问卷用于打印
function formatRiskQuestionnaireForPrint(questionnaire: string): string {
  if (!questionnaire) return ''
  
  try {
    const q = JSON.parse(questionnaire)
    let html = ''
    if (q.questions && Array.isArray(q.questions)) {
      q.questions.forEach((item: any, index: number) => {
        html += `<p><strong>${index + 1}. ${escapeHtml(item.question || '')}</strong></p>`
        if (item.options && Array.isArray(item.options)) {
          html += '<ul>'
          item.options.forEach((opt: string) => {
            html += `<li>${escapeHtml(opt)}</li>`
          })
          html += '</ul>'
        }
      })
    }
    return html
  } catch (e) {
    return `<p>${escapeHtml(questionnaire)}</p>`
  }
}

// 重置表单
function resetForm() {
  parameterFormRef.value?.resetFields()
  generatedClause.value = null
  selectedProductId.value = null
}

// 处理模式切换
function handleModeChange() {
  resetForm()
  if (generationMode.value === 'from-product') {
    loadProducts()
  }
}

// 页面加载时检查URL参数
// 加载已生成的条款列表
async function loadGeneratedClauses() {
  loadingClauses.value = true
  try {
    const clauses = await clauseApi.getGeneratedClauses()
    generatedClauses.value = clauses.sort((a, b) => {
      // 按生成时间倒序排列
      const timeA = new Date(a.generateTime).getTime()
      const timeB = new Date(b.generateTime).getTime()
      return timeB - timeA
    })
    ElMessage.success(`加载了 ${clauses.length} 条已生成的条款`)
  } catch (error: any) {
    ElMessage.error('加载已生成条款列表失败: ' + (error.message || '未知错误'))
  } finally {
    loadingClauses.value = false
  }
}

// 加载指定条款的详细内容
async function loadClause(clause: ClauseGenerationResponse) {
  try {
    const fullClause = await clauseApi.getGeneratedClause(clause.clauseId)
    generatedClause.value = fullClause
    
    // 填充参数表单（如果可能）
    if (fullClause.productName) {
      parameterForm.productName = fullClause.productName
    }
    if (fullClause.productCode) {
      parameterForm.productCode = fullClause.productCode
    }
    if (fullClause.insuranceCompany) {
      parameterForm.insuranceCompany = fullClause.insuranceCompany
    }
    if (fullClause.productType) {
      parameterForm.productType = fullClause.productType
    }
    
    ElMessage.success(`已加载条款：${fullClause.productName}`)
    
    // 滚动到条款预览区域
    await nextTick()
    setTimeout(() => {
      // 使用更简单的方式查找条款预览卡片
      const cards = document.querySelectorAll('.section-card')
      for (const card of cards) {
        const header = card.querySelector('.card-header span')
        if (header && header.textContent?.includes('生成的条款')) {
          card.scrollIntoView({ behavior: 'smooth', block: 'start' })
          break
        }
      }
    }, 200)
  } catch (error: any) {
    ElMessage.error('加载条款详情失败: ' + (error.message || '未知错误'))
  }
}

// 格式化日期时间
function formatDateTime(dateTime?: string): string {
  if (!dateTime) return ''
  try {
    const date = new Date(dateTime)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch (e) {
    return dateTime
  }
}

onMounted(() => {
  // 首先加载已生成的条款列表
  loadGeneratedClauses()
  
  // 然后加载产品信息（如果有URL参数）
  loadProductFromQuery()
  if (generationMode.value === 'from-product' && !route.query.productId) {
    loadProducts()
  }
})

// 格式化条款内容
function formatClauseContent(content?: string): string {
  if (!content) return ''
  return content.split('\n').map(line => {
    if (line.trim().startsWith('###') || line.trim().startsWith('##') || line.trim().startsWith('#')) {
      return `<h3>${line.replace(/^#+\s*/, '')}</h3>`
    }
    if (line.trim().startsWith('####')) {
      return `<h4>${line.replace(/^#+\s*/, '')}</h4>`
    }
    if (line.trim().startsWith('-') || line.trim().startsWith('*')) {
      return `<li>${line.replace(/^[-*]\s*/, '')}</li>`
    }
    if (line.trim().length > 0) {
      return `<p>${line}</p>`
    }
    return '<br>'
  }).join('')
}

// 格式化利益演示表
function formatBenefitDemo(benefitDemo?: string): string {
  if (!benefitDemo) return ''
  try {
    const demo = JSON.parse(benefitDemo)
    // 这里可以添加表格格式化逻辑
    return '<p>利益演示表（JSON格式）</p><pre>' + JSON.stringify(demo, null, 2) + '</pre>'
  } catch (e) {
    return '<p>' + benefitDemo + '</p>'
  }
}

// 格式化风险提示
function formatText(text?: string): string {
  if (!text) return ''
  return text.split('\n').map(line => `<p>${line}</p>`).join('')
}

// 格式化风险告知问卷
function formatRiskQuestionnaire(questionnaire?: string): string {
  if (!questionnaire) return ''
  try {
    const q = JSON.parse(questionnaire)
    let html = ''
    if (q.questions && Array.isArray(q.questions)) {
      q.questions.forEach((item: any, index: number) => {
        html += `<p><strong>${index + 1}. ${item.question}</strong></p>`
        if (item.options && Array.isArray(item.options)) {
          html += '<ul>'
          item.options.forEach((opt: string) => {
            html += `<li>${opt}</li>`
          })
          html += '</ul>'
        }
      })
    }
    return html
  } catch (e) {
    return '<p>' + questionnaire + '</p>'
  }
}
</script>

<style scoped>
.clause-generation-page {
  padding: 0;
}

.section-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.clause-preview {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

.clause-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #409eff;
}

.clause-header h2 {
  margin: 0 0 10px 0;
  color: #303133;
}

.clause-header p {
  margin: 5px 0;
  color: #606266;
}

.clause-content {
  line-height: 1.8;
  color: #303133;
}

.clause-content h3 {
  color: #409eff;
  margin-top: 30px;
  margin-bottom: 15px;
}

.clause-content h4 {
  color: #606266;
  margin-top: 20px;
  margin-bottom: 10px;
}

.clause-content p {
  margin: 10px 0;
  text-indent: 2em;
}

.benefit-demo-section,
.risk-prompt-section,
.risk-questionnaire-section,
.compliance-section {
  margin-top: 40px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.benefit-demo-section h3,
.risk-prompt-section h3,
.risk-questionnaire-section h3,
.compliance-section h3 {
  color: #409eff;
  margin-bottom: 15px;
}

.risk-prompt-content {
  background: #fff3cd;
  padding: 15px;
  border-radius: 4px;
  border-left: 4px solid #ffc107;
}
</style>
