from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from prediction import predict_ticket

app = FastAPI(
    title="Intelligent IT Support Ticket API",
    description="ML and NLP based IT support ticket management",
    version="1.0.0"
)

class TicketRequest(BaseModel):

    title: str = Field(
        min_length=1,
        max_length=300
    )

    description: str = Field(
        default="",
        max_length=10000
    )

class TicketResponse(BaseModel):

    title: str
    description: str

    ticket_type: str

    category_id: int
    category_name: str
    department: str

    urgency_id: int
    urgency: str

    impact_id: int
    impact: str

    priority_id: int | None
    priority: str

    requires_review: bool


@app.get("/")
def home():

    return {
        "message": "IT Support ML API is running",
        "version": "1.0.0"
    }

@app.get("/health")
def health_check():

    return {
        "status": "healthy",
        "models_loaded": 3
    }

@app.post("/predict", response_model=TicketResponse)
def predict(request: TicketRequest):

    try:

        result = predict_ticket(
            request.title,
            request.description
        )

        return result

    except ValueError as error:

        raise HTTPException(
            status_code=400,
            detail=str(error)
        ) from error