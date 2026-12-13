import api from './api';

export const documentService = {
  list: async (params = {}) => {
    const cleanParams = Object.fromEntries(
      Object.entries(params).filter(([, v]) => v !== '' && v !== null && v !== undefined)
    );
    const res = await api.get('/documents', { params: cleanParams });
    return res.data;
  },
  getById: async (id) => {
    const res = await api.get(`/documents/${id}`);
    return res.data;
  },
  create: async (data) => {
    const res = await api.post('/documents', data);
    return res.data;
  },
  update: async (id, data) => {
    const res = await api.put(`/documents/${id}`, data);
    return res.data;
  },
  renew: async (id, data) => {
    const res = await api.patch(`/documents/${id}/renew`, data);
    return res.data;
  },
  remove: async (id) => {
    await api.delete(`/documents/${id}`);
  }
};
