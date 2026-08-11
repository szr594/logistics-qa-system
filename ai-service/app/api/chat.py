from fastapi import APIRouter, Request
from fastapi.responses import StreamingResponse

from app.models.schemas import ChatRequest, ChatResponse
from app.services.chat_service import ChatService

router = APIRouter()


@router.post("/ask", response_model=ChatResponse)
async def ask_question(request: ChatRequest, http_request: Request):
    vectorstore_manager = http_request.app.state.vectorstore_manager
    chat_service = ChatService(vectorstore_manager)

    answer = await chat_service.ask(
        request.question, request.session_id, request.user_id, request.prompt_mode
    )
    return ChatResponse(answer=answer, session_id=request.session_id)


@router.post("/ask/stream")
async def ask_question_stream(request: ChatRequest, http_request: Request):
    vectorstore_manager = http_request.app.state.vectorstore_manager
    chat_service = ChatService(vectorstore_manager)

    async def stream_generator():
        async for chunk in chat_service.ask_stream(
            request.question, request.session_id, request.user_id, request.prompt_mode
        ):
            yield f"data: {chunk}\n\n"
        yield "data: [DONE]\n\n"

    return StreamingResponse(stream_generator(), media_type="text/event-stream")
