import request from '@/utils/request';

export function listUsers(keyword) {
  return request.get('/api/users', { params: { keyword } });
}

export function listRoles() {
  return request.get('/api/roles');
}

export function createUser(data) {
  return request.post('/api/users', data);
}

export function updateUser(id, data) {
  return request.put(`/api/users/${id}`, data);
}

export function createClass(data) {
  return request.post('/api/classes', data);
}

export function updateClass(id, data) {
  return request.put(`/api/classes/${id}`, data);
}

export function deleteClass(id) {
  return request.delete(`/api/classes/${id}`);
}

export function createTheme(data) {
  return request.post('/api/themes', data);
}

export function updateTheme(id, data) {
  return request.put(`/api/themes/${id}`, data);
}

export function deleteTheme(id) {
  return request.delete(`/api/themes/${id}`);
}

export function createTag(data) {
  return request.post('/api/tags', data);
}

export function updateTag(id, data) {
  return request.put(`/api/tags/${id}`, data);
}

export function deleteTag(id) {
  return request.delete(`/api/tags/${id}`);
}
