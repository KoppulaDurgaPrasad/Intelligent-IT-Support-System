import { useState, useEffect, useCallback } from "react";

import { AuthContext } from "./authContext";

import { setAccessToken, onUnauthorized } from "../api/http";

import { loginUser } from "../api/authApi";

export default function AuthProvider({ children }) {
  const [session, setSession] = useState(null);

  const logout = useCallback(() => {
    setAccessToken(null);

    setSession(null);
  }, []);

  const updateSessionUser = useCallback((updatedUser) => {
    setSession((previous) => {
      if (!previous) {
        return previous;
      }

      if (previous.user.id !== updatedUser.id) {
        return previous;
      }

      if (previous.user.role !== updatedUser.role) {
        return previous;
      }

      return {
        ...previous,
        user: {
          ...previous.user,
          ...updatedUser,
        },
      };
    });
  }, []);

  useEffect(() => {
    return onUnauthorized(logout);
  }, [logout]);

  useEffect(() => {
    if (!session) return;

    const remainingTime = session.expiresAt - Date.now();

    const timer = setTimeout(
      logout,

      Math.max(0, remainingTime),
    );

    return () => clearTimeout(timer);
  }, [session, logout]);

  function acceptLogin(data) {
    if (
      !data?.accessToken ||
      !data?.user ||
      !["USER", "ADMIN"].includes(data.user.role) ||
      !Number.isFinite(data.expiresIn) ||
      data.expiresIn <= 0
    ) {
      throw new Error("Invalid authentication response");
    }

    setAccessToken(data.accessToken);

    setSession({
      user: data.user,
      expiresAt: Date.now() + data.expiresIn * 1000,
    });

    return data.user;
  }

  async function login(credentials) {
    const data = await loginUser(credentials);

    return acceptLogin(data);
  }

  return (
    <AuthContext.Provider
      value={{
        user: session?.user ?? null,
        isAuthenticated: session !== null,
        role: session?.user?.role ?? null,
        login,
        logout,
        acceptLogin,
        updateSessionUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
