import { useEffect, useState } from "react";

import { getRecentAdminActivity } from "../../api/adminApi";
import { getApiError } from "../../utils/authUtils";

import HistoryList from "../../components/common/HistoryList";

export default function AdminActivityPage() {
  const [activities, setActivities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [reload, setReload] = useState(0);

  useEffect(() => {
    let active = true;

    setLoading(true);
    setError("");

    getRecentAdminActivity(10)
      .then((data) => {
        if (active) setActivities(data);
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
  }, [reload]);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-3xl font-bold">Activity History</h1>

        <button
          disabled={loading}
          onClick={() => setReload((value) => value + 1)}
          className="rounded-lg border bg-white px-5 py-2"
        >
          Refresh
        </button>
      </div>

      <section className="rounded-xl border bg-white p-6">
        {loading ? (
          <p>Loading activity history...</p>
        ) : error ? (
          <p role="alert" className="text-red-600">
            {error}
          </p>
        ) : (
          <HistoryList activities={activities} />
        )}
      </section>
    </div>
  );
}
