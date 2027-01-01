import { useEffect, useState } from "react";

import { getAdminTicketHistory } from "../../api/adminApi";
import { getApiError } from "../../utils/authUtils";

import HistoryList from "./HistoryList";

export default function AdminTicketHistory({ ticketId, revision }) {
  const [result, setResult] = useState(null);
  const [page, setPage] = useState(0);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    setResult(null);
    setError("");

    getAdminTicketHistory(ticketId, page, 10)
      .then((data) => {
        if (active) setResult(data);
      })
      .catch((error) => {
        if (active) setError(getApiError(error));
      });

    return () => {
      active = false;
    };
  }, [ticketId, revision, page]);

  return (
    <section className="space-y-5 rounded-xl border bg-white p-6">
      <h2 className="text-xl font-semibold">Ticket Audit History</h2>

      {error ? (
        <p className="text-red-600">{error}</p>
      ) : !result ? (
        <p>Loading history...</p>
      ) : (
        <>
          <HistoryList activities={result.content || []} />

          <div className="flex gap-3">
            <button
              disabled={page === 0}
              onClick={() => setPage(page - 1)}
              className="rounded-lg border px-4 py-2 disabled:opacity-40"
            >
              Previous
            </button>

            <button
              disabled={page + 1 >= (result.totalPages || 0)}
              onClick={() => setPage(page + 1)}
              className="rounded-lg border px-4 py-2 disabled:opacity-40"
            >
              Next
            </button>
          </div>
        </>
      )}
    </section>
  );
}
