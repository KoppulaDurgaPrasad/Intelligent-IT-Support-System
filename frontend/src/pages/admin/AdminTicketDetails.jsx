import { useEffect, useState } from "react";
import { Link, useParams, useNavigate } from "react-router";

import {
  getAdminTicket,
  getActiveCategories,
  getSupportDepartments,
  getAssignableAdmins,
  archiveTicket,
} from "../../api/adminApi";

import { getApiError } from "../../utils/authUtils";

import TicketBadge from "../../components/common/TicketBadge";
import TicketActions from "./TicketActions";
import AdminTicketHistory from "../../components/common/AdminTicketHistory";

export default function AdminTicketDetails() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [ticket, setTicket] = useState(null);
  const [categories, setCategories] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [admins, setAdmins] = useState([]);

  const [loading, setLoading] = useState(true);
  const [archiving, setArchiving] = useState(false);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [revision, setRevision] = useState(0);

  useEffect(() => {
    let active = true;

    setLoading(true);
    setError("");
    setSuccess("");

    Promise.all([
      getAdminTicket(id),
      getActiveCategories(),
      getSupportDepartments(),
      getAssignableAdmins(),
    ])
      .then(([ticketData, categoryData, departmentData, adminData]) => {
        if (!active) return;

        setTicket(ticketData);
        setCategories(categoryData);
        setDepartments(departmentData);
        setAdmins(adminData);
      })
      .catch((error) => {
        if (active) setError(getApiError(error));
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [id]);

  function handleUpdated(updatedTicket, message) {
    setTicket(updatedTicket);
    setSuccess(message);
    setError("");
    setRevision((value) => value + 1);
  }

  async function handleArchive() {
    if (!window.confirm("Archive this ticket?")) {
      return;
    }

    setArchiving(true);
    setError("");

    try {
      await archiveTicket(id);
      navigate("/admin/tickets", { replace: true });
    } catch (error) {
      setError(getApiError(error));
    } finally {
      setArchiving(false);
    }
  }

  if (loading) {
    return <p>Loading ticket details...</p>;
  }

  if (!ticket) {
    return <p className="text-red-600">{error}</p>;
  }

  const comparisons = [
    ["Category", ticket.predictedCategoryName, ticket.category?.name],
    ["Department", ticket.predictedDepartment, ticket.department?.name],
    ["Urgency", ticket.predictedUrgency, ticket.urgency],
    ["Impact", ticket.predictedImpact, ticket.impact],
    ["Priority", ticket.predictedPriority, ticket.priority],
    ["Ticket Type", ticket.predictedTicketType, ticket.ticketType],
  ];

  return (
    <div className="space-y-6">
      <Link to="/admin/tickets" className="text-blue-600">
        ← Back to tickets
      </Link>

      <header className="flex flex-wrap justify-between gap-4">
        <div>
          <p className="text-sm text-slate-500">{ticket.ticketNumber}</p>

          <h1 className="mt-2 text-3xl font-bold">{ticket.title}</h1>
        </div>

        <div className="flex items-center gap-3">
          <TicketBadge value={ticket.status} />
          <TicketBadge value={ticket.priority} />
        </div>
      </header>

      {success && (
        <div className="rounded-lg bg-green-50 p-4 text-green-700">
          {success}
        </div>
      )}

      {error && (
        <div role="alert" className="rounded-lg bg-red-50 p-4 text-red-700">
          {error}
        </div>
      )}

      <section className="rounded-xl border bg-white p-6">
        <h2 className="mb-5 text-lg font-semibold">Ticket Information</h2>

        <div className="mb-5 grid gap-4 md:grid-cols-3">
          <div>
            <p className="text-sm text-slate-500">Employee</p>

            {ticket.userName}
          </div>

          <div>
            <p className="text-sm text-slate-500">Employee ID</p>

            {ticket.employeeId}
          </div>

          <div>
            <p className="text-sm text-slate-500">Assigned administrator</p>

            {ticket.assignedAdminName || "Unassigned"}
          </div>
        </div>

        <h3 className="mb-2 font-medium">Description</h3>

        <p className="whitespace-pre-wrap text-slate-700">
          {ticket.description}
        </p>
      </section>

      <section className="overflow-x-auto rounded-xl border bg-white p-6">
        <h2 className="mb-5 text-xl font-semibold">ML Prediction Comparison</h2>

        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50">
            <tr>
              <th className="p-3">Field</th>
              <th className="p-3">Original ML Prediction</th>
              <th className="p-3">Current Classification</th>
            </tr>
          </thead>

          <tbody>
            {comparisons.map(([label, predicted, current]) => (
              <tr key={label} className="border-t">
                <td className="p-3 font-medium">{label}</td>

                <td className="p-3 text-slate-600">
                  {predicted || "Not available"}
                </td>

                <td
                  className={`p-3 ${
                    predicted && current && predicted !== current
                      ? "font-semibold text-blue-700"
                      : ""
                  }`}
                >
                  {current || "Not available"}
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        <div className="mt-5 flex flex-wrap gap-3">
          <span className="rounded-md bg-blue-50 px-3 py-2 text-sm text-blue-700">
            ML Processed: {ticket.mlProcessed ? "Yes" : "No"}
          </span>

          <span className="rounded-md bg-amber-50 px-3 py-2 text-sm text-amber-700">
            Requires Review: {ticket.requiresReview ? "Yes" : "No"}
          </span>

          <span className="rounded-md bg-green-50 px-3 py-2 text-sm text-green-700">
            Manual Override: {ticket.manuallyOverridden ? "Yes" : "No"}
          </span>
        </div>
      </section>

      {ticket.reviewRemarks && (
        <section className="rounded-xl border bg-white p-6">
          <h2 className="mb-3 font-semibold">Review Remarks</h2>

          <p className="whitespace-pre-wrap">{ticket.reviewRemarks}</p>
        </section>
      )}

      {!ticket.archived && (
        <TicketActions
          key={`${ticket.id}-${revision}`}
          ticket={ticket}
          categories={categories}
          departments={departments}
          admins={admins}
          onUpdated={handleUpdated}
        />
      )}

      {ticket.resolutionNotes && (
        <section className="rounded-xl border bg-white p-6">
          <h2 className="mb-3 font-semibold">Resolution Notes</h2>

          <p className="whitespace-pre-wrap">{ticket.resolutionNotes}</p>
        </section>
      )}

      <AdminTicketHistory
        key={ticket.id}
        ticketId={ticket.id}
        revision={revision}
      />

      {!ticket.archived && (
        <button
          onClick={handleArchive}
          disabled={archiving}
          className="rounded-lg bg-red-600 px-5 py-3 text-white disabled:opacity-50"
        >
          {archiving ? "Archiving..." : "Archive Ticket"}
        </button>
      )}
    </div>
  );
}
