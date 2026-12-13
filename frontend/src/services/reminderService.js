import api from './api';

export const reminderService = {
  getHistory: async () => {
    const res = await api.get('/reminders/history');
    return res.data;
  },
  getUpcoming: async () => {
    const res = await api.get('/reminders/upcoming');
    return res.data;
  }
};
