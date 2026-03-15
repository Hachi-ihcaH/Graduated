import request from './request'

/** @deprecated 仅用于筛选条件选项（年份等），列表请用 getStudentPage */
export function getAdminAll() {
  return request.get('/admin/all')
}

/** 分页+筛选。params: { page, size, keyword, gradYear, companyType } */
export function getStudentPage(params) {
  return request.get('/admin/students', { params })
}

export function createStudent(data) {
  return request.post('/admin/students', data)
}

/** 批量新增。body: { defaultPassword?, items: [{ username, password?, realName? }] } */
export function batchCreateStudents(data) {
  return request.post('/admin/students/batch', data)
}

export function resetPassword(userId, password) {
  return request.patch(`/admin/students/${userId}/password`, { password })
}

export function deleteStudent(userId) {
  return request.delete(`/admin/students/${userId}`)
}

export function createProfile(userId, data) {
  return request.post(`/admin/students/${userId}/profile`, data)
}

export function updateProfile(id, data) {
  return request.put(`/admin/profiles/${id}`, data)
}

export function toggleVisible(id) {
  return request.patch(`/admin/visible/${id}`)
}
