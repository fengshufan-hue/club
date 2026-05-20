import request from './request'

export function login(data) {
  return request.post('/login', data)
}

export function logout() {
  return request.post('/login/logout')
}

export function getUserInfo() {
  return request.get('/login/info')
}

export function updateInfo(data) {
  return request.put('/login/info', data)
}

export function getTestAccounts() {
  return request.get('/login/testAccounts')
}
