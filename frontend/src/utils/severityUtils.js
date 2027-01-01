export const URGENCY_OPTIONS = [
  { id: 0, name: "High" },
  { id: 1, name: "Medium" },
  { id: 2, name: "Low" },
  { id: 3, name: "Not Applicable" },
];

export const IMPACT_OPTIONS = [
  { id: 0, name: "Security Sensitive" },
  { id: 1, name: "High" },
  { id: 2, name: "Medium" },
  { id: 3, name: "Low" },
  { id: 4, name: "Not Applicable" },
];

const PRIORITY_MATRIX = {
  "0-1": "CRITICAL",
  "0-2": "HIGH",
  "0-3": "MEDIUM",

  "1-1": "HIGH",
  "1-2": "MEDIUM",
  "1-3": "LOW",

  "2-1": "MEDIUM",
  "2-2": "LOW",
  "2-3": "LOW",
};

export function calculateSeverity(urgencyValue, impactValue) {
  if (
    urgencyValue === "" ||
    impactValue === "" ||
    urgencyValue == null ||
    impactValue == null
  ) {
    return null;
  }

  const urgencyId = Number(urgencyValue);
  const impactId = Number(impactValue);

  if (
    !URGENCY_OPTIONS.some((item) => item.id === urgencyId) ||
    !IMPACT_OPTIONS.some((item) => item.id === impactId)
  ) {
    return null;
  }

  if (urgencyId === 3 && impactId === 4) {
    return {
      ticketType: "SERVICE_REQUEST",
      priority: "NOT_APPLICABLE",
      valid: true,
    };
  }

  if (urgencyId === 3 || impactId === 4) {
    return {
      ticketType: "UNKNOWN",
      priority: "MANUAL_REVIEW",
      valid: false,
    };
  }

  if (impactId === 0) {
    return {
      ticketType: "INCIDENT",
      priority: "SECURITY_REVIEW",
      valid: true,
    };
  }

  return {
    ticketType: "INCIDENT",
    priority: PRIORITY_MATRIX[`${urgencyId}-${impactId}`],
    valid: true,
  };
}
