import { useState } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router";

import AuthLayout from "../../components/layout/AuthLayout";
import FormField from "../../components/common/FormField";
import { useAuth } from "../../context/authContext";
import {
  getDashboardPath,
  getApiError,
  getGoogleErrorMessage,
} from "../../utils/authUtils";
import { startGoogleLogin } from "../../api/authApi";

export default function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const googleError = getGoogleErrorMessage(location.search);

  const { login, isAuthenticated, role } = useAuth();

  const [form, setForm] = useState({
    email: location.state?.email || "",
    password: "",
  });

  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  function handleChange(e) {
    setForm((previous) => ({
      ...previous,
      [e.target.name]: e.target.value,
    }));

    setError("");
  }

  async function handleSubmit(e) {
    e.preventDefault();

    setLoading(true);
    setError("");

    try {
      const user = await login({
        email: form.email.trim().toLowerCase(),
        password: form.password,
      });

      navigate(getDashboardPath(user.role), {
        replace: true,
      });
    } catch (error) {
      setError(getApiError(error, "Invalid email or password"));
    } finally {
      setLoading(false);
    }
  }

  if (isAuthenticated) {
    return <Navigate to={getDashboardPath(role)} replace />;
  }

  return (
    <AuthLayout
      title="Welcome back"
      subtitle="Sign in to your IT Support account."
    >
      {location.state?.registrationSuccess && (
        <div className="mb-5 rounded-lg bg-green-50 p-4 text-sm text-green-700">
          Registration successful. Please sign in.
        </div>
      )}
      {location.state?.passwordChanged && (
        <div
          role="status"
          className="mb-5 rounded-lg bg-green-50 p-4 text-sm text-green-700"
        >
          Password changed successfully. Please sign in again.
        </div>
      )}

      {error && (
        <div
          role="alert"
          className="mb-5 rounded-lg bg-red-50 p-4 text-sm text-red-700"
        >
          {error}
        </div>
      )}
      {googleError && (
        <div
          role="alert"
          className="mb-5 rounded-lg bg-red-50 p-4 text-sm text-red-700"
        >
          {googleError}
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-5">
        <FormField
          label="Email address"
          name="email"
          type="email"
          value={form.email}
          onChange={handleChange}
          autoComplete="username"
          required
        />

        <FormField
          label="Password"
          name="password"
          type={showPassword ? "text" : "password"}
          value={form.password}
          onChange={handleChange}
          autoComplete="current-password"
          required
        />

        <button
          type="button"
          onClick={() => setShowPassword(!showPassword)}
          className="text-sm text-slate-600"
        >
          {showPassword ? "Hide password" : "Show password"}
        </button>

        <button
          type="submit"
          disabled={loading}
          className="w-full rounded-lg bg-blue-600 py-3 font-medium text-white hover:bg-blue-700 disabled:opacity-50"
        >
          {loading ? "Signing in..." : "Sign in"}
        </button>

        <div className="my-6 flex items-center gap-3">
          <div className="h-px flex-1 bg-slate-200" />

          <span className="text-sm text-slate-500">or</span>

          <div className="h-px flex-1 bg-slate-200" />
        </div>

        <button
          type="button"
          onClick={startGoogleLogin}
          disabled={loading}
          className="flex w-full items-center justify-center gap-3 rounded-lg border border-slate-300 bg-white py-3 font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
        >
          Continue with Google
        </button>
      </form>

      <p className="mt-6 text-center text-sm text-slate-600">
        Don't have an account?{" "}
        <Link to="/register" className="font-semibold text-blue-600">
          Register
        </Link>
      </p>
    </AuthLayout>
  );
}
