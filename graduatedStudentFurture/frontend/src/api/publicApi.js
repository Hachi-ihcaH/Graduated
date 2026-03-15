import request from './request'

export function getPublicAll(params) {
  return request.get('/public/all', { params })
}

export function getPublicDetail(id) {
  return request.get(`/public/detail/${id}`)
}

export function getMentor() {
  return request.get('/public/mentor', { params: { _t: Date.now() } })
}
