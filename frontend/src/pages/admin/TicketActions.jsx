import { useState } from "react";

import FormField from "../../components/common/FormField";
import TicketBadge from "../../components/common/TicketBadge";

import {
  reviewTicket,
  assignTicket,
  updateTicketStatus,
} from "../../api/adminApi";

import {
  URGENCY_OPTIONS,
  IMPACT_OPTIONS,
  calculateSeverity,
} from "../../utils/severityUtils";

import { getApiError } from "../../utils/authUtils";

const buttonStyle =
  "rounded-lg bg-blue-600 px-5 py-3 text-white disabled:opacity-50";

const sectionStyle =
  "space-y-5 rounded-xl border border-slate-200 bg-white p-6";

const textareaStyle = "w-full rounded-lg border border-slate-300 p-3";

const transitions = {
  PENDING: [],
  ASSIGNED: ["IN_PROGRESS"],
  IN_PROGRESS: ["RESOLVED"],
  RESOLVED: ["CLOSED", "REOPENED"],
  CLOSED: ["REOPENED"],
  REOPENED: ["IN_PROGRESS"],
};

export default function TicketActions({
  ticket,
  categories,
  departments,
  admins,
  onUpdated,
}) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  const [review, setReview] = useState({
    categoryId: String(ticket.category?.id ?? ""),
    urgencyId: String(ticket.urgencyId ?? ""),
    impactId: String(ticket.impactId ?? ""),
    reviewRemarks: "",
  });

  const [assignment, setAssignment] = useState({
    departmentId: String(ticket.department?.id ?? ""),
    adminId: String(ticket.assignedAdminId ?? ""),
    remarks: "",
  });

  const [statusForm, setStatusForm] = useState({
    status: "",
    remarks: "",
    resolutionNotes: "",
  });

  const severity = calculateSeverity(review.urgencyId, review.impactId);

  const selectedCategory = categories.find(
    (item) => String(item.id) === review.categoryId,
  );

  const completed = ["RESOLVED", "CLOSED"].includes(ticket.status);

  const canAssign =
    !ticket.requiresReview &&
    ["PENDING", "ASSIGNED", "IN_PROGRESS", "REOPENED"].includes(ticket.status);

  const statusOptions = (transitions[ticket.status] || []).filter((status) => {
    if (status === "IN_PROGRESS") {
      return Boolean(ticket.assignedAdminId) && !ticket.requiresReview;
    }

    if (status === "RESOLVED") {
      return !ticket.requiresReview;
    }

    return true;
  });

  async function execute(action, successMessage) {
    setBusy(true);
    setError("");

    try {
      const updated = await action();

      onUpdated(updated, successMessage);
    } catch (error) {
      setError(getApiError(error));
    } finally {
      setBusy(false);
    }
  }

  function submitReview(e) {
    e.preventDefault();

    if (!severity?.valid || !selectedCategory) {
      setError("Select a valid category and severity combination.");
      return;
    }

    if (!review.reviewRemarks.trim()) {
      setError("Review remarks are required.");
      return;
    }

    execute(
      () =>
        reviewTicket(ticket.id, {
          categoryId: Number(review.categoryId),
          urgencyId: Number(review.urgencyId),
          impactId: Number(review.impactId),
          priority: severity.priority,
          ticketType: severity.ticketType,
          reviewRemarks: review.reviewRemarks.trim(),
        }),
      "Ticket classification reviewed successfully.",
    );
  }

  function submitAssignment(e) {
    e.preventDefault();

    execute(
      () =>
        assignTicket(ticket.id, {
          departmentId: Number(assignment.departmentId),
          adminId: Number(assignment.adminId),
          remarks: assignment.remarks.trim(),
        }),
      "Ticket assigned successfully.",
    );
  }

  function submitStatus(e) {
    e.preventDefault();

    if (
      statusForm.status === "RESOLVED" &&
      !statusForm.resolutionNotes.trim()
    ) {
      setError("Resolution notes are required.");
      return;
    }

    execute(
      () =>
        updateTicketStatus(ticket.id, {
          status: statusForm.status,
          remarks: statusForm.remarks.trim(),
          resolutionNotes:
            statusForm.status === "RESOLVED"
              ? statusForm.resolutionNotes.trim()
              : null,
        }),
      "Ticket status updated successfully.",
    );
  }

  return (
    <div className="space-y-6">
      {error && (
        <div role="alert" className="rounded-lg bg-red-50 p-4 text-red-700">
          {error}
        </div>
      )}

      {!completed && (
        <form onSubmit={submitReview} className={sectionStyle}>
          <h2 className="text-xl font-semibold">Review Classification</h2>

          <div className="grid gap-5 md:grid-cols-2">
            <FormField
              label="Category"
              name="categoryId"
              value={review.categoryId}
              onChange={(e) =>
                setReview({
                  ...review,
                  categoryId: e.target.value,
                })
              }
              required
            >
              <option value="">Select category</option>

              {categories.map((category) => (
                <option key={category.id} value={category.id}>
                  {category.name}
                </option>
              ))}
            </FormField>

            <div>
              <p className="text-sm text-slate-500">Recommended department</p>

              <p className="mt-3 font-medium">
                {selectedCategory?.department?.name || "Select a category"}
              </p>
            </div>

            <FormField
              label="Urgency"
              value={review.urgencyId}
              onChange={(e) =>
                setReview({
                  ...review,
                  urgencyId: e.target.value,
                })
              }
              required
            >
              <option value="">Select urgency</option>

              {URGENCY_OPTIONS.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.name}
                </option>
              ))}
            </FormField>

            <FormField
              label="Impact"
              value={review.impactId}
              onChange={(e) =>
                setReview({
                  ...review,
                  impactId: e.target.value,
                })
              }
              required
            >
              <option value="">Select impact</option>

              {IMPACT_OPTIONS.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.name}
                </option>
              ))}
            </FormField>
          </div>

          {severity && (
            <div className="grid gap-4 rounded-lg bg-slate-50 p-4 sm:grid-cols-2">
              <div>
                <p className="mb-2 text-sm text-slate-500">
                  Calculated Priority
                </p>

                <TicketBadge value={severity.priority} />
              </div>

              <div>
                <p className="mb-2 text-sm text-slate-500">Ticket Type</p>

                {severity.ticketType.replaceAll("_", " ")}
              </div>
            </div>
          )}

          {severity && !severity.valid && (
            <p className="text-sm text-red-600">
              Select a consistent urgency and impact combination.
            </p>
          )}

          <label className="block">
            <p className="mb-2 text-sm font-medium">Review remarks *</p>

            <textarea
              value={review.reviewRemarks}
              onChange={(e) =>
                setReview({
                  ...review,
                  reviewRemarks: e.target.value,
                })
              }
              maxLength={5000}
              rows={4}
              required
              className={textareaStyle}
              placeholder="Explain why the classification is correct or needs modification."
            />
          </label>

          <button disabled={busy || !severity?.valid} className={buttonStyle}>
            Save Classification Review
          </button>
        </form>
      )}

      <form onSubmit={submitAssignment} className={sectionStyle}>
        <h2 className="text-xl font-semibold">Assign Ticket</h2>

        {ticket.requiresReview && (
          <div className="rounded-lg bg-amber-50 p-4 text-amber-700">
            Review the ticket classification before assignment.
          </div>
        )}

        <div className="grid gap-5 md:grid-cols-2">
          <FormField
            label="Support department"
            value={assignment.departmentId}
            onChange={(e) =>
              setAssignment({
                ...assignment,
                departmentId: e.target.value,
              })
            }
            disabled={!canAssign}
            required
          >
            <option value="">Select department</option>

            {departments.map((department) => (
              <option key={department.id} value={department.id}>
                {department.name}
              </option>
            ))}
          </FormField>

          <FormField
            label="Administrator"
            value={assignment.adminId}
            onChange={(e) =>
              setAssignment({
                ...assignment,
                adminId: e.target.value,
              })
            }
            disabled={!canAssign}
            required
          >
            <option value="">Select administrator</option>

            {admins.map((admin) => (
              <option key={admin.id} value={admin.id}>
                {admin.fullName}
              </option>
            ))}
          </FormField>
        </div>

        <FormField
          label="Assignment remarks"
          value={assignment.remarks}
          onChange={(e) =>
            setAssignment({
              ...assignment,
              remarks: e.target.value,
            })
          }
          disabled={!canAssign}
          required
        />

        <button disabled={busy || !canAssign} className={buttonStyle}>
          {ticket.assignedAdminId ? "Reassign Ticket" : "Assign Ticket"}
        </button>
      </form>

      <form onSubmit={submitStatus} className={sectionStyle}>
        <h2 className="text-xl font-semibold">Update Ticket Status</h2>

        <div className="flex items-center gap-3">
          <span className="text-sm text-slate-500">Current status:</span>

          <TicketBadge value={ticket.status} />
        </div>

        {!statusOptions.length && (
          <p className="text-sm text-slate-500">
            No status changes are currently available.
          </p>
        )}

        <FormField
          label="New status"
          value={statusForm.status}
          onChange={(e) =>
            setStatusForm({
              ...statusForm,
              status: e.target.value,
            })
          }
          disabled={!statusOptions.length}
          required
        >
          <option value="">Select status</option>

          {statusOptions.map((status) => (
            <option key={status} value={status}>
              {status.replaceAll("_", " ")}
            </option>
          ))}
        </FormField>

        <FormField
          label="Status remarks"
          value={statusForm.remarks}
          onChange={(e) =>
            setStatusForm({
              ...statusForm,
              remarks: e.target.value,
            })
          }
          required
        />

        {statusForm.status === "RESOLVED" && (
          <label className="block">
            <p className="mb-2 text-sm font-medium">Resolution notes *</p>

            <textarea
              rows={5}
              value={statusForm.resolutionNotes}
              onChange={(e) =>
                setStatusForm({
                  ...statusForm,
                  resolutionNotes: e.target.value,
                })
              }
              required
              className={textareaStyle}
              placeholder="Describe how the issue was resolved."
            />
          </label>
        )}

        <button disabled={busy || !statusForm.status} className={buttonStyle}>
          Update Status
        </button>
      </form>
    </div>
  );
}
