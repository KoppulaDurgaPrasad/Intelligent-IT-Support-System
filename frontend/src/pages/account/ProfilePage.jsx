import { useEffect, useState } from "react";

import { Pencil, Save, X } from "lucide-react";

import FormField from "../../components/common/FormField";

import { getAccountProfile, updateAccountProfile } from "../../api/accountApi";

import { useAuth } from "../../context/authContext";
import { getApiError } from "../../utils/authUtils";

function buildForm(profile) {
  return {
    firstName: profile.firstName || "",
    lastName: profile.lastName || "",
    dateOfBirth: profile.dateOfBirth || "",
    gender: profile.gender || "",
    contactNumber: profile.contactNumber || "",
    alternateContactNumber: profile.alternateContactNumber || "",
    address: profile.address || "",
    city: profile.city || "",
    state: profile.state || "",
    country: profile.country || "",
    postalCode: profile.postalCode || "",
  };
}

function Detail({ label, value }) {
  return (
    <div>
      <p className="text-sm text-slate-500">{label}</p>

      <p className="mt-1 break-words font-medium">{value ?? "Not provided"}</p>
    </div>
  );
}

export default function ProfilePage() {
  const { updateSessionUser } = useAuth();

  const [profile, setProfile] = useState(null);
  const [form, setForm] = useState({});

  const [editing, setEditing] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    let active = true;

    getAccountProfile()
      .then((data) => {
        if (!active) return;

        setProfile(data);
        setForm(buildForm(data));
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
  }, []);

  function handleChange(e) {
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
      onChange: handleChange,
      disabled: !editing || saving,
    };
  }

  function handleCancel() {
    setForm(buildForm(profile));
    setEditing(false);
    setError("");
  }

  async function handleSubmit(e) {
    e.preventDefault();

    if (!editing) return;

    setError("");
    setSuccess("");

    if (!form.firstName.trim() || !form.lastName.trim()) {
      setError("First name and last name are required.");
      return;
    }

    if (form.dateOfBirth && new Date(form.dateOfBirth) > new Date()) {
      setError("Date of birth cannot be in the future.");
      return;
    }

    setSaving(true);

    try {
      const request = Object.fromEntries(
        Object.entries(form).map(([key, value]) => [
          key,
          typeof value === "string" ? value.trim() || null : value,
        ]),
      );

      const response = await updateAccountProfile(request);

      const updated = response?.id ? response : await getAccountProfile();

      setProfile(updated);
      setForm(buildForm(updated));

      updateSessionUser?.(updated);

      setSuccess("Profile updated successfully.");
      setEditing(false);
    } catch (error) {
      setError(getApiError(error, "Unable to update profile."));
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p>Loading profile...</p>;
  }

  if (!profile) {
    return (
      <p role="alert" className="text-red-600">
        {error || "Profile unavailable."}
      </p>
    );
  }

  const initials = `${profile.firstName?.[0] || ""}${profile.lastName?.[0] || ""}`;

  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold">My Profile</h1>

          <p className="mt-2 text-slate-500">
            Manage your personal information.
          </p>
        </div>

        {!editing && (
          <button
            onClick={() => {
              setEditing(true);
              setError("");
              setSuccess("");
            }}
            className="flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-white"
          >
            <Pencil size={18} />
            Edit Profile
          </button>
        )}
      </div>

      <section className="flex flex-wrap items-center gap-5 rounded-xl border border-slate-200 bg-white p-6">
        <div className="flex h-20 w-20 items-center justify-center rounded-full bg-blue-100 text-3xl font-bold text-blue-700">
          {initials.toUpperCase()}
        </div>

        <div>
          <h2 className="text-2xl font-semibold">{profile.fullName}</h2>

          <p className="mt-1 text-slate-500">{profile.designation || "—"}</p>

          <div className="mt-3 flex gap-3">
            <span className="rounded-md bg-blue-50 px-3 py-1 text-sm text-blue-700">
              {profile.role === "ADMIN" ? "Administrator" : "Employee"}
            </span>

            <span
              className={`rounded-md px-3 py-1 text-sm ${
                profile.active
                  ? "bg-green-50 text-green-700"
                  : "bg-red-50 text-red-700"
              }`}
            >
              {profile.active ? "Active" : "Inactive"}
            </span>
          </div>
        </div>
      </section>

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

      <form onSubmit={handleSubmit} className="space-y-6">
        <section className="rounded-xl border border-slate-200 bg-white p-6">
          <h2 className="mb-5 text-xl font-semibold">Personal Information</h2>

          <div className="grid gap-5 md:grid-cols-2">
            <FormField {...field("firstName")} label="First Name" required />

            <FormField {...field("lastName")} label="Last Name" required />

            <FormField
              label="Email Address"
              value={profile.email || ""}
              type="email"
              disabled
            />

            <FormField label="Age" value={profile.age ?? ""} disabled />

            <FormField
              {...field("dateOfBirth")}
              label="Date of Birth"
              type="date"
            />

            <FormField {...field("gender")} label="Gender">
              <option value="">Select gender</option>
              <option value="MALE">Male</option>
              <option value="FEMALE">Female</option>

              {form.gender && !["MALE", "FEMALE"].includes(form.gender) && (
                <option value={form.gender}>{form.gender}</option>
              )}
            </FormField>

            <FormField
              {...field("contactNumber")}
              label="Contact Number"
              type="tel"
            />

            <FormField
              {...field("alternateContactNumber")}
              label="Alternate Contact Number"
              type="tel"
            />
          </div>
        </section>

        <section className="rounded-xl border border-slate-200 bg-white p-6">
          <h2 className="mb-5 text-xl font-semibold">Address Information</h2>

          <div className="grid gap-5 md:grid-cols-2">
            <FormField {...field("address")} label="Address" />

            <FormField {...field("city")} label="City" />

            <FormField {...field("state")} label="State" />

            <FormField {...field("country")} label="Country" />

            <FormField {...field("postalCode")} label="Postal Code" />
          </div>
        </section>

        {editing && (
          <div className="flex justify-end gap-3">
            <button
              type="button"
              disabled={saving}
              onClick={handleCancel}
              className="flex items-center gap-2 rounded-lg border bg-white px-5 py-3"
            >
              <X size={18} />
              Cancel
            </button>

            <button
              type="submit"
              disabled={saving}
              className="flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-white disabled:opacity-50"
            >
              <Save size={18} />

              {saving ? "Saving..." : "Save Changes"}
            </button>
          </div>
        )}
      </form>

      <section className="rounded-xl border border-slate-200 bg-white p-6">
        <h2 className="mb-5 text-xl font-semibold">Employment Information</h2>

        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          <Detail label="Employee ID" value={profile.employeeId} />

          <Detail label="Department" value={profile.department?.name} />

          <Detail label="Designation" value={profile.designation} />

          <Detail label="Office Location" value={profile.officeLocation} />

          <Detail label="Joining Date" value={profile.joiningDate} />

          <Detail
            label="Last Login"
            value={
              profile.lastLogin
                ? new Date(profile.lastLogin).toLocaleString()
                : null
            }
          />
        </div>
      </section>
    </div>
  );
}
