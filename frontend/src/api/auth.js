import request from '../utils/request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function register(data) {
  return request.post('/auth/register', {
    username: data.username,
    password: data.password,
    email: data.email
  })
}
