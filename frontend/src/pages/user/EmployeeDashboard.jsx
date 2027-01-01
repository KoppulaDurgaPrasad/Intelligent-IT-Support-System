import { useEffect, useState } from "react";
import { Link } from "react-router";

import {
  Ticket,
  Clock,
  LoaderCircle,
  CheckCircle2,
  Plus,
  AlertTriangle,
} from "lucide-react";

import { getUserDashboard } from "../../api/dashboardApi";
import { getApiError } from "../../utils/authUtils";

import TicketTable from "../../components/common/TicketTable";

function StatCard({ icon: Icon, label, value, color }) {
  return (
    <div className="rounded-xl border border-slate-200 bg-white p-5">
      <div className="flex items-center justify-between gap-3">
        <p className="text-sm text-slate-500">{label}</p>

        <Icon size={23} className={color} />
      </div>

      <p className="mt-4 text-3xl font-bold">{value ?? 0}</p>
    </div>
  );
}

function Distribution({ title, data = {} }) {
  const entries = Object.entries(data);

  const total = entries.reduce((sum, [, value]) => sum + Number(value), 0);

  return (
    <div className="rounded-xl border border-slate-200 bg-white p-6">
      <h2 className="mb-6 text-lg font-semibold">{title}</h2>

      {total === 0 ? (
        <p className="text-sm text-slate-500">No ticket data available.</p>
      ) : (
        <div className="space-y-4">
          {entries.map(([label, value]) => (
            <div key={label}>
              <div className="mb-2 flex justify-between text-sm">
                <span>{label.replaceAll("_", " ")}</span>
                <span>{value}</span>
              </div>

              <div className="h-2 overflow-hidden rounded-full bg-slate-100">
                <div
                  className="h-full rounded-full bg-blue-600"
                  style={{
                    width: `${(value / total) * 100}%`,
                  }}
                />
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default function EmployeeDashboard() {
  const [dashboard, setDashboard] = useState(null);
  const [error, setError] = useState("");
  const [retry, setRetry] = useState(0);

  useEffect(() => {
    let active = true;

    setError("");
    setDashboard(null);

    getUserDashboard()
      .then((data) => {
        if (active) setDashboard(data);
      })
      .catch((error) => {
        if (active) setError(getApiError(error));
      });

    return () => {
      active = false;
    };
  }, [retry]);

  if (error) {
    return (
      <div className="rounded-lg bg-red-50 p-5 text-red-700">
        {error}

        <button
          onClick={() => setRetry((value) => value + 1)}
          className="ml-3 underline"
        >
          Retry
        </button>
      </div>
    );
  }

  if (!dashboard) {
    return <p>Loading dashboard...</p>;
  }

  return (
    <div className="space-y-7">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold">Welcome, {dashboard.userName}</h1>

          <p className="mt-2 text-slate-500">
            Manage your IT support requests.
          </p>
        </div>

        <Link
          to="/user/tickets/new"
          className="flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-white"
        >
          <Plus size={19} />
          New Ticket
        </Link>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          icon={Ticket}
          label="Total Tickets"
          value={dashboard.totalTickets}
          color="text-blue-600"
        />

        <StatCard
          icon={Clock}
          label="Pending Tickets"
          value={dashboard.pendingTickets}
          color="text-amber-600"
        />

        <StatCard
          icon={LoaderCircle}
          label="In Progress"
          value={dashboard.inProgressTickets}
          color="text-purple-600"
        />

        <StatCard
          icon={CheckCircle2}
          label="Resolved Tickets"
          value={dashboard.resolvedTickets}
          color="text-green-600"
        />

        <StatCard
          icon={AlertTriangle}
          label="Critical Tickets"
          value={dashboard.criticalTickets}
          color="text-red-600"
        />

        <StatCard
          icon={Ticket}
          label="Assigned Tickets"
          value={dashboard.assignedTickets}
          color="text-blue-600"
        />

        <StatCard
          icon={CheckCircle2}
          label="Closed Tickets"
          value={dashboard.closedTickets}
          color="text-green-600"
        />

        <StatCard
          icon={Clock}
          label="Awaiting Review"
          value={dashboard.reviewRequiredTickets}
          color="text-orange-600"
        />
      </div>

      <div className="grid gap-5 lg:grid-cols-2">
        <Distribution
          title="Tickets by Status"
          data={dashboard.ticketsByStatus || {}}
        />

        <Distribution
          title="Tickets by Priority"
          data={dashboard.ticketsByPriority || {}}
        />
      </div>

      <section>
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-xl font-semibold">Recent Tickets</h2>

          <Link
            to="/user/tickets"
            className="text-sm font-medium text-blue-600"
          >
            View all
          </Link>
        </div>

        <TicketTable tickets={dashboard.recentTickets || []} />
      </section>
    </div>
  );
}
