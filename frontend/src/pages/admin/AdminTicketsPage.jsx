import { useEffect, useState } from "react";

import { getAdminTickets } from "../../api/adminApi";
import { getApiError } from "../../utils/authUtils";

import AdminTicketTable from "../../components/common/AdminTicketTable";

const statuses = [
  "PENDING",
  "ASSIGNED",
  "IN_PROGRESS",
  "RESOLVED",
  "CLOSED",
  "REOPENED",
];

const priorities = [
  "CRITICAL",
  "HIGH",
  "MEDIUM",
  "LOW",
  "SECURITY_REVIEW",
  "MANUAL_REVIEW",
  "NOT_APPLICABLE",
];

export default function AdminTicketsPage() {
  const [result, setResult] = useState(null);
  const [page, setPage] = useState(0);

  const [filter, setFilter] = useState("all");
  const [searchInput, setSearchInput] = useState("");
  const [keyword, setKeyword] = useState("");

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    setLoading(true);
    setError("");

    getAdminTickets({
      page,
      size: 10,
      filter,
      keyword,
    })
      .then((data) => {
        if (!active) return;

        if (!Array.isArray(data.content)) {
          throw new Error("Unexpected pagination response");
        }

        setResult(data);
      })
      .catch((error) => {
        if (active) {
          setError(getApiError(error, "Unable to load tickets."));
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [page, filter, keyword]);

  function handleSearch(e) {
    e.preventDefault();

    setPage(0);
    setFilter("all");
    setKeyword(searchInput.trim());
  }

  function handleFilter(e) {
    setPage(0);
    setKeyword("");
    setSearchInput("");
    setFilter(e.target.value);
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold">Manage Tickets</h1>

        <p className="mt-2 text-slate-500">
          Review, assign and resolve employee support tickets.
        </p>
      </div>

      <div className="flex flex-wrap gap-3 rounded-xl border bg-white p-4">
        <form onSubmit={handleSearch} className="flex flex-1 gap-2">
          <input
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
            placeholder="Search tickets..."
            className="min-w-0 flex-1 rounded-lg border px-4 py-2"
          />

          <button
            type="submit"
            className="rounded-lg bg-blue-600 px-5 py-2 text-white"
          >
            Search
          </button>
        </form>

        <select
          value={filter}
          onChange={handleFilter}
          className="rounded-lg border bg-white px-4 py-2"
          aria-label="Filter tickets"
        >
          <option value="all">All Tickets</option>
          <option value="review">Requires Review</option>
          <option value="archived">Archived Tickets</option>

          <optgroup label="Ticket Status">
            {statuses.map((status) => (
              <option key={status} value={`status:${status}`}>
                {status.replaceAll("_", " ")}
              </option>
            ))}
          </optgroup>

          <optgroup label="Priority">
            {priorities.map((priority) => (
              <option key={priority} value={`priority:${priority}`}>
                {priority.replaceAll("_", " ")}
              </option>
            ))}
          </optgroup>
        </select>
      </div>

      {loading ? (
        <p>Loading tickets...</p>
      ) : error ? (
        <p role="alert" className="text-red-600">
          {error}
        </p>
      ) : (
        <>
          <AdminTicketTable tickets={result?.content || []} />

          <div className="flex flex-wrap items-center justify-between gap-3">
            <p className="text-sm text-slate-500">
              {result?.totalElements ?? 0} tickets
            </p>

            <div className="flex items-center gap-3">
              <button
                disabled={page === 0}
                onClick={() => setPage(page - 1)}
                className="rounded-lg border px-4 py-2 disabled:opacity-40"
              >
                Previous
              </button>

              <span className="text-sm">
                {page + 1} / {Math.max(1, result?.totalPages || 0)}
              </span>

              <button
                disabled={page + 1 >= (result?.totalPages || 0)}
                onClick={() => setPage(page + 1)}
                className="rounded-lg border px-4 py-2 disabled:opacity-40"
              >
                Next
              </button>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
