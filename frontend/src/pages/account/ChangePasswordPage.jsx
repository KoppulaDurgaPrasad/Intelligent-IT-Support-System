import { useState } from "react";
import { useNavigate } from "react-router";

import { ShieldCheck, Eye, EyeOff } from "lucide-react";

import FormField from "../../components/common/FormField";

import { changePassword } from "../../api/accountApi";
import { useAuth } from "../../context/authContext";
import { getApiError } from "../../utils/authUtils";

export default function ChangePasswordPage() {
  const navigate = useNavigate();
  const { logout } = useAuth();

  const [form, setForm] = useState({
    currentPassword: "",
    newPassword: "",
    confirmPassword: "",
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

    setError("");

    if (form.newPassword.length < 12) {
      setError("New password must contain at least 12 characters.");
      return;
    }

    if (new TextEncoder().encode(form.newPassword).length > 72) {
      setError("Password cannot exceed 72 UTF-8 bytes.");
      return;
    }

    if (form.newPassword !== form.confirmPassword) {
      setError("New password and confirmation do not match.");
      return;
    }

    if (form.currentPassword === form.newPassword) {
      setError("New password must be different from the current password.");
      return;
    }

    setLoading(true);

    try {
      await changePassword(form);

      logout();

      navigate("/login", {
        replace: true,
        state: {
          passwordChanged: true,
        },
      });
    } catch (error) {
      setError(getApiError(error, "Password change failed."));
    } finally {
      setLoading(false);
    }
  }

  const passwordType = showPassword ? "text" : "password";

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div>
        <h1 className="text-3xl font-bold">Account Settings</h1>

        <p className="mt-2 text-slate-500">Manage your account security.</p>
      </div>

      <section className="rounded-xl border border-slate-200 bg-white p-7">
        <div className="mb-6 flex items-center gap-3">
          <div className="rounded-lg bg-blue-100 p-3 text-blue-700">
            <ShieldCheck size={25} />
          </div>

          <div>
            <h2 className="text-xl font-semibold">Change Password</h2>

            <p className="text-sm text-slate-500">
              You will need to sign in again after changing your password.
            </p>
          </div>
        </div>

        {error && (
          <div
            role="alert"
            className="mb-5 rounded-lg bg-red-50 p-4 text-red-700"
          >
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-5">
          <FormField
            label="Current Password"
            name="currentPassword"
            type={passwordType}
            value={form.currentPassword}
            onChange={handleChange}
            autoComplete="current-password"
            required
          />

          <FormField
            label="New Password"
            name="newPassword"
            type={passwordType}
            value={form.newPassword}
            onChange={handleChange}
            autoComplete="new-password"
            minLength={12}
            required
          />

          <FormField
            label="Confirm New Password"
            name="confirmPassword"
            type={passwordType}
            value={form.confirmPassword}
            onChange={handleChange}
            autoComplete="new-password"
            required
          />

          <button
            type="button"
            onClick={() => setShowPassword((previous) => !previous)}
            className="flex items-center gap-2 text-sm text-slate-600"
          >
            {showPassword ? <EyeOff size={17} /> : <Eye size={17} />}

            {showPassword ? "Hide passwords" : "Show passwords"}
          </button>

          <div className="rounded-lg bg-slate-50 p-4 text-sm text-slate-600">
            <p className="mb-2 font-medium">Password requirements</p>

            <ul className="list-disc space-y-1 pl-5">
              <li>At least 12 characters.</li>
              <li>Maximum 72 UTF-8 bytes.</li>
              <li>Must differ from your current password.</li>
            </ul>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-lg bg-blue-600 py-3 font-medium text-white disabled:opacity-50"
          >
            {loading ? "Changing password..." : "Change Password"}
          </button>
        </form>
      </section>
    </div>
  );
}
