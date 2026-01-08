import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 30000
})

export interface ParsingTask {
  taskId: string
  fileName: string
  fileFormat: string
  taskStatus: string
  parsedContent: string
  qualityScore: number
}

/**
 * 上传文档并创建解析任务
 */
export const parseDocument = (file: File, parseType: string = 'full') => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('parseType', parseType)
  return api.post('/parsing/documents/parse', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 查询解析结果
 */
export const getParsingResult = (taskId: string) => {
  return api.get(`/parsing/documents/${taskId}`)
}

/**
 * 查询解析任务列表
 */
export const getParsingTasks = (params: { page: number; size: number }) => {
  return api.get('/parsing/documents', { params })
}


