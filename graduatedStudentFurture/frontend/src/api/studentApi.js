import request from './request'

export function getMyInfo() {
  return request.get('/student/info')
}

export function updateMyInfo(data) {
  return request.put('/student/update', data)
}
