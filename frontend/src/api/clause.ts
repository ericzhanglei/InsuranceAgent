import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 300000 // 5分钟，因为生成条款可能需要较长时间
})

export interface ClauseGenerationRequest {
  productType: string // DIVIDEND, UNIVERSAL, INVESTMENT
  referenceProductId?: number
  parameters: Record<string, any>
  createdBy?: string
}

export interface ClauseGenerationResponse {
  clauseId: string
  productType: string
  productName: string
  productCode?: string
  insuranceCompany?: string
  clauseContent: string
  benefitDemo?: string // JSON格式
  riskPrompt?: string
  riskQuestionnaire?: string // JSON格式
  complianceCheckResult?: any
  version: string
  status: string
  generateTime: string
}

export interface Template {
  id: number
  templateName: string
  productType: string
  templateStructure?: string
  version: string
  description?: string
  status: string
  createTime: string
  updateTime: string
}

export interface HistoricalClause {
  id: number
  productType: string
  insuranceCompany: string
  productName: string
  productCode?: string
  version: string
  releaseDate?: string
  filingNumber?: string
  keyElements?: string
  clauseContent?: string
  benefitDemo?: string
  riskPrompt?: string
  riskQuestionnaire?: string
}

// 从现有产品生成条款
export async function generateClauseFromProduct(
  referenceProductId: number,
  parameters: Record<string, any>
): Promise<ClauseGenerationResponse> {
  const response = await api.post<ClauseGenerationResponse>(
    '/clause-generation/generate/from-product',
    {
      referenceProductId,
      parameters,
      productType: parameters.productType || 'DIVIDEND'
    }
  )
  return response.data
}

// 手动输入生成条款
export async function generateClauseFromManual(
  productType: string,
  parameters: Record<string, any>
): Promise<ClauseGenerationResponse> {
  const response = await api.post<ClauseGenerationResponse>(
    '/clause-generation/generate/manual',
    {
      productType,
      parameters
    }
  )
  return response.data
}

// 获取生成的条款
export async function getGeneratedClause(clauseId: string): Promise<ClauseGenerationResponse> {
  const response = await api.get<ClauseGenerationResponse>(
    `/clause-generation/clauses/${clauseId}`
  )
  return response.data
}

// 根据产品类型查询生成的条款
export async function getGeneratedClauses(productType?: string): Promise<ClauseGenerationResponse[]> {
  const params = productType ? { productType } : {}
  const response = await api.get<ClauseGenerationResponse[]>(
    '/clause-generation/clauses',
    { params }
  )
  return response.data
}

// 导出Word格式
export async function exportToWord(clauseId: string): Promise<Blob> {
  const response = await api.get(
    `/clause-generation/clauses/${clauseId}/export/word`,
    { responseType: 'blob' }
  )
  return response.data
}

// 导出PDF格式
export async function exportToPdf(clauseId: string): Promise<Blob> {
  const response = await api.get(
    `/clause-generation/clauses/${clauseId}/export/pdf`,
    { responseType: 'blob' }
  )
  return response.data
}

// 对已生成的条款进行合规检查
export async function performComplianceCheck(clauseId: string): Promise<ClauseGenerationResponse> {
  const response = await api.post<ClauseGenerationResponse>(
    `/clause-generation/clauses/${clauseId}/compliance-check`
  )
  return response.data
}

// 获取模板列表
export async function getTemplates(productType?: string): Promise<Template[]> {
  const params = productType ? { productType } : {}
  const response = await api.get<Template[]>('/templates', { params })
  return response.data
}

// 创建模板
export async function createTemplate(template: Partial<Template>): Promise<Template> {
  const response = await api.post<Template>('/templates', template)
  return response.data
}

// 更新模板
export async function updateTemplate(id: number, template: Partial<Template>): Promise<Template> {
  const response = await api.put<Template>(`/templates/${id}`, template)
  return response.data
}

// 删除模板
export async function deleteTemplate(id: number): Promise<void> {
  await api.delete(`/templates/${id}`)
}

// 查询历史条款
export async function getHistoricalClauses(params?: {
  productType?: string
  insuranceCompany?: string
  keyword?: string
}): Promise<HistoricalClause[]> {
  const response = await api.get<HistoricalClause[]>('/historical-clauses', { params })
  return response.data
}

// 获取历史条款详情
export async function getHistoricalClause(id: number): Promise<HistoricalClause> {
  const response = await api.get<HistoricalClause>(`/historical-clauses/${id}`)
  return response.data
}

