const colors = {
  PENDING: "bg-amber-100 text-amber-700",
  ASSIGNED: "bg-blue-100 text-blue-700",
  IN_PROGRESS: "bg-purple-100 text-purple-700",
  RESOLVED: "bg-green-100 text-green-700",
  CLOSED: "bg-slate-200 text-slate-700",
  REOPENED: "bg-orange-100 text-orange-700",

  CRITICAL: "bg-red-100 text-red-700",
  HIGH: "bg-orange-100 text-orange-700",
  MEDIUM: "bg-yellow-100 text-yellow-700",
  LOW: "bg-green-100 text-green-700",
  MANUAL_REVIEW: "bg-slate-200 text-slate-700",
};

export default function TicketBadge({ value }) {
  return (
    <span
      className={`inline-block whitespace-nowrap rounded-md px-2.5 py-1 text-xs font-medium ${
        colors[value] || "bg-slate-100 text-slate-600"
      }`}
    >
      {value ? String(value).replaceAll("_", " ") : "Not available"}
    </span>
  );
}
