import asyncio
import os
from typing import List

from langchain.text_splitter import RecursiveCharacterTextSplitter
from langchain_community.document_loaders import TextLoader

from app.core.config import settings
from app.core.vectorstore import VectorStoreManager


class KnowledgeService:

    def __init__(self, vectorstore_manager: VectorStoreManager):
        self.vectorstore_manager = vectorstore_manager
        self.text_splitter = RecursiveCharacterTextSplitter(
            chunk_size=settings.CHUNK_SIZE,
            chunk_overlap=settings.CHUNK_OVERLAP,
            separators=[
                "\n\n",
                "\n",
                "。",
                "！",
                "？",
                "；",
                "，",
                ".",
                "!",
                "?",
                ";",
                " ",
            ],
        )

    async def upload_document(self, filename: str, content: bytes) -> dict:
        text = content.decode("utf-8", errors="ignore")
        chunks = self.text_splitter.split_text(text)
        metadatas = [{"source": filename, "chunk_index": i} for i in range(len(chunks))]

        await asyncio.to_thread(
            self.vectorstore_manager.add_documents,
            texts=chunks,
            metadatas=metadatas,
        )

        return {"chunks": len(chunks), "filename": filename}

    async def search(self, query: str, top_k: int = 5) -> List[dict]:
        results = await asyncio.to_thread(
            self.vectorstore_manager.search,
            query=query,
            top_k=top_k,
        )
        return results

    async def load_text_file(self, file_path: str) -> dict:
        loader = TextLoader(file_path, encoding="utf-8")
        documents = await asyncio.to_thread(loader.load)

        chunks = self.text_splitter.split_documents(documents)

        texts = [chunk.page_content for chunk in chunks]
        metadatas = [chunk.metadata for chunk in chunks]

        await asyncio.to_thread(
            self.vectorstore_manager.add_documents,
            texts=texts,
            metadatas=metadatas,
        )

        return {"chunks": len(chunks), "source": file_path}

    async def seed_from_texts(self, texts: List[str], source: str = "seed_data"):
        all_chunks = []
        all_metadatas = []

        for text in texts:
            chunks = self.text_splitter.split_text(text)
            for i, chunk in enumerate(chunks):
                all_chunks.append(chunk)
                all_metadatas.append({"source": source, "chunk_index": i})

        if all_chunks:
            await asyncio.to_thread(
                self.vectorstore_manager.add_documents,
                texts=all_chunks,
                metadatas=all_metadatas,
            )

        return {"chunks": len(all_chunks), "documents": len(texts)}
