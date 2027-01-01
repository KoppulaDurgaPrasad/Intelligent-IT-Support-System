import { Link } from "react-router";
import { Headphones, ArrowLeft } from "lucide-react";

export default function AuthLayout({
  title,
  subtitle,
  wide = false,
  children,
}) {
  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-6 py-5">
          <Link to="/" className="flex items-center gap-3">
            <div className="rounded-lg bg-blue-600 p-2 text-white">
              <Headphones size={22} />
            </div>

            <span className="text-lg font-bold">IT Support</span>
          </Link>

          <Link
            to="/"
            className="flex items-center gap-2 text-sm text-slate-600 hover:text-blue-600"
          >
            <ArrowLeft size={16} />
            Back to home
          </Link>
        </div>
      </header>

      <main className="px-4 py-12">
        <div
          className={`mx-auto rounded-2xl border border-slate-200 bg-white p-6 shadow-sm md:p-10 ${
            wide ? "max-w-4xl" : "max-w-md"
          }`}
        >
          <h1 className="text-3xl font-bold text-slate-900">{title}</h1>

          <p className="mb-8 mt-2 text-sm text-slate-500">{subtitle}</p>

          {children}
        </div>
      </main>
    </div>
  );
}
