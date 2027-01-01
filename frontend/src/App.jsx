import { Routes, Route, Link, useNavigate } from "react-router";

import LandingPage from "./pages/public/LandingPage";
import LoginPage from "./pages/auth/LoginPage";
import RegisterPage from "./pages/auth/RegisterPage";
import EmployeeLayout from "./components/layout/EmployeeLayout";

import EmployeeDashboard from "./pages/user/EmployeeDashboard";
import TicketFormPage from "./pages/user/TicketFormPage";
import MyTicketsPage from "./pages/user/MyTicketsPage";
import TicketDetailsPage from "./pages/user/TicketDetailsPage";
import AdminLayout from "./components/layout/AdminLayout";

import AdminDashboard from "./pages/admin/AdminDashboard";

import AdminTicketsPage from "./pages/admin/AdminTicketsPage";

import AdminTicketDetails from "./pages/admin/AdminTicketDetails";

import ProtectedRoute from "./routes/ProtectedRoute";

import AdminUsersPage from "./pages/admin/AdminUsersPage";
import AdminCatalogPage from "./pages/admin/AdminCatalogPage";
import AdminActivityPage from "./pages/admin/AdminActivityPage";
import ProfilePage from "./pages/account/ProfilePage";

import ChangePasswordPage from "./pages/account/ChangePasswordPage";
import GoogleLinkPage from "./pages/auth/GoogleLinkPage";

import GoogleSuccessPage from "./pages/auth/GoogleSuccessPage";

import { useAuth } from "./context/authContext";

function DashboardPlaceholder() {
  const { user, role, logout } = useAuth();

  const navigate = useNavigate();

  function handleLogout() {
    logout();

    navigate("/login", {
      replace: true,
    });
  }

  return (
    <div className="min-h-screen bg-slate-50 p-6 md:p-12">
      <div className="mx-auto max-w-4xl rounded-xl border border-slate-200 bg-white p-8 shadow-sm">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-3xl font-bold">
            {role === "ADMIN" ? "Admin Dashboard" : "Employee Dashboard"}
          </h1>

          <button
            onClick={handleLogout}
            className="rounded-lg bg-slate-900 px-5 py-2.5 text-white"
          >
            Logout
          </button>
        </div>

        <div className="mt-7 space-y-3 text-slate-700">
          <p>
            Welcome, <strong>{user?.fullName || user?.firstName}</strong>
          </p>

          <p>Email: {user?.email}</p>

          <p>Role: {role}</p>

          <div className="rounded-lg bg-green-50 p-4 text-green-700">
            Authentication successful.
          </div>
        </div>
      </div>
    </div>
  );
}

function GoogleAuthPlaceholder() {
  return (
    <div className="p-10 text-center">
      <h1 className="text-xl font-semibold">
        Google authentication integration is pending.
      </h1>

      <Link to="/login" className="mt-4 inline-block text-blue-600">
        Return to login
      </Link>
    </div>
  );
}

function NotFoundPage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-4">
      <h1 className="text-6xl font-bold text-slate-800">404</h1>

      <p className="text-slate-500">Page not found</p>

      <Link to="/" className="rounded-lg bg-blue-600 px-5 py-3 text-white">
        Back to home
      </Link>
    </div>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />

      <Route path="/login" element={<LoginPage />} />

      <Route path="/register" element={<RegisterPage />} />

      <Route path="/oauth2/success" element={<GoogleSuccessPage />} />

      <Route path="/oauth2/link" element={<GoogleLinkPage />} />

      <Route element={<ProtectedRoute allowedRoles={["USER"]} />}>
        <Route path="/user" element={<EmployeeLayout />}>
          <Route path="profile" element={<ProfilePage />} />

          <Route path="settings" element={<ChangePasswordPage />} />
          <Route path="dashboard" element={<EmployeeDashboard />} />

          <Route path="tickets" element={<MyTicketsPage />} />

          <Route path="tickets/new" element={<TicketFormPage />} />

          <Route path="tickets/:id" element={<TicketDetailsPage />} />

          <Route path="tickets/:id/edit" element={<TicketFormPage />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute allowedRoles={["ADMIN"]} />}>
        <Route path="/admin" element={<AdminLayout />}>
          <Route path="profile" element={<ProfilePage />} />

          <Route path="settings" element={<ChangePasswordPage />} />
          <Route path="dashboard" element={<AdminDashboard />} />

          <Route path="tickets" element={<AdminTicketsPage />} />

          <Route path="tickets/:id" element={<AdminTicketDetails />} />

          <Route path="users" element={<AdminUsersPage />} />

          <Route
            path="departments"
            element={<AdminCatalogPage key="departments" kind="departments" />}
          />

          <Route
            path="categories"
            element={<AdminCatalogPage key="categories" kind="categories" />}
          />

          <Route path="activity" element={<AdminActivityPage />} />
        </Route>
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
