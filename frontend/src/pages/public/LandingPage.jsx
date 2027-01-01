import { Link } from "react-router";
import {
  Headphones,
  ArrowRight,
  BrainCircuit,
  ShieldCheck,
  ClipboardList,
  Network,
} from "lucide-react";

import { useAuth } from "../../context/authContext";

export default function LandingPage() {
  const { isAuthenticated, role } = useAuth();

  const dashboardPath =
    role === "ADMIN" ? "/admin/dashboard" : "/user/dashboard";

  const features = [
    {
      icon: BrainCircuit,
      title: "Intelligent Classification",
      description:
        "Automatically categorize IT support requests using machine learning and natural language processing.",
    },
    {
      icon: Network,
      title: "Smart Ticket Routing",
      description:
        "Recommend the appropriate support department based on the reported issue.",
    },
    {
      icon: ClipboardList,
      title: "Ticket Tracking",
      description:
        "Monitor ticket progress from submission to resolution with activity history.",
    },
    {
      icon: ShieldCheck,
      title: "Role-Based Access",
      description:
        "Dedicated employee and administrator interfaces with secure authentication.",
    },
  ];

  return (
    <div className="min-h-screen bg-white text-slate-900">
      <header className="border-b border-slate-200">
        <nav className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-4 px-6 py-5">
          <Link to="/" className="flex items-center gap-3">
            <div className="rounded-lg bg-blue-600 p-2.5 text-white">
              <Headphones size={23} />
            </div>

            <span className="text-xl font-bold">IT Support</span>
          </Link>

          <a
            href="#features"
            className="hidden text-sm font-medium text-slate-600 hover:text-blue-600 md:block"
          >
            Features
          </a>

          <div className="flex items-center gap-3">
            {isAuthenticated ? (
              <Link
                to={dashboardPath}
                className="rounded-lg bg-blue-600 px-5 py-2.5 text-white"
              >
                Dashboard
              </Link>
            ) : (
              <>
                <Link to="/login" className="px-4 py-2 text-sm font-medium">
                  Sign in
                </Link>

                <Link
                  to="/register"
                  className="rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                >
                  Register
                </Link>
              </>
            )}
          </div>
        </nav>
      </header>

      <main>
        <section className="mx-auto grid max-w-7xl items-center gap-14 px-6 py-24 lg:grid-cols-2">
          <div>
            <p className="mb-5 text-sm font-semibold text-blue-700">
              Intelligent IT Service Management
            </p>

            <h1 className="text-4xl font-bold leading-tight tracking-tight md:text-6xl">
              Resolve IT issues.
              <span className="block text-blue-600">Work smarter.</span>
            </h1>

            <p className="mt-6 max-w-xl text-lg leading-relaxed text-slate-600">
              Submit, classify and manage IT support tickets through a
              centralized platform powered by machine learning.
            </p>

            <Link
              to={isAuthenticated ? dashboardPath : "/register"}
              className="mt-8 inline-flex items-center gap-3 rounded-lg bg-blue-600 px-6 py-3.5 font-medium text-white hover:bg-blue-700"
            >
              {isAuthenticated ? "Open Dashboard" : "Get Started"}

              <ArrowRight size={18} />
            </Link>
          </div>

          <div className="rounded-2xl border border-slate-200 bg-slate-50 p-6 md:p-9">
            <div className="mb-5 flex items-center gap-3">
              <div className="rounded-lg bg-blue-100 p-3 text-blue-700">
                <ClipboardList size={24} />
              </div>

              <div>
                <h2 className="font-semibold">Ticket classification</h2>

                <p className="text-xs text-slate-500">Example ticket</p>
              </div>
            </div>

            <div className="space-y-5 rounded-xl border border-slate-200 bg-white p-5">
              <div>
                <p className="text-xs font-medium text-slate-500">
                  Ticket title
                </p>

                <p className="mt-1 font-semibold">
                  Unable to access company network
                </p>
              </div>

              <div className="border-t border-slate-100 pt-4">
                <p className="text-xs text-slate-500">Predicted category</p>

                <p className="mt-1 font-medium">Network and Infrastructure</p>
              </div>

              <div>
                <p className="text-xs text-slate-500">Recommended department</p>

                <p className="mt-1 font-medium">IT Infrastructure</p>
              </div>

              <span className="inline-block rounded-md bg-amber-50 px-3 py-2 text-sm font-medium text-amber-700">
                Awaiting administrator review
              </span>
            </div>
          </div>
        </section>

        <section
          id="features"
          className="border-y border-slate-200 bg-slate-50"
        >
          <div className="mx-auto max-w-7xl px-6 py-20">
            <h2 className="mb-10 text-3xl font-bold">Features</h2>

            <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
              {features.map(({ icon: Icon, title, description }) => (
                <article
                  key={title}
                  className="rounded-xl border border-slate-200 bg-white p-6"
                >
                  <Icon size={28} className="mb-5 text-blue-600" />

                  <h3 className="mb-3 font-semibold">{title}</h3>

                  <p className="text-sm leading-relaxed text-slate-600">
                    {description}
                  </p>
                </article>
              ))}
            </div>
          </div>
        </section>
      </main>

      <footer className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-4 px-6 py-8 text-sm text-slate-500">
        <span>© {new Date().getFullYear()} IT Support System</span>

        <Link to="/login" className="hover:text-blue-600">
          Sign in
        </Link>
      </footer>
    </div>
  );
}
