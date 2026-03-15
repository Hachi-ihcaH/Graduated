import request from './request'

export function getMe() {
  return request.get('/user/me')
}

export function updateMe(data) {
  return request.put('/user/me', data)
}

/**
 * 修改账号和/或密码。需传当前账号、当前密码、新密码；新账号选填（不修改留空）。
 * @param {{ oldUsername: string, oldPassword: string, newUsername?: string, newPassword: string }} data
 */
export function updateMyPassword(data) {
  return request.patch('/user/me/password', {
    oldUsername: data.oldUsername,
    oldPassword: data.oldPassword,
    newUsername: data.newUsername || '',
    newPassword: data.newPassword
  })
}
