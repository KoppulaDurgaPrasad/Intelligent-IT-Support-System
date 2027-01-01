export function getDashboardPath(role) {
  if (role === "ADMIN") {
    return "/admin/dashboard";
  }

  if (role === "USER") {
    return "/user/dashboard";
  }

  return "/login";
}

export function getApiError(
  error,
  fallback = "Something went wrong. Please try again.",
) {
  if (!error.response && error.request) {
    return "Unable to connect to the server. Please check whether the backend is running.";
  }

  const message = error.response?.data?.message;

  return typeof message === "string" && message ? message : fallback;
}

export function getGoogleErrorMessage(search) {
  const code = new URLSearchParams(search).get("error");

  if (!code) return "";

  const messages = {
    register_first:
      "No account was found. Register as an employee before using Google Sign-In.",

    account_inactive: "Your account is inactive. Contact the administrator.",

    google_account_mismatch:
      "This Google identity does not match the linked account.",

    invalid_google_account: "Unable to verify the Google account.",

    google_cancelled: "Google Sign-In was cancelled.",

    google_login_failed: "Google Sign-In failed. Please try again.",
  };

  return messages[code] || "Google authentication failed. Please try again.";
}
