import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router";

import { Pencil, Trash2, ArrowLeft } from "lucide-react";

import {
  getTicketById,
  getTicketHistory,
  deleteTicket,
} from "../../api/ticketApi";

import { getApiError } from "../../utils/authUtils";

import TicketBadge from "../../components/common/TicketBadge";

function Detail({ label, children }) {
  return (
    <div>
      <p className="mb-1 text-sm text-slate-500">{label}</p>

      <div className="font-medium text-slate-800">
        {children || "Not assigned"}
      </div>
    </div>
  );
}

function formatDate(value) {
  return value ? new Date(value).toLocaleString() : "Not available";
}

export default function TicketDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [ticket, setTicket] = useState(null);
  const [history, setHistory] = useState(null);

  const [historyPage, setHistoryPage] = useState(0);
  const [historyError, setHistoryError] = useState("");
  const [error, setError] = useState("");

  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    let active = true;

    setTicket(null);
    setError("");
    setHistoryPage(0);

    getTicketById(id)
      .then((data) => {
        if (active) setTicket(data);
      })
      .catch((error) => {
        if (active) setError(getApiError(error));
      });

    return () => {
      active = false;
    };
  }, [id]);

  useEffect(() => {
    let active = true;

    setHistory(null);
    setHistoryError("");

    getTicketHistory(id, historyPage, 10)
      .then((data) => {
        if (active) setHistory(data);
      })
      .catch((error) => {
        if (active) setHistoryError(getApiError(error));
      });

    return () => {
      active = false;
    };
  }, [id, historyPage]);

  async function handleDelete() {
    const confirmed = window.confirm(
      "Are you sure you want to delete this ticket?",
    );

    if (!confirmed) return;

    setDeleting(true);
    setError("");

    try {
      await deleteTicket(id);

      navigate("/user/tickets", {
        replace: true,
      });
    } catch (error) {
      setError(getApiError(error));
    } finally {
      setDeleting(false);
    }
  }

  if (!ticket) {
    return error ? (
      <div role="alert" className="text-red-700">
        {error}
      </div>
    ) : (
      <p>Loading ticket details...</p>
    );
  }

  const canModify =
    ticket.status === "PENDING" && !ticket.assignedAdminId && !ticket.archived;

  return (
    <div className="space-y-6">
      <Link
        to="/user/tickets"
        className="flex items-center gap-2 text-blue-600"
      >
        <ArrowLeft size={18} />
        Back to tickets
      </Link>

      <div className="flex flex-wrap justify-between gap-4">
        <div>
          <p className="text-sm text-slate-500">{ticket.ticketNumber}</p>

          <h1 className="mt-2 text-3xl font-bold">{ticket.title}</h1>
        </div>

        <div className="flex items-center gap-3">
          <TicketBadge value={ticket.status} />
          <TicketBadge value={ticket.priority} />
        </div>
      </div>

      <section className="rounded-xl border border-slate-200 bg-white p-6">
        <h2 className="mb-4 text-lg font-semibold">Description</h2>

        <p className="whitespace-pre-wrap text-slate-700">
          {ticket.description}
        </p>

        {ticket.attachmentUrl && (
          <div className="mt-5 break-all text-sm text-slate-600">
            Attachment URL: {ticket.attachmentUrl}
          </div>
        )}
      </section>

      <section className="rounded-xl border border-slate-200 bg-white p-6">
        <h2 className="mb-5 text-lg font-semibold">
          Classification and Assignment
        </h2>

        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          <Detail label="Category">{ticket.category?.name}</Detail>

          <Detail label="Department">{ticket.department?.name}</Detail>

          <Detail label="Ticket type">{ticket.ticketType}</Detail>

          <Detail label="Urgency">{ticket.urgency}</Detail>

          <Detail label="Impact">{ticket.impact}</Detail>

          <Detail label="Priority">
            <TicketBadge value={ticket.priority} />
          </Detail>

          <Detail label="Assigned administrator">
            {ticket.assignedAdminName}
          </Detail>

          <Detail label="Created at">{formatDate(ticket.createdAt)}</Detail>

          <Detail label="Updated at">{formatDate(ticket.updatedAt)}</Detail>
        </div>

        <div className="mt-6 flex flex-wrap gap-3">
          <span className="rounded-md bg-blue-50 px-3 py-2 text-sm text-blue-700">
            {ticket.mlProcessed
              ? "ML classification completed"
              : "ML classification not completed"}
          </span>

          {ticket.requiresReview && (
            <span className="rounded-md bg-amber-50 px-3 py-2 text-sm text-amber-700">
              Awaiting administrator review
            </span>
          )}
        </div>
      </section>

      {ticket.resolutionNotes && (
        <section className="rounded-xl border bg-white p-6">
          <h2 className="mb-3 text-lg font-semibold">Resolution Notes</h2>

          <p className="whitespace-pre-wrap text-slate-700">
            {ticket.resolutionNotes}
          </p>
        </section>
      )}

      <section className="rounded-xl border border-slate-200 bg-white p-6">
        <h2 className="mb-6 text-lg font-semibold">Ticket History</h2>

        {historyError ? (
          <p className="text-red-600">{historyError}</p>
        ) : history === null ? (
          <p>Loading history...</p>
        ) : (
          <>
            {!history.content?.length && (
              <p className="text-sm text-slate-500">No history available.</p>
            )}

            <div className="space-y-5">
              {history.content?.map((item) => (
                <div key={item.id} className="border-l-2 border-blue-300 pl-4">
                  <p className="font-semibold">
                    {item.action?.replaceAll("_", " ")}
                  </p>

                  <p className="mt-1 text-sm text-slate-600">
                    {item.performedByName || "System"}
                  </p>

                  <p className="mt-1 text-xs text-slate-500">
                    {formatDate(item.createdAt)}
                  </p>
                </div>
              ))}
            </div>

            <div className="mt-6 flex gap-3">
              <button
                disabled={historyPage === 0}
                onClick={() => setHistoryPage((page) => page - 1)}
                className="rounded-lg border px-4 py-2 disabled:opacity-40"
              >
                Previous
              </button>

              <button
                disabled={historyPage + 1 >= (history.totalPages || 0)}
                onClick={() => setHistoryPage((page) => page + 1)}
                className="rounded-lg border px-4 py-2 disabled:opacity-40"
              >
                Next
              </button>
            </div>
          </>
        )}
      </section>

      {error && (
        <div role="alert" className="rounded-lg bg-red-50 p-4 text-red-700">
          {error}
        </div>
      )}

      {canModify && (
        <div className="flex flex-wrap gap-3">
          <Link
            to={`/user/tickets/${id}/edit`}
            className="flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-white"
          >
            <Pencil size={17} />
            Edit Ticket
          </Link>

          <button
            onClick={handleDelete}
            disabled={deleting}
            className="flex items-center gap-2 rounded-lg bg-red-600 px-5 py-3 text-white disabled:opacity-50"
          >
            <Trash2 size={17} />

            {deleting ? "Deleting..." : "Delete Ticket"}
          </button>
        </div>
      )}
    </div>
  );
}
