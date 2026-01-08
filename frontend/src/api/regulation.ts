import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 30000
})

export interface RegulationDocument {
  id: number
  regulationName: string
  regulationType: string
  publishOrg: string
  publishDate: string
  effectiveDate: string
  version: string
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

/**
 * 获取法规文档列表
 */
export const getRegulations = (params: { page: number; size: number }) => {
  return api.get<PageResponse<RegulationDocument>>('/regulations/documents', { params })
}

/**
 * 搜索法规文档
 */
export const searchRegulations = (params: { keyword: string; page: number; size: number }) => {
  return api.get<PageResponse<RegulationDocument>>('/regulations/documents/search', { params })
}

/**
 * 根据ID获取法规文档
 */
export const getRegulationById = (id: number) => {
  return api.get<RegulationDocument>(`/regulations/documents/${id}`)
}

/**
 * 创建法规文档
 */
export const createRegulation = (data: Partial<RegulationDocument>) => {
  return api.post<RegulationDocument>('/regulations/documents', data)
}

/**
 * 更新法规文档
 */
export const updateRegulation = (id: number, data: Partial<RegulationDocument>) => {
  return api.put<RegulationDocument>(`/regulations/documents/${id}`, data)
}

/**
 * 删除法规文档
 */
export const deleteRegulation = (id: number) => {
  return api.delete(`/regulations/documents/${id}`)
}

/**
 * 获取已解析成功的任务列表（用于导入）
 */
export const getParsingTasks = (params: { page: number; size: number }) => {
  return api.get('/regulations/documents/import/parsing-tasks', { params })
}

/**
 * 获取解析结果预览
 */
export const getParsingPreview = (taskId: string) => {
  return api.get(`/regulations/documents/import/preview/${taskId}`)
}

/**
 * 从解析任务导入法规文档
 */
export const importFromParsing = (taskId: string) => {
  return api.post(`/regulations/documents/import/from-parsing/${taskId}`)
}

