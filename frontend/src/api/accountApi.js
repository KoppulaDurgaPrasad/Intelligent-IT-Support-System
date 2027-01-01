import { api } from "./http";

export async function getAccountProfile() {
  const response = await api.get("/account/profile");

  return response.data;
}

export async function updateAccountProfile(data) {
  const response = await api.put("/account/profile", data);

  return response.data;
}

export async function changePassword(data) {
  await api.put("/account/password", data);
}
