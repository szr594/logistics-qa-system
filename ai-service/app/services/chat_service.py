import asyncio
from typing import AsyncGenerator, Optional

from app.core.chain import build_chain_by_mode
from app.core.vectorstore import VectorStoreManager


class ChatService:

    def __init__(self, vectorstore_manager: VectorStoreManager):
        self.vectorstore_manager = vectorstore_manager

    async def ask(
        self,
        question: str,
        session_id: Optional[str] = None,
        user_id: Optional[int] = None,
        prompt_mode: Optional[str] = None,
    ) -> str:
        chain = build_chain_by_mode(self.vectorstore_manager, prompt_mode)
        try:
            result = await asyncio.to_thread(chain.invoke, question)
            return result
        except Exception as e:
            return f"抱歉，回答生成失败：{str(e)}。请稍后重试。"

    async def ask_stream(
        self,
        question: str,
        session_id: Optional[str] = None,
        user_id: Optional[int] = None,
        prompt_mode: Optional[str] = None,
    ) -> AsyncGenerator[str, None]:
        chain = build_chain_by_mode(self.vectorstore_manager, prompt_mode)
        try:
            for chunk in chain.stream(question):
                yield chunk
        except Exception as e:
            yield f"抱歉，回答生成失败：{str(e)}"
