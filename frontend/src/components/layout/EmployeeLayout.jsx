import { NavLink, Outlet, useNavigate } from "react-router";

import {
  Headphones,
  LayoutDashboard,
  PlusCircle,
  Ticket,
  LogOut,
  UserRound,
  Settings,
} from "lucide-react";

import { useAuth } from "../../context/authContext";

const navigation = [
  {
    label: "Dashboard",
    path: "/user/dashboard",
    icon: LayoutDashboard,
  },
  {
    label: "Create Ticket",
    path: "/user/tickets/new",
    icon: PlusCircle,
  },
  {
    label: "My Tickets",
    path: "/user/tickets",
    icon: Ticket,
  },
  {
    label: "My Profile",
    path: "/admin/profile",
    icon: UserRound,
  },
  {
    label: "Account Settings",
    path: "/admin/settings",
    icon: Settings,
  },
];

export default function EmployeeLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate("/login", { replace: true });
  }

  return (
    <div className="min-h-screen bg-slate-50 md:flex">
      <aside className="flex flex-col bg-slate-900 p-5 text-white md:sticky md:top-0 md:h-screen md:w-64 md:shrink-0">
        <div className="mb-10 flex items-center gap-3">
          <Headphones className="text-blue-400" size={28} />

          <h1 className="text-xl font-bold">IT Support</h1>
        </div>

        <nav className="flex flex-wrap gap-2 md:flex-col">
          {navigation.map(({ label, path, icon: Icon }) => (
            <NavLink
              key={path}
              to={path}
              end
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-lg px-4 py-3 text-sm transition ${
                  isActive
                    ? "bg-blue-600 text-white"
                    : "text-slate-300 hover:bg-slate-800"
                }`
              }
            >
              <Icon size={19} />
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="mt-auto pt-8">
          <div className="mb-5 border-t border-slate-700 pt-5">
            <p className="font-medium">{user?.fullName}</p>

            <p className="text-xs text-slate-400">Employee</p>
          </div>

          <button
            onClick={handleLogout}
            className="flex w-full items-center gap-3 rounded-lg px-4 py-3 text-slate-300 hover:bg-slate-800"
          >
            <LogOut size={19} />
            Logout
          </button>
        </div>
      </aside>

      <main className="min-w-0 flex-1 p-5 md:p-8">
        <Outlet />
      </main>
    </div>
  );
}
