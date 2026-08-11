from fastapi import APIRouter, Request, UploadFile, File

from app.models.schemas import KnowledgeSearchRequest, KnowledgeSearchResponse, KnowledgeUploadResponse
from app.services.knowledge_service import KnowledgeService

router = APIRouter()


@router.post("/upload", response_model=KnowledgeUploadResponse)
async def upload_document(file: UploadFile = File(...), http_request: Request = None):
    vectorstore_manager = http_request.app.state.vectorstore_manager
    knowledge_service = KnowledgeService(vectorstore_manager)

    content = await file.read()
    filename = file.filename or "unknown.txt"
    result = await knowledge_service.upload_document(filename, content)
    return KnowledgeUploadResponse(
        message="文档上传成功",
        chunks=result["chunks"],
        filename=filename,
    )


@router.get("/search", response_model=KnowledgeSearchResponse)
async def search_knowledge(query: str, top_k: int = 5, http_request: Request = None):
    vectorstore_manager = http_request.app.state.vectorstore_manager
    knowledge_service = KnowledgeService(vectorstore_manager)

    results = await knowledge_service.search(query, top_k)
    return KnowledgeSearchResponse(results=results)
