import request from './request'

export function submitApplication(data) {
  return request.post('/activity/add', data)
}

export function getRequestsForAdmin(current = 1, size = 10) {
  return request.get('/activity/admin', { params: { current, size } })
}

export function getApplicationDetail(id) {
  return request.get(`/activity/${id}`)
}

export function submitResult(data) {
  return request.post('/activity/result', data)
}

export function deleteApplication(id) {
  return request.delete(`/activity/${id}`)
}

export function updateApplication(data) {
  return request.put('/activity/update', data)
}
