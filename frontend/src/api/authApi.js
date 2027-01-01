import { api, publicApi, googleApi } from "./http";

export async function getEmployeeDepartments() {
  const response = await publicApi.get("/auth/departments");

  return response.data;
}

export async function registerUser(data) {
  const response = await publicApi.post("/auth/register", data);

  return response.data;
}

export async function loginUser(data) {
  const response = await publicApi.post("/auth/login", data);

  return response.data;
}

export async function getProfile() {
  const response = await api.get("/account/profile");

  return response.data;
}

export function startGoogleLogin() {
  window.location.assign(
    `${import.meta.env.VITE_BACKEND_URL}/oauth2/authorization/google`,
  );
}

export async function exchangeGoogleLogin(password) {
  const csrfResponse = await googleApi.get("/auth/google/csrf");

  const { headerName, token } = csrfResponse.data;

  const response = await googleApi.post(
    "/auth/google/exchange",
    password === undefined ? {} : { password },
    {
      headers: {
        [headerName]: token,
      },
    },
  );

  return response.data;
}
