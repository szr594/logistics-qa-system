from typing import List, Optional

from pydantic import BaseModel


class ChatRequest(BaseModel):
    question: str
    session_id: Optional[str] = None
    user_id: Optional[int] = None
    prompt_mode: Optional[str] = None


class ChatResponse(BaseModel):
    answer: str
    session_id: Optional[str] = None


class KnowledgeSearchRequest(BaseModel):
    query: str
    top_k: int = 5


class KnowledgeSearchResult(BaseModel):
    content: str
    metadata: dict = {}
    score: float = 0.0


class KnowledgeSearchResponse(BaseModel):
    results: List[KnowledgeSearchResult]


class KnowledgeUploadResponse(BaseModel):
    message: str
    chunks: int
    filename: str
