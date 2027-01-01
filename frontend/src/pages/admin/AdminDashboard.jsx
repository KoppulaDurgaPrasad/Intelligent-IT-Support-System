import { useEffect, useState } from "react";
import { Link } from "react-router";

import { getAdminDashboard } from "../../api/dashboardApi";
import { getApiError } from "../../utils/authUtils";

import AdminTicketTable from "../../components/common/AdminTicketTable";

function StatCard({ label, value }) {
  return (
    <div className="rounded-xl border border-slate-200 bg-white p-5">
      <p className="text-sm text-slate-500">{label}</p>

      <p className="mt-3 text-3xl font-bold">{value ?? "—"}</p>
    </div>
  );
}

function ChartCard({ title, data }) {
  const entries = Object.entries(data || {});

  const total = entries.reduce((sum, [, value]) => sum + Number(value), 0);

  return (
    <section className="rounded-xl border bg-white p-6">
      <h2 className="mb-5 text-lg font-semibold">{title}</h2>

      {total === 0 ? (
        <p className="text-sm text-slate-500">No ticket data available.</p>
      ) : (
        <div className="space-y-4">
          {entries.map(([name, count]) => (
            <div key={name}>
              <div className="mb-2 flex justify-between gap-3 text-sm">
                <span>{name.replaceAll("_", " ")}</span>
                <span>{count}</span>
              </div>

              <div className="h-2 rounded-full bg-slate-100">
                <div
                  className="h-full rounded-full bg-blue-600"
                  style={{
                    width: `${(count / total) * 100}%`,
                  }}
                />
              </div>
            </div>
          ))}
        </div>
      )}
    </section>
  );
}

export default function AdminDashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    getAdminDashboard()
      .then((response) => {
        if (active) setData(response);
      })
      .catch((error) => {
        if (active) setError(getApiError(error));
      });

    return () => {
      active = false;
    };
  }, []);

  if (error) {
    return <p className="text-red-600">{error}</p>;
  }

  if (!data) {
    return <p>Loading admin dashboard...</p>;
  }

  const stats = [
    ["Total Employees", data.totalUsers],
    ["Total Administrators", data.totalAdmins],
    ["Total Departments", data.totalDepartments],
    ["Total Categories", data.totalCategories],
    ["Total Tickets", data.totalTickets],
    ["Pending Tickets", data.pendingTickets],
    ["Assigned Tickets", data.assignedTickets],
    ["In Progress", data.inProgressTickets],
    ["Resolved Tickets", data.resolvedTickets],
    ["Closed Tickets", data.closedTickets],
    ["Critical Tickets", data.criticalTickets],
    ["Awaiting Review", data.reviewRequiredTickets],
  ];

  const percentage = (value) =>
    value == null ? "—" : `${Number(value).toFixed(2)}%`;

  return (
    <div className="space-y-7">
      <div>
        <h1 className="text-3xl font-bold">Admin Dashboard</h1>

        <p className="mt-2 text-slate-500">
          Monitor support operations and ML performance.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {stats.map(([label, value]) => (
          <StatCard key={label} label={label} value={value} />
        ))}
      </div>

      <h2 className="text-xl font-semibold">ML Performance</h2>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="ML Processed" value={data.mlProcessedTickets} />

        <StatCard
          label="Manual Overrides"
          value={data.manuallyOverriddenTickets}
        />

        <StatCard
          label="ML Processing Rate"
          value={percentage(data.mlProcessingRate)}
        />

        <StatCard
          label="ML Override Rate"
          value={percentage(data.mlOverrideRate)}
        />
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <StatCard
          label="Resolution Rate"
          value={percentage(data.resolutionRate)}
        />

        <StatCard
          label="Average Resolution Time"
          value={
            data.averageResolutionTimeHours == null
              ? "—"
              : `${Number(data.averageResolutionTimeHours).toFixed(1)} hours`
          }
        />
      </div>

      <div className="grid gap-5 lg:grid-cols-2">
        <ChartCard title="Tickets by Status" data={data.ticketsByStatus} />

        <ChartCard title="Tickets by Priority" data={data.ticketsByPriority} />

        <ChartCard
          title="Tickets by Department"
          data={data.ticketsByDepartment}
        />

        <ChartCard title="Tickets by Category" data={data.ticketsByCategory} />

        <ChartCard title="Tickets by Type" data={data.ticketsByType} />
      </div>

      <section>
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-xl font-semibold">Recent Tickets</h2>

          <Link to="/admin/tickets" className="text-blue-600">
            Manage all
          </Link>
        </div>

        <AdminTicketTable tickets={data.recentTickets || []} />
      </section>
    </div>
  );
}
