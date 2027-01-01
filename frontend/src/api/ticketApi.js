import { api } from "./http";

export async function createTicket(data) {
  const response = await api.post("/tickets", data);
  return response.data;
}

export async function getMyTickets({
  page = 0,
  size = 10,
  status = "",
  keyword = "",
} = {}) {
  let url = "/tickets";

  const params = { page, size };

  if (keyword.trim()) {
    url = "/tickets/search";
    params.keyword = keyword.trim();
  } else if (status) {
    url = "/tickets/status";
    params.status = status;
  }

  const response = await api.get(url, { params });

  return response.data;
}

export async function getTicketById(id) {
  const response = await api.get(`/tickets/${id}`);
  return response.data;
}

export async function updateTicket(id, data) {
  const response = await api.put(`/tickets/${id}`, data);
  return response.data;
}

export async function deleteTicket(id) {
  await api.delete(`/tickets/${id}`);
}

export async function getTicketHistory(id, page = 0, size = 10) {
  const response = await api.get(`/tickets/${id}/history`, {
    params: { page, size },
  });

  return response.data;
}
