import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 30000
})

export interface InsuranceCompany {
  id: number
  companyCode: string
  companyName: string
  companyType: string
  status: string
}

export interface DividendBenefit {
  year: number
  dividendRate?: number // 分红率
  dividendRealizationRate?: number // 红利实现率（当年度）
  cumulativeDividendRate?: number // 累计红利实现率
  yieldRate?: number // 收益率
}

export interface Product {
  id: number
  productCode: string
  productName: string
  companyId: number
  companyName?: string
  companyCode?: string
  productType: string
  productCategory?: string
  approvalNumber?: string
  approvalDate?: string
  launchDate?: string
  status: string
  minPremium?: number
  maxPremium?: number
  minCoverage?: number
  maxCoverage?: number
  paymentPeriod?: string
  coveragePeriod?: string
  ageRange?: string
  productDescription?: string
  dataSource?: string
  dataVersion?: number
  dividendType?: string // 分红方式：现金分红、累计生息等
  // 分红险收益信息
  latestYear?: number
  latestDividendRate?: number
  latestDividendRealizationRate?: number // 最新年份的红利实现率
  latestYieldRate?: number
  cumulativeDividendRate?: number // 累计红利实现率（自起始年份起累计）
  benefits?: DividendBenefit[]
  dividendHistory?: { year: number; rate: number }[] // 历史分红率
}

export interface ProductSearchRequest {
  keyword?: string
  productType?: string
  companyId?: number
  status?: string
  startDate?: string
  endDate?: string
  page?: number
  size?: number
  sortBy?: string
  sortOrder?: 'ASC' | 'DESC'
}

export interface ProductSearchResponse {
  content: Product[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export interface ProductComparisonRequest {
  productIds: number[]
  comparisonType?: string
}

export interface ProductComparisonResult {
  products: Product[]
  benefitComparison?: any
  rateComparison?: any
  clauseComparison?: any
}

export interface DataCollectionTask {
  taskId: string
  taskName: string
  taskType: string
  productType: string
  dataSource: string
  status: string
  totalCount: number
  successCount: number
  failedCount: number
  errorMessage?: string
  startTime?: string
  endTime?: string
  createTime?: string
}

export interface ProductImportRequest {
  taskName: string
  productType: string
  dataSource: string
  products: any[]
}

/**
 * 搜索产品
 */
export const searchProducts = (request: ProductSearchRequest) => {
  return api.post<ProductSearchResponse>('/products/search', request)
}

/**
 * 获取产品详情
 */
export const getProduct = (id: number) => {
  return api.get<Product>(`/products/${id}`)
}

/**
 * 对比产品
 */
export const compareProducts = (request: ProductComparisonRequest) => {
  return api.post<ProductComparisonResult>('/products/compare', request)
}

/**
 * 导入产品数据
 */
export const importProducts = (request: ProductImportRequest) => {
  return api.post<DataCollectionTask>('/data-collection/import', request)
}

/**
 * 获取数据采集任务状态
 */
export const getCollectionTask = (taskId: string) => {
  return api.get<DataCollectionTask>(`/data-collection/tasks/${taskId}`)
}

/**
 * 获取保险公司列表
 */
export const getCompanies = () => {
  return api.get<InsuranceCompany[]>('/companies')
}

/**
 * 获取数据采集任务列表
 */
export const getCollectionTasks = (params?: { productType?: string; status?: string }) => {
  return api.get<DataCollectionTask[]>('/data-collection/tasks', { params })
}

