import { api } from "./http";

const BASE = "/admin/tickets";

export async function getAdminTickets({
  page = 0,
  size = 10,
  filter = "all",
  keyword = "",
} = {}) {
  let url = BASE;

  const params = { page, size };

  if (keyword.trim()) {
    url += "/search";
    params.keyword = keyword.trim();
  } else if (filter === "review") {
    url += "/requires-review";
  } else if (filter === "archived") {
    url += "/archived";
  } else if (filter.startsWith("status:")) {
    url += "/status";
    params.status = filter.split(":")[1];
  } else if (filter.startsWith("priority:")) {
    url += "/priority";
    params.priority = filter.split(":")[1];
  }

  const response = await api.get(url, { params });

  return response.data;
}

export async function getAdminTicket(id) {
  const response = await api.get(`${BASE}/${id}`);
  return response.data;
}

export async function reviewTicket(id, data) {
  const response = await api.put(`${BASE}/${id}/review`, data);

  return response.data;
}

export async function assignTicket(id, data) {
  const response = await api.put(`${BASE}/${id}/assign`, data);

  return response.data;
}

export async function updateTicketStatus(id, data) {
  const response = await api.put(`${BASE}/${id}/status`, data);

  return response.data;
}

export async function archiveTicket(id) {
  await api.delete(`${BASE}/${id}`);
}

export async function getActiveCategories() {
  const response = await api.get("/admin/categories/active");

  return response.data;
}

export async function getSupportDepartments() {
  const response = await api.get("/admin/departments/support");

  return response.data;
}

export async function getAssignableAdmins() {
  const response = await api.get("/admin/users/assignable-admins");

  return response.data;
}

export async function getAdminTicketHistory(id, page = 0, size = 10) {
  const response = await api.get(`${BASE}/${id}/history`, {
    params: { page, size },
  });

  return response.data;
}

export async function getAdminUsers({ page = 0, size = 10, active = "" } = {}) {
  const params = { page, size };

  if (active !== "") {
    params.active = active === "true" || active === true;
  }

  const response = await api.get("/admin/users", {
    params,
  });

  return response.data;
}

export async function getAdminUser(id) {
  const response = await api.get(`/admin/users/${id}`);

  return response.data;
}

export async function updateUserStatus(id, active) {
  const response = await api.patch(`/admin/users/${id}/status`, { active });

  return response.data;
}

export async function getAllDepartments() {
  const response = await api.get("/admin/departments");

  return response.data;
}

export async function createDepartment(data) {
  const response = await api.post("/admin/departments", data);

  return response.data;
}

export async function updateDepartment(id, data) {
  const response = await api.put(`/admin/departments/${id}`, data);

  return response.data;
}

export async function changeDepartmentStatus(id, active) {
  const action = active ? "activate" : "deactivate";

  const response = await api.patch(`/admin/departments/${id}/${action}`);

  return response.data;
}

export async function getAllCategories() {
  const response = await api.get("/admin/categories");

  return response.data;
}

export async function createCategory(data) {
  const response = await api.post("/admin/categories", data);

  return response.data;
}

export async function updateCategory(id, data) {
  const response = await api.put(`/admin/categories/${id}`, data);

  return response.data;
}

export async function changeCategoryStatus(id, active) {
  const action = active ? "activate" : "deactivate";

  const response = await api.patch(`/admin/categories/${id}/${action}`);

  return response.data;
}

export async function getRecentAdminActivity(limit = 10) {
  const response = await api.get("/admin/history/recent", {
    params: { limit },
  });

  return response.data;
}
