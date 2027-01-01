import { useEffect, useState } from "react";
import { Link, Navigate, useNavigate, useLocation } from "react-router";

import AuthLayout from "../../components/layout/AuthLayout";
import FormField from "../../components/common/FormField";

import { getEmployeeDepartments, registerUser } from "../../api/authApi";

import { useAuth } from "../../context/authContext";

import { getApiError, getDashboardPath } from "../../utils/authUtils";

const initialForm = {
  employeeId: "",
  firstName: "",
  lastName: "",
  email: "",
  dateOfBirth: "",
  gender: "",
  contactNumber: "",
  alternateContactNumber: "",
  address: "",
  city: "",
  state: "",
  country: "",
  postalCode: "",
  departmentId: "",
  designation: "",
  officeLocation: "",
  joiningDate: "",
  password: "",
  confirmPassword: "",
};

const optionalFields = [
  "alternateContactNumber",
  "address",
  "city",
  "state",
  "country",
  "postalCode",
  "designation",
  "officeLocation",
  "joiningDate",
];

export default function RegisterPage() {
  const location = useLocation();

  const registerFirst =
    new URLSearchParams(location.search).get("error") === "register_first";
  const navigate = useNavigate();
  const { isAuthenticated, role } = useAuth();

  const [form, setForm] = useState(initialForm);
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [departmentLoading, setDepartmentLoading] = useState(true);

  const [error, setError] = useState("");
  const [departmentError, setDepartmentError] = useState("");
  const [retry, setRetry] = useState(0);

  useEffect(() => {
    let active = true;

    setDepartmentLoading(true);
    setDepartmentError("");

    getEmployeeDepartments()
      .then((data) => {
        if (active) setDepartments(data);
      })
      .catch((error) => {
        if (active) {
          setDepartmentError(getApiError(error, "Unable to load departments"));
        }
      })
      .finally(() => {
        if (active) setDepartmentLoading(false);
      });

    return () => {
      active = false;
    };
  }, [retry]);

  function handleChange(e) {
    setForm((previous) => ({
      ...previous,
      [e.target.name]: e.target.value,
    }));

    setError("");
  }

  function field(name) {
    return {
      name,
      value: form[name],
      onChange: handleChange,
      disabled: loading,
    };
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");

    if (form.password.length < 12) {
      setError("Password must contain at least 12 characters.");
      return;
    }

    if (new TextEncoder().encode(form.password).length > 72) {
      setError("Password cannot exceed 72 UTF-8 bytes.");
      return;
    }

    if (form.password !== form.confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    if (!departments.some((d) => String(d.id) === form.departmentId)) {
      setError("Please select a valid department.");
      return;
    }

    const request = {
      ...form,
      employeeId: form.employeeId.trim(),
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      email: form.email.trim().toLowerCase(),
      contactNumber: form.contactNumber.trim(),
      departmentId: Number(form.departmentId),
    };

    optionalFields.forEach((name) => {
      request[name] = form[name].trim() || null;
    });

    setLoading(true);

    try {
      await registerUser(request);

      navigate("/login", {
        replace: true,
        state: {
          registrationSuccess: true,
          email: request.email,
        },
      });
    } catch (error) {
      setError(getApiError(error, "Registration failed."));
    } finally {
      setLoading(false);
    }
  }

  if (isAuthenticated) {
    return <Navigate to={getDashboardPath(role)} replace />;
  }

  return (
    <AuthLayout
      title="Create your account"
      subtitle="Register as an employee to access IT support."
      wide
    >
      {departmentError && (
        <div className="mb-5 rounded-lg bg-red-50 p-4 text-red-700">
          {departmentError}

          <button
            type="button"
            onClick={() => setRetry((value) => value + 1)}
            className="ml-2 underline"
          >
            Retry
          </button>
        </div>
      )}

      {registerFirst && (
        <div className="mb-5 rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm text-amber-700">
          No existing employee account was found. Please complete your
          registration using the email address associated with your Google
          account. After registration, you can sign in with Google.
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-8">
        <section>
          <h2 className="mb-5 border-b pb-3 text-lg font-semibold">
            Personal Details
          </h2>

          <div className="grid gap-5 md:grid-cols-2">
            <FormField {...field("firstName")} label="First name" required />

            <FormField {...field("lastName")} label="Last name" required />

            <FormField
              {...field("dateOfBirth")}
              label="Date of birth"
              type="date"
              required
            />

            <FormField {...field("gender")} label="Gender" required>
              <option value="">Select gender</option>
              <option value="MALE">Male</option>
              <option value="FEMALE">Female</option>
            </FormField>
          </div>
        </section>

        <section>
          <h2 className="mb-5 border-b pb-3 text-lg font-semibold">
            Contact Details
          </h2>

          <div className="grid gap-5 md:grid-cols-2">
            <FormField
              {...field("email")}
              label="Email"
              type="email"
              required
            />

            <FormField
              {...field("contactNumber")}
              label="Contact number"
              type="tel"
              required
            />

            <FormField
              {...field("alternateContactNumber")}
              label="Alternate contact number"
              type="tel"
            />
          </div>
        </section>

        <section>
          <h2 className="mb-5 border-b pb-3 text-lg font-semibold">
            Address Details
          </h2>

          <div className="grid gap-5 md:grid-cols-2">
            <FormField {...field("address")} label="Address" />

            <FormField {...field("city")} label="City" />

            <FormField {...field("state")} label="State" />

            <FormField {...field("country")} label="Country" />

            <FormField {...field("postalCode")} label="Postal code" />
          </div>
        </section>

        <section>
          <h2 className="mb-5 border-b pb-3 text-lg font-semibold">
            Employment Details
          </h2>

          <div className="grid gap-5 md:grid-cols-2">
            <FormField {...field("employeeId")} label="Employee ID" required />

            <FormField
              {...field("departmentId")}
              label="Department"
              disabled={loading || departmentLoading}
              required
            >
              <option value="">
                {departmentLoading
                  ? "Loading departments..."
                  : "Select department"}
              </option>

              {departments.map((department) => (
                <option key={department.id} value={department.id}>
                  {department.name}
                </option>
              ))}
            </FormField>

            <FormField {...field("designation")} label="Designation" />

            <FormField {...field("officeLocation")} label="Office location" />

            <FormField
              {...field("joiningDate")}
              label="Joining date"
              type="date"
            />
          </div>
        </section>

        <section>
          <h2 className="mb-5 border-b pb-3 text-lg font-semibold">
            Account Security
          </h2>

          <div className="grid gap-5 md:grid-cols-2">
            <FormField
              {...field("password")}
              label="Password"
              type="password"
              minLength={12}
              autoComplete="new-password"
              required
            />

            <FormField
              {...field("confirmPassword")}
              label="Confirm password"
              type="password"
              autoComplete="new-password"
              required
            />
          </div>

          <p className="mt-3 text-sm text-slate-500">
            Password must contain at least 12 characters.
          </p>
        </section>

        {error && (
          <div
            role="alert"
            className="rounded-lg bg-red-50 p-4 text-sm text-red-700"
          >
            {error}
          </div>
        )}

        <button
          type="submit"
          disabled={loading || departmentLoading || departments.length === 0}
          className="w-full rounded-lg bg-blue-600 py-3 font-medium text-white hover:bg-blue-700 disabled:opacity-50"
        >
          {loading ? "Creating account..." : "Create Account"}
        </button>
      </form>

      <p className="mt-6 text-center text-sm text-slate-600">
        Already have an account?{" "}
        <Link to="/login" className="font-semibold text-blue-600">
          Sign in
        </Link>
      </p>
    </AuthLayout>
  );
}
