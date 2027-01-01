import json
import joblib

from pathlib import Path
from preprocess import preprocess_text


BASE_DIR = Path(__file__).resolve().parent
MODEL_DIR = BASE_DIR / "models"
category_model = joblib.load(
    MODEL_DIR / "category_model.joblib"
)

urgency_model = joblib.load(
    MODEL_DIR / "urgency_model.joblib"
)

impact_model = joblib.load(
    MODEL_DIR / "impact_model.joblib"
)
with open(
    MODEL_DIR / "category_mapping.json",
    encoding="utf-8"
) as file:
    mapping = json.load(file)

category_mapping = mapping["categories"]
department_mapping = mapping["departments"]


with open(
    MODEL_DIR / "severity_mapping.json",
    encoding="utf-8"
) as file:
    severity = json.load(file)

urgency_mapping = severity["urgency"]
impact_mapping = severity["impact"]
priority_mapping = severity["priority"]
priority_matrix = severity["priority_matrix"]


def calculate_priority(urgency_id, impact_id):

    if urgency_id == 3 and impact_id == 4:
        return "Service Request", None, "Not Applicable"

    if urgency_id == 3 or impact_id == 4:
        return "Unknown", None, "Manual Review"

    if impact_id == 0:
        return "Incident", None, "Security Review"

    priority_id = priority_matrix.get(
        f"{urgency_id}-{impact_id}"
    )

    priority_name = priority_mapping.get(
        str(priority_id), "Manual Review"
    )

    return "Incident", priority_id, priority_name


def predict_ticket(title: str, description: str = ""):

    text = title + " " + description
    cleaned_text = preprocess_text(text)

    if not cleaned_text.strip():
        raise ValueError("Ticket text cannot be empty")

    category_id = int(
        category_model.predict([cleaned_text])[0]
    )
    urgency_id = int(
        urgency_model.predict([cleaned_text])[0]
    )

    impact_id = int(
        impact_model.predict([cleaned_text])[0]
    )

    ticket_type, priority_id, priority_name = (
        calculate_priority(urgency_id, impact_id)
    )
    return {
        "title": title,
        "description": description,

        "ticket_type": ticket_type,

        "category_id": category_id,

        "category_name": category_mapping.get(
            str(category_id), "Unknown Category"
        ),

        "department": department_mapping.get(
            str(category_id), "IT Helpdesk"
        ),

        "urgency_id": urgency_id,

        "urgency": urgency_mapping.get(
            str(urgency_id), "Unknown"
        ),

        "impact_id": impact_id,

        "impact": impact_mapping.get(
            str(impact_id), "Unknown"
        ),

        "priority_id": priority_id,
        "priority": priority_name,

        "requires_review": True
    }