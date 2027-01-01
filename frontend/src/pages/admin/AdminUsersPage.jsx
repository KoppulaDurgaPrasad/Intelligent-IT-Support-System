import { useEffect, useState } from "react";

import {
  getAdminUsers,
  getAdminUser,
  updateUserStatus,
} from "../../api/adminApi";

import { getApiError } from "../../utils/authUtils";

function Detail({ label, value }) {
  return (
    <div>
      <p className="text-sm text-slate-500">{label}</p>

      <p className="mt-1 break-words font-medium">{value ?? "Not provided"}</p>
    </div>
  );
}

export default function AdminUsersPage() {
  const [result, setResult] = useState(null);
  const [page, setPage] = useState(0);

  const [activeFilter, setActiveFilter] = useState("");

  const [selectedUser, setSelectedUser] = useState(null);

  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [reload, setReload] = useState(0);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    let active = true;

    setLoading(true);
    setError("");

    getAdminUsers({
      page,
      size: 10,
      active: activeFilter,
    })
      .then((data) => {
        if (active) setResult(data);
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
  }, [page, activeFilter, reload]);

  async function handleView(id) {
    setBusy(true);
    setError("");

    try {
      const employee = await getAdminUser(id);

      setSelectedUser(employee);
    } catch (error) {
      setError(getApiError(error));
    } finally {
      setBusy(false);
    }
  }

  async function handleStatus(employee) {
    const nextStatus = !employee.active;

    const confirmed = window.confirm(
      `${nextStatus ? "Activate" : "Deactivate"} account for ${employee.fullName}?`,
    );

    if (!confirmed) return;

    setBusy(true);
    setError("");
    setSuccess("");

    try {
      await updateUserStatus(employee.id, nextStatus);

      setSuccess(
        nextStatus
          ? "Employee account activated."
          : "Employee account deactivated.",
      );

      if (selectedUser?.id === employee.id) {
        setSelectedUser((previous) => ({
          ...previous,
          active: nextStatus,
        }));
      }

      setPage(0);
      setReload((value) => value + 1);
    } catch (error) {
      setError(getApiError(error));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold">Employee Management</h1>

          <p className="mt-2 text-slate-500">
            View employee profiles and manage account access.
          </p>
        </div>

        <select
          value={activeFilter}
          onChange={(e) => {
            setActiveFilter(e.target.value);
            setPage(0);
          }}
          aria-label="Account status filter"
          className="rounded-lg border bg-white px-4 py-2"
        >
          <option value="">All Employees</option>
          <option value="true">Active Employees</option>
          <option value="false">Inactive Employees</option>
        </select>
      </div>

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

      {loading ? (
        <p>Loading employees...</p>
      ) : (
        <>
          <div className="overflow-x-auto rounded-xl border bg-white">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50">
                <tr>
                  {[
                    "Employee ID",
                    "Name",
                    "Email",
                    "Department",
                    "Status",
                    "Actions",
                  ].map((column) => (
                    <th key={column} className="p-4">
                      {column}
                    </th>
                  ))}
                </tr>
              </thead>

              <tbody>
                {result?.content?.map((employee) => (
                  <tr key={employee.id} className="border-t border-slate-100">
                    <td className="p-4">{employee.employeeId}</td>

                    <td className="p-4 font-medium">{employee.fullName}</td>

                    <td className="p-4">{employee.email}</td>

                    <td className="p-4">{employee.department?.name || "—"}</td>

                    <td className="p-4">
                      <span
                        className={`rounded-md px-3 py-1 text-xs ${
                          employee.active
                            ? "bg-green-100 text-green-700"
                            : "bg-red-100 text-red-700"
                        }`}
                      >
                        {employee.active ? "Active" : "Inactive"}
                      </span>
                    </td>

                    <td className="p-4">
                      <div className="flex flex-wrap gap-3">
                        <button
                          disabled={busy}
                          onClick={() => handleView(employee.id)}
                          className="font-medium text-blue-600 disabled:opacity-50"
                        >
                          View
                        </button>

                        <button
                          disabled={busy}
                          onClick={() => handleStatus(employee)}
                          className={`font-medium disabled:opacity-50 ${
                            employee.active ? "text-red-600" : "text-green-600"
                          }`}
                        >
                          {employee.active ? "Deactivate" : "Activate"}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>

            {!result?.content?.length && (
              <p className="p-8 text-center text-slate-500">
                No employees found.
              </p>
            )}
          </div>

          <div className="flex items-center justify-between gap-4">
            <p className="text-sm text-slate-500">
              {result?.totalElements ?? 0} employees
            </p>

            <div className="flex items-center gap-3">
              <button
                disabled={page === 0}
                onClick={() => setPage(page - 1)}
                className="rounded-lg border px-4 py-2 disabled:opacity-40"
              >
                Previous
              </button>

              <span className="text-sm">
                {page + 1} / {Math.max(1, result?.totalPages || 0)}
              </span>

              <button
                disabled={page + 1 >= (result?.totalPages || 0)}
                onClick={() => setPage(page + 1)}
                className="rounded-lg border px-4 py-2 disabled:opacity-40"
              >
                Next
              </button>
            </div>
          </div>
        </>
      )}

      {selectedUser && (
        <section className="rounded-xl border bg-white p-6">
          <div className="mb-6 flex items-center justify-between gap-4">
            <h2 className="text-xl font-bold">{selectedUser.fullName}</h2>

            <button
              onClick={() => setSelectedUser(null)}
              className="rounded-lg border px-4 py-2"
            >
              Close
            </button>
          </div>

          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            <Detail label="Employee ID" value={selectedUser.employeeId} />
            <Detail label="Email" value={selectedUser.email} />
            <Detail label="Role" value={selectedUser.role} />

            <Detail label="First Name" value={selectedUser.firstName} />
            <Detail label="Last Name" value={selectedUser.lastName} />
            <Detail label="Age" value={selectedUser.age} />

            <Detail label="Date of Birth" value={selectedUser.dateOfBirth} />
            <Detail label="Gender" value={selectedUser.gender} />
            <Detail label="Contact Number" value={selectedUser.contactNumber} />

            <Detail
              label="Alternate Contact"
              value={selectedUser.alternateContactNumber}
            />
            <Detail label="Address" value={selectedUser.address} />
            <Detail label="City" value={selectedUser.city} />

            <Detail label="State" value={selectedUser.state} />
            <Detail label="Country" value={selectedUser.country} />
            <Detail label="Postal Code" value={selectedUser.postalCode} />

            <Detail label="Department" value={selectedUser.department?.name} />
            <Detail label="Designation" value={selectedUser.designation} />
            <Detail
              label="Office Location"
              value={selectedUser.officeLocation}
            />

            <Detail label="Joining Date" value={selectedUser.joiningDate} />
            <Detail label="Last Login" value={selectedUser.lastLogin} />

            <Detail
              label="Account Status"
              value={selectedUser.active ? "Active" : "Inactive"}
            />
          </div>
        </section>
      )}
    </div>
  );
}
