import request from '../utils/request'

export const authApi = {
  login: data => request.post('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  me: () => request.get('/auth/me')
}

export const questionApi = {
  list: params => request.get('/admin/questions', { params }),
  save: data => request.post('/admin/questions', data),
  remove: id => request.delete(`/admin/questions/${id}`),
  updateScore: (id, score) => request.put(`/admin/questions/${id}/score`, null, { params: { score } }),
  importCsv: file => {
    const form = new FormData()
    form.append('file', file)
    return request.post('/admin/questions/import', form, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
  categories: () => request.get('/admin/questions/categories'),
  saveCategory: data => request.post('/admin/questions/categories', data)
}

export const paperApi = {
  list: () => request.get('/admin/papers'),
  generate: data => request.post('/admin/papers/generate', data),
  remove: id => request.delete(`/admin/papers/${id}`)
}

export const examApi = {
  start: paperId => request.post(`/exam/start/${paperId}`),
  submit: data => request.post('/exam/submit', data),
  result: recordId => request.get(`/exam/result/${recordId}`)
}

export const wrongBookApi = {
  list: params => request.get('/wrong-book', { params }),
  types: () => request.get('/wrong-book/types')
}

export const recordApi = {
  page: params => request.get('/admin/records', { params }),
  summary: paperId => request.get('/admin/records/summary', { params: { paperId } })
}

export const userApi = {
  list: () => request.get('/admin/users'),
  add: data => request.post('/admin/users', data),
  status: (id, status) => request.put(`/admin/users/${id}/status`, null, { params: { status } })
}
