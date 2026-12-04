import { apiClient } from '../../api/axiosClient';

export async function getVendorDashboard() {
  const { data } = await apiClient.get('/vendor/dashboard');
  return data;
}

export async function getAdminDashboard() {
  const { data } = await apiClient.get('/admin/dashboard');
  return data;
}