import { useEffect, useState } from "react";
import { Link } from "react-router";

import { Plus, Search } from "lucide-react";

import { getMyTickets } from "../../api/ticketApi";
import { getApiError } from "../../utils/authUtils";

import TicketTable from "../../components/common/TicketTable";

const statuses = [
  "PENDING",
  "ASSIGNED",
  "IN_PROGRESS",
  "RESOLVED",
  "CLOSED",
  "REOPENED",
];

export default function MyTicketsPage() {
  const [result, setResult] = useState(null);
  const [page, setPage] = useState(0);
  const [status, setStatus] = useState("");

  const [searchInput, setSearchInput] = useState("");
  const [keyword, setKeyword] = useState("");

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    setLoading(true);
    setError("");

    getMyTickets({
      page,
      size: 10,
      status,
      keyword,
    })
      .then((data) => {
        if (active) {
          if (!Array.isArray(data.content)) {
            throw new Error("Unexpected pagination response");
          }

          setResult(data);
        }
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
  }, [page, status, keyword]);

  function handleSearch(e) {
    e.preventDefault();

    setStatus("");
    setPage(0);
    setKeyword(searchInput.trim());
  }

  function handleStatusChange(e) {
    setKeyword("");
    setSearchInput("");
    setPage(0);
    setStatus(e.target.value);
  }

  function clearFilters() {
    setStatus("");
    setKeyword("");
    setSearchInput("");
    setPage(0);
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold">My Tickets</h1>

          <p className="mt-2 text-slate-500">
            View and manage your submitted tickets.
          </p>
        </div>

        <Link
          to="/user/tickets/new"
          className="flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-white"
        >
          <Plus size={18} />
          Create Ticket
        </Link>
      </div>

      <div className="flex flex-wrap items-center gap-3 rounded-xl border border-slate-200 bg-white p-4">
        <form onSubmit={handleSearch} className="flex flex-1 gap-2">
          <input
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
            placeholder="Search tickets..."
            className="min-w-0 flex-1 rounded-lg border px-4 py-2"
          />

          <button
            type="submit"
            aria-label="Search tickets"
            className="rounded-lg bg-blue-600 p-3 text-white"
          >
            <Search size={18} />
          </button>
        </form>

        <select
          value={status}
          onChange={handleStatusChange}
          aria-label="Filter by status"
          className="rounded-lg border bg-white px-4 py-2"
        >
          <option value="">All Statuses</option>

          {statuses.map((value) => (
            <option key={value} value={value}>
              {value.replaceAll("_", " ")}
            </option>
          ))}
        </select>

        <button
          onClick={clearFilters}
          className="rounded-lg border px-4 py-2 text-sm"
        >
          Clear
        </button>
      </div>

      {loading ? (
        <p>Loading tickets...</p>
      ) : error ? (
        <div role="alert" className="rounded-lg bg-red-50 p-4 text-red-700">
          {error}
        </div>
      ) : (
        <>
          <TicketTable tickets={result?.content || []} />

          <div className="flex items-center justify-between gap-4">
            <p className="text-sm text-slate-500">
              {result?.totalElements ?? 0} tickets
            </p>

            <div className="flex items-center gap-3">
              <button
                disabled={page === 0}
                onClick={() => setPage((value) => value - 1)}
                className="rounded-lg border bg-white px-4 py-2 disabled:opacity-40"
              >
                Previous
              </button>

              <span className="text-sm">
                {page + 1} / {Math.max(1, result?.totalPages || 0)}
              </span>

              <button
                disabled={page + 1 >= (result?.totalPages || 0)}
                onClick={() => setPage((value) => value + 1)}
                className="rounded-lg border bg-white px-4 py-2 disabled:opacity-40"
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
