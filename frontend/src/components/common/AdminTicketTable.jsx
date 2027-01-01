import { Link } from "react-router";
import TicketBadge from "./TicketBadge";

export default function AdminTicketTable({ tickets = [] }) {
  if (!tickets.length) {
    return (
      <p className="rounded-xl bg-white p-8 text-center text-slate-500">
        No tickets found.
      </p>
    );
  }

  return (
    <div className="overflow-x-auto rounded-xl border bg-white">
      <table className="w-full text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            {[
              "Ticket",
              "Employee",
              "Department",
              "Priority",
              "Status",
              "Review",
              "Action",
            ].map((heading) => (
              <th key={heading} className="p-4">
                {heading}
              </th>
            ))}
          </tr>
        </thead>

        <tbody>
          {tickets.map((ticket) => (
            <tr key={ticket.id} className="border-t border-slate-100">
              <td className="p-4">
                <p className="font-medium">{ticket.title}</p>

                <p className="text-xs text-slate-500">{ticket.ticketNumber}</p>
              </td>

              <td className="p-4">{ticket.userName}</td>

              <td className="p-4">{ticket.department?.name || "Unassigned"}</td>

              <td className="p-4">
                <TicketBadge value={ticket.priority} />
              </td>

              <td className="p-4">
                <TicketBadge value={ticket.status} />
              </td>

              <td className="p-4">
                {ticket.requiresReview ? "Required" : "Reviewed"}
              </td>

              <td className="p-4">
                {ticket.archived ? (
                  <span className="text-slate-500">Archived</span>
                ) : (
                  <Link
                    to={`/admin/tickets/${ticket.id}`}
                    className="font-medium text-blue-600"
                  >
                    Manage
                  </Link>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
