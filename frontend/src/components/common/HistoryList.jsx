export default function HistoryList({ activities = [] }) {
  if (!activities.length) {
    return (
      <p className="py-6 text-sm text-slate-500">
        No activity history available.
      </p>
    );
  }

  return (
    <div className="space-y-6">
      {activities.map((activity) => (
        <div key={activity.id} className="border-l-2 border-blue-300 pl-5">
          <div className="flex flex-wrap justify-between gap-2">
            <h3 className="font-semibold">
              {activity.action?.replaceAll("_", " ")}
            </h3>

            <span className="text-xs text-slate-500">
              {activity.createdAt
                ? new Date(activity.createdAt).toLocaleString()
                : "—"}
            </span>
          </div>

          <p className="mt-1 text-sm text-slate-500">
            {activity.ticketNumber}
            {" · "}
            {activity.performedByName || "System"}
          </p>

          {activity.fieldName && (
            <p className="mt-3 text-sm font-medium">
              Field: {activity.fieldName}
            </p>
          )}

          {(activity.oldValue != null || activity.newValue != null) && (
            <div className="mt-3 grid gap-3 md:grid-cols-2">
              <div className="rounded-lg bg-red-50 p-3">
                <p className="mb-2 text-xs font-semibold text-red-600">
                  Previous Value
                </p>

                <p className="whitespace-pre-wrap break-words text-sm text-slate-700">
                  {activity.oldValue ?? "—"}
                </p>
              </div>

              <div className="rounded-lg bg-green-50 p-3">
                <p className="mb-2 text-xs font-semibold text-green-700">
                  Updated Value
                </p>

                <p className="whitespace-pre-wrap break-words text-sm text-slate-700">
                  {activity.newValue ?? "—"}
                </p>
              </div>
            </div>
          )}

          {activity.remarks && (
            <p className="mt-3 whitespace-pre-wrap text-sm text-slate-600">
              {activity.remarks}
            </p>
          )}
        </div>
      ))}
    </div>
  );
}
``;
