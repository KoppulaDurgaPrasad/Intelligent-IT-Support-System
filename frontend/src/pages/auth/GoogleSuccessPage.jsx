import { useEffect, useRef, useState } from "react";

import { Link, Navigate, useNavigate } from "react-router";

import { LoaderCircle } from "lucide-react";

import AuthLayout from "../../components/layout/AuthLayout";

import { exchangeGoogleLogin } from "../../api/authApi";
import { useAuth } from "../../context/authContext";

import { getApiError, getDashboardPath } from "../../utils/authUtils";

let pendingExchange = null;

function exchangeOnce() {
  if (!pendingExchange) {
    const request = exchangeGoogleLogin();

    pendingExchange = request;

    function clearRequest() {
      if (pendingExchange === request) {
        pendingExchange = null;
      }
    }

    request.then(clearRequest, clearRequest);
  }

  return pendingExchange;
}

export default function GoogleSuccessPage() {
  const navigate = useNavigate();

  const { acceptLogin, isAuthenticated, role } = useAuth();

  const handled = useRef(false);

  const [error, setError] = useState("");

  useEffect(() => {
    if (handled.current || isAuthenticated) {
      return;
    }

    let active = true;

    exchangeOnce()
      .then((data) => {
        if (!active || handled.current) return;

        handled.current = true;

        acceptLogin(data);

        navigate(getDashboardPath(data.user.role), {
          replace: true,
        });
      })
      .catch((error) => {
        if (!active) return;

        handled.current = true;

        setError(
          getApiError(error, "Google authentication could not be completed."),
        );
      });

    return () => {
      active = false;
    };
  }, [acceptLogin, navigate, isAuthenticated]);

  if (isAuthenticated) {
    return <Navigate to={getDashboardPath(role)} replace />;
  }

  return (
    <AuthLayout
      title="Google Sign-In"
      subtitle="Completing your secure authentication."
    >
      {error ? (
        <>
          <div role="alert" className="rounded-lg bg-red-50 p-4 text-red-700">
            {error}
          </div>

          <Link
            to="/login"
            replace
            className="mt-5 block text-center font-medium text-blue-600"
          >
            Return to Login
          </Link>
        </>
      ) : (
        <div className="flex flex-col items-center gap-4 py-8">
          <LoaderCircle size={40} className="animate-spin text-blue-600" />

          <p className="text-sm text-slate-600">Signing you in...</p>
        </div>
      )}
    </AuthLayout>
  );
}
