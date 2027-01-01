import { api } from "./http";

export async function getUserDashboard() {
  const response = await api.get("/dashboard/user");
  return response.data;
}

export async function getAdminDashboard() {
  const response = await api.get("/dashboard/admin");
  return response.data;
}
