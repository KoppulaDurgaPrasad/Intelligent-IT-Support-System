import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router";

import FormField from "../../components/common/FormField";

import { createTicket, updateTicket, getTicketById } from "../../api/ticketApi";

import { getApiError } from "../../utils/authUtils";

const emptyForm = {
  title: "",
  description: "",
  attachmentUrl: "",
};

export default function TicketFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();

  const editing = Boolean(id);

  const [form, setForm] = useState(emptyForm);
  const [loading, setLoading] = useState(editing);
  const [submitting, setSubmitting] = useState(false);
  const [editable, setEditable] = useState(!editing);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    setError("");

    if (!id) {
      setForm(emptyForm);
      setLoading(false);
      setEditable(true);
      return;
    }

    setLoading(true);
    setEditable(false);

    getTicketById(id)
      .then((ticket) => {
        if (!active) return;

        setForm({
          title: ticket.title,
          description: ticket.description,
          attachmentUrl: ticket.attachmentUrl || "",
        });

        setEditable(
          ticket.status === "PENDING" &&
            !ticket.assignedAdminId &&
            !ticket.archived,
        );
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

  function handleChange(e) {
    setForm((previous) => ({
      ...previous,
      [e.target.name]: e.target.value,
    }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");

    if (!editable) return;

    if (!form.title.trim() || !form.description.trim()) {
      setError("Title and description are required.");
      return;
    }

    setSubmitting(true);

    const request = {
      title: form.title.trim(),
      description: form.description.trim(),
      attachmentUrl: form.attachmentUrl.trim() || null,
    };

    try {
      const ticket = editing
        ? await updateTicket(id, request)
        : await createTicket(request);

      navigate(`/user/tickets/${ticket.id}`, {
        replace: true,
      });
    } catch (error) {
      setError(getApiError(error, "Unable to save ticket."));
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return <p>Loading ticket...</p>;
  }

  return (
    <div className="mx-auto max-w-4xl">
      <h1 className="mb-2 text-3xl font-bold">
        {editing ? "Update Ticket" : "Create Ticket"}
      </h1>

      <p className="mb-7 text-slate-500">
        Describe the IT issue you are experiencing.
      </p>

      <form
        onSubmit={handleSubmit}
        className="space-y-6 rounded-xl border border-slate-200 bg-white p-7"
      >
        <FormField
          label="Ticket title"
          name="title"
          value={form.title}
          onChange={handleChange}
          maxLength={300}
          placeholder="Unable to access company network"
          disabled={!editable || submitting}
          required
        />

        <label className="block">
          <span className="text-sm font-medium">Description *</span>

          <textarea
            name="description"
            rows={7}
            value={form.description}
            onChange={handleChange}
            disabled={!editable || submitting}
            placeholder="Describe the issue, affected systems and any error messages..."
            className="mt-2 w-full resize-y rounded-lg border border-slate-300 p-4 outline-none focus:border-blue-600"
            required
          />
        </label>

        <FormField
          label="Attachment URL (optional)"
          name="attachmentUrl"
          type="url"
          maxLength={500}
          value={form.attachmentUrl}
          onChange={handleChange}
          disabled={!editable || submitting}
        />

        {!editable && (
          <div className="rounded-lg bg-amber-50 p-4 text-amber-700">
            Only pending, unassigned tickets can be edited.
          </div>
        )}

        {error && (
          <div role="alert" className="rounded-lg bg-red-50 p-4 text-red-700">
            {error}
          </div>
        )}

        <div className="flex flex-wrap justify-end gap-3">
          <Link to="/user/tickets" className="rounded-lg border px-5 py-3">
            Cancel
          </Link>

          <button
            type="submit"
            disabled={submitting || !editable}
            className="rounded-lg bg-blue-600 px-6 py-3 font-medium text-white disabled:opacity-50"
          >
            {submitting
              ? "Processing ticket..."
              : editing
                ? "Update Ticket"
                : "Submit Ticket"}
          </button>
        </div>
      </form>
    </div>
  );
}
