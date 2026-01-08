import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 30000
})

export interface ComplianceTask {
  taskId: string
  taskType: string
  taskStatus: string
  complianceScore?: number
  riskLevel?: string
  createTime?: string
  targetType?: string
  targetId?: string
}

/**
 * 创建合规检查任务
 */
export const createComplianceTask = (data: {
  taskType: string
  targetType: string
  targetContent: string
}) => {
  return api.post<ComplianceTask>('/compliance/tasks', data)
}

/**
 * 获取任务列表（分页）
 */
export const getComplianceTasks = (params: { page: number; size: number }) => {
  return api.get<{ content: ComplianceTask[]; totalElements: number; totalPages: number }>(
    '/compliance/tasks',
    { params }
  )
}

/**
 * 获取所有任务（不分页）
 */
export const getAllComplianceTasks = () => {
  return api.get<ComplianceTask[]>('/compliance/tasks/all')
}

/**
 * 查询检查结果
 */
export const getComplianceResult = (taskId: string) => {
  return api.get<ComplianceTask>(`/compliance/tasks/${taskId}`)
}

/**
 * 生成PDF报告
 */
export const generateReport = (taskId: string, options?: {
  reportTitle?: string
  companyName?: string
  includeCover?: boolean
  includeSummary?: boolean
  includeDetails?: boolean
  includeAppendix?: boolean
}) => {
  return api.post(`/compliance/tasks/${taskId}/report`, options || {}, {
    responseType: 'blob'
  })
}


