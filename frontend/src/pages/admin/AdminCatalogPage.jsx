import { useEffect, useState } from "react";

import FormField from "../../components/common/FormField";

import {
  getAllDepartments,
  createDepartment,
  updateDepartment,
  changeDepartmentStatus,
  getAllCategories,
  createCategory,
  updateCategory,
  changeCategoryStatus,
  getSupportDepartments,
} from "../../api/adminApi";

import { getApiError } from "../../utils/authUtils";

const emptyDepartment = {
  name: "",
  departmentCode: "",
  description: "",
  email: "",
  contactNumber: "",
  location: "",
  supportDepartment: false,
};

const emptyCategory = {
  name: "",
  mlCategoryId: "",
  description: "",
  departmentId: "",
};

export default function AdminCatalogPage({ kind }) {
  const isCategory = kind === "categories";

  const itemName = isCategory ? "Category" : "Department";

  const [items, setItems] = useState([]);
  const [departments, setDepartments] = useState([]);

  const [form, setForm] = useState(
    isCategory ? emptyCategory : emptyDepartment,
  );

  const [editingId, setEditingId] = useState(null);
  const [formOpen, setFormOpen] = useState(false);

  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [reload, setReload] = useState(0);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    let active = true;

    async function load() {
      setLoading(true);
      setError("");

      try {
        if (isCategory) {
          const [categories, supportDepartments] = await Promise.all([
            getAllCategories(),
            getSupportDepartments(),
          ]);

          if (active) {
            setItems(categories);
            setDepartments(supportDepartments);
          }
        } else {
          const data = await getAllDepartments();

          if (active) setItems(data);
        }
      } catch (error) {
        if (active) setError(getApiError(error));
      } finally {
        if (active) setLoading(false);
      }
    }

    load();

    return () => {
      active = false;
    };
  }, [isCategory, reload]);

  function change(e) {
    const { name, value } = e.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  function field(name) {
    return {
      name,
      value: form[name] ?? "",
      onChange: change,
      disabled: busy,
    };
  }

  function openCreate() {
    setEditingId(null);

    setForm(isCategory ? emptyCategory : emptyDepartment);

    setFormOpen(true);
    setError("");
    setSuccess("");
  }

  function openEdit(item) {
    setEditingId(item.id);
    setError("");
    setSuccess("");

    if (isCategory) {
      setForm({
        name: item.name,
        mlCategoryId: item.mlCategoryId,
        description: item.description || "",
        departmentId: item.department?.id || "",
      });
    } else {
      setForm({
        name: item.name,
        departmentCode: item.departmentCode,
        description: item.description || "",
        email: item.email || "",
        contactNumber: item.contactNumber || "",
        location: item.location || "",
        supportDepartment: item.supportDepartment,
      });
    }

    setFormOpen(true);
  }

  async function handleSubmit(e) {
    e.preventDefault();

    setError("");
    setSuccess("");

    if (!form.name.trim()) {
      setError("Name is required.");
      return;
    }

    const editing = editingId !== null;

    setBusy(true);

    try {
      if (isCategory) {
        const request = {
          name: form.name.trim(),
          description: form.description.trim() || null,
          departmentId: Number(form.departmentId),
        };

        if (editing) {
          await updateCategory(editingId, request);
        } else {
          const mappingId = Number(form.mlCategoryId);

          if (!Number.isInteger(mappingId) || mappingId < 1000) {
            throw new Error("Manual category IDs must start from 1000.");
          }

          await createCategory({
            ...request,
            mlCategoryId: mappingId,
          });
        }
      } else {
        const request = {
          name: form.name.trim(),
          description: form.description.trim() || null,
          email: form.email.trim() || null,
          contactNumber: form.contactNumber.trim() || null,
          location: form.location.trim() || null,
        };

        if (editing) {
          await updateDepartment(editingId, request);
        } else {
          await createDepartment({
            ...request,
            departmentCode: form.departmentCode.trim().toUpperCase(),
            supportDepartment: form.supportDepartment,
          });
        }
      }

      setSuccess(
        `${itemName} ${editing ? "updated" : "created"} successfully.`,
      );

      setFormOpen(false);
      setReload((value) => value + 1);
    } catch (error) {
      setError(
        getApiError(error, error.message || `Unable to save ${itemName}.`),
      );
    } finally {
      setBusy(false);
    }
  }

  async function handleStatus(item) {
    const active = !item.active;

    if (
      !window.confirm(`${active ? "Activate" : "Deactivate"} ${item.name}?`)
    ) {
      return;
    }

    setBusy(true);
    setError("");
    setSuccess("");

    try {
      if (isCategory) {
        await changeCategoryStatus(item.id, active);
      } else {
        await changeDepartmentStatus(item.id, active);
      }

      setSuccess(
        `${itemName} ${active ? "activated" : "deactivated"} successfully.`,
      );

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
          <h1 className="text-3xl font-bold">{itemName} Management</h1>

          <p className="mt-2 text-slate-500">
            {isCategory
              ? "Manage ticket categories and department mappings."
              : "Manage employee and support departments."}
          </p>
        </div>

        <button
          onClick={openCreate}
          disabled={busy || loading}
          className="rounded-lg bg-blue-600 px-5 py-3 text-white disabled:opacity-50"
        >
          + Add {itemName}
        </button>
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

      {formOpen && (
        <form
          onSubmit={handleSubmit}
          className="space-y-5 rounded-xl border bg-white p-6"
        >
          <h2 className="text-xl font-semibold">
            {editingId !== null ? "Update" : "Create"} {itemName}
          </h2>

          <div className="grid gap-5 md:grid-cols-2">
            <FormField {...field("name")} label={`${itemName} name`} required />

            {isCategory ? (
              <>
                <FormField
                  {...field("mlCategoryId")}
                  label="Category Mapping ID"
                  type="number"
                  min={editingId === null ? 1000 : undefined}
                  disabled={busy || editingId !== null}
                  required
                />

                <FormField
                  {...field("departmentId")}
                  label="Support Department"
                  required
                >
                  <option value="">Select support department</option>

                  {departments.map((department) => (
                    <option key={department.id} value={department.id}>
                      {department.name}
                    </option>
                  ))}
                </FormField>
              </>
            ) : (
              <>
                <FormField
                  {...field("departmentCode")}
                  label="Department Code"
                  disabled={busy || editingId !== null}
                  required
                />

                <FormField
                  {...field("email")}
                  label="Department Email"
                  type="email"
                />

                <FormField
                  {...field("contactNumber")}
                  label="Contact Number"
                  type="tel"
                />

                <FormField {...field("location")} label="Location" />

                <label className="flex items-center gap-3">
                  <input
                    type="checkbox"
                    checked={form.supportDepartment}
                    disabled={busy || editingId !== null}
                    onChange={(e) =>
                      setForm({
                        ...form,
                        supportDepartment: e.target.checked,
                      })
                    }
                  />

                  <span className="text-sm">Support Department</span>
                </label>
              </>
            )}
          </div>

          {isCategory && editingId === null && (
            <p className="text-sm text-slate-500">
              Manual category IDs must start from 1000. Existing ML category IDs
              are reserved.
            </p>
          )}

          <label className="block">
            <span className="text-sm font-medium">Description</span>

            <textarea
              {...field("description")}
              rows={4}
              className="mt-2 w-full rounded-lg border border-slate-300 p-3"
            />
          </label>

          <div className="flex justify-end gap-3">
            <button
              type="button"
              disabled={busy}
              onClick={() => setFormOpen(false)}
              className="rounded-lg border px-5 py-2"
            >
              Cancel
            </button>

            <button
              type="submit"
              disabled={busy}
              className="rounded-lg bg-blue-600 px-5 py-2 text-white disabled:opacity-50"
            >
              {busy ? "Saving..." : `Save ${itemName}`}
            </button>
          </div>
        </form>
      )}

      {loading ? (
        <p>Loading records...</p>
      ) : (
        <div className="overflow-x-auto rounded-xl border bg-white">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50">
              <tr>
                <th className="p-4">Name</th>

                <th className="p-4">{isCategory ? "Mapping ID" : "Code"}</th>

                <th className="p-4">{isCategory ? "Department" : "Type"}</th>

                <th className="p-4">Status</th>
                <th className="p-4">Actions</th>
              </tr>
            </thead>

            <tbody>
              {items.map((item) => (
                <tr key={item.id} className="border-t">
                  <td className="p-4">
                    <p className="font-medium">{item.name}</p>

                    <p className="mt-1 text-xs text-slate-500">
                      {item.description}
                    </p>
                  </td>

                  <td className="p-4">
                    {isCategory ? item.mlCategoryId : item.departmentCode}
                  </td>

                  <td className="p-4">
                    {isCategory
                      ? item.department?.name
                      : item.supportDepartment
                        ? "Support"
                        : "Employee"}
                  </td>

                  <td className="p-4">
                    <span
                      className={`rounded-md px-3 py-1 text-xs ${
                        item.active
                          ? "bg-green-100 text-green-700"
                          : "bg-red-100 text-red-700"
                      }`}
                    >
                      {item.active ? "Active" : "Inactive"}
                    </span>
                  </td>

                  <td className="p-4">
                    <div className="flex flex-wrap gap-3">
                      <button
                        disabled={busy}
                        onClick={() => openEdit(item)}
                        className="font-medium text-blue-600"
                      >
                        Edit
                      </button>

                      <button
                        disabled={busy}
                        onClick={() => handleStatus(item)}
                        className={`font-medium ${
                          item.active ? "text-red-600" : "text-green-600"
                        }`}
                      >
                        {item.active ? "Deactivate" : "Activate"}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          {!items.length && (
            <p className="p-8 text-center text-slate-500">No records found.</p>
          )}
        </div>
      )}
    </div>
  );
}
