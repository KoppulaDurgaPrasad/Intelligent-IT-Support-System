import { useState } from "react";

import { Link, Navigate, useNavigate } from "react-router";

import { ShieldCheck } from "lucide-react";

import AuthLayout from "../../components/layout/AuthLayout";
import FormField from "../../components/common/FormField";

import { exchangeGoogleLogin } from "../../api/authApi";

import { useAuth } from "../../context/authContext";

import { getApiError, getDashboardPath } from "../../utils/authUtils";

export default function GoogleLinkPage() {
  const navigate = useNavigate();

  const { acceptLogin, isAuthenticated, role } = useAuth();

  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [failed, setFailed] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();

    if (loading || failed) return;

    setLoading(true);
    setError("");

    try {
      const data = await exchangeGoogleLogin(password);

      acceptLogin(data);

      navigate(getDashboardPath(data.user.role), {
        replace: true,
      });
    } catch (error) {
      setError(getApiError(error, "Unable to link your Google account."));

      setFailed(true);
    } finally {
      setPassword("");
      setLoading(false);
    }
  }

  if (isAuthenticated) {
    return <Navigate to={getDashboardPath(role)} replace />;
  }

  return (
    <AuthLayout
      title="Link Google Account"
      subtitle="Confirm your existing account password to continue."
    >
      <div className="mb-6 flex items-center gap-3 rounded-lg bg-blue-50 p-4">
        <ShieldCheck size={30} className="shrink-0 text-blue-600" />

        <p className="text-sm text-blue-700">
          Password verification protects your existing employee account before
          linking it with Google.
        </p>
      </div>

      {error && (
        <div
          role="alert"
          className="mb-5 rounded-lg bg-red-50 p-4 text-red-700"
        >
          {error}

          <p className="mt-2">Return to login and restart Google Sign-In.</p>
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-5">
        <FormField
          label="Existing Account Password"
          name="password"
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          autoComplete="current-password"
          disabled={failed || loading}
          required
        />

        <button
          type="submit"
          disabled={loading || failed}
          className="w-full rounded-lg bg-blue-600 py-3 font-medium text-white disabled:opacity-50"
        >
          {loading ? "Verifying account..." : "Verify and Link Account"}
        </button>
      </form>

      <Link
        to="/login"
        replace
        className="mt-6 block text-center text-sm font-medium text-blue-600"
      >
        Return to Login
      </Link>
    </AuthLayout>
  );
}
