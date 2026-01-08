import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 10000 // 减少到10秒，更快发现服务未启动的问题
})

export interface Rule {
  id?: number
  ruleCode: string
  ruleName: string
  ruleCategory: string
  ruleType?: string
  ruleContent?: string
  ruleExpression?: string
  priority?: number
  status: string
}

/**
 * 获取规则列表
 */
export const getRules = (params: { page: number; size: number }) => {
  return api.get('/rules', { params })
}

/**
 * 根据分类获取规则
 */
export const getRulesByCategory = (category: string) => {
  return api.get(`/rules/category/${category}`)
}

/**
 * 创建规则
 */
export const createRule = (rule: Rule) => {
  return api.post('/rules', rule)
}

/**
 * 更新规则
 */
export const updateRule = (id: number, rule: Rule) => {
  return api.put(`/rules/${id}`, rule)
}

/**
 * 删除规则
 */
export const deleteRule = (id: number) => {
  return api.delete(`/rules/${id}`)
}

/**
 * 规则匹配
 */
export const matchRules = (data: {
  content: string
  ruleCategories: string[]
}) => {
  return api.post('/rules/match', data)
}

