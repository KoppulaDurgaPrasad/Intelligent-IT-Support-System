import { Link } from "react-router";
import TicketBadge from "./TicketBadge";

export default function TicketTable({ tickets = [] }) {
  if (tickets.length === 0) {
    return (
      <div className="rounded-lg bg-white p-10 text-center text-slate-500">
        No tickets found.
      </div>
    );
  }

  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
      <table className="w-full text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            <th className="p-4">Ticket Number</th>
            <th className="p-4">Title</th>
            <th className="p-4">Category</th>
            <th className="p-4">Priority</th>
            <th className="p-4">Status</th>
            <th className="p-4">Action</th>
          </tr>
        </thead>

        <tbody>
          {tickets.map((ticket) => (
            <tr key={ticket.id} className="border-t border-slate-100">
              <td className="whitespace-nowrap p-4">{ticket.ticketNumber}</td>

              <td className="p-4 font-medium">{ticket.title}</td>

              <td className="p-4">
                {ticket.category?.name || "Pending review"}
              </td>

              <td className="p-4">
                <TicketBadge value={ticket.priority} />
              </td>

              <td className="p-4">
                <TicketBadge value={ticket.status} />
              </td>

              <td className="p-4">
                <Link
                  to={`/user/tickets/${ticket.id}`}
                  className="font-medium text-blue-600 hover:underline"
                >
                  View
                </Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
