import request from '@/utils/request';

export function listClasses() {
  return request.get('/api/classes');
}

export function listThemes() {
  return request.get('/api/themes');
}

export function listTags() {
  return request.get('/api/tags');
}

export function uploadResources(formData, onUploadProgress) {
  return request.post('/api/resources/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress
  });
}

export function searchResources(payload) {
  return request.post('/api/resources/search', payload);
}

export function getRecent(limit = 8) {
  return request.get('/api/resources/recent', { params: { limit } });
}

export function getHotTags(limit = 10) {
  return request.get('/api/resources/hot-tags', { params: { limit } });
}

export function toggleFavorite(id, favorite) {
  if (favorite) {
    return request.post(`/api/resources/${id}/favorite`);
  }
  return request.delete(`/api/resources/${id}/favorite`);
}

export function getMyFavorites(pageNo = 1, pageSize = 10) {
  return request.get('/api/users/me/favorites', { params: { pageNo, pageSize } });
}

export function deleteResource(id) {
  return request.delete(`/api/resources/${id}`);
}

export function updateResource(id, data) {
  return request.put(`/api/resources/${id}`, data);
}
