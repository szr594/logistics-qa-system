from typing import List, Optional

import chromadb
from langchain_community.vectorstores import Chroma
from langchain_community.embeddings import SentenceTransformerEmbeddings

from app.core.config import settings


class VectorStoreManager:

    def __init__(self):
        self.client: Optional[chromadb.HttpClient] = None
        self.vectorstore: Optional[Chroma] = None
        self.embeddings: Optional[SentenceTransformerEmbeddings] = None

    def initialize(self):
        self.embeddings = SentenceTransformerEmbeddings(model_name=settings.EMBEDDING_MODEL)

        self.client = chromadb.PersistentClient(path=settings.CHROMA_PERSIST_DIR)

        self.vectorstore = Chroma(
            client=self.client,
            collection_name="logistics_knowledge",
            embedding_function=self.embeddings,
        )

    def add_documents(self, texts: List[str], metadatas: Optional[List[dict]] = None):
        if metadatas is None:
            metadatas = [{"source": "unknown"} for _ in texts]

        self.vectorstore.add_texts(texts=texts, metadatas=metadatas)

    def search(self, query: str, top_k: int = 5) -> List[dict]:
        results = self.vectorstore.similarity_search_with_score(query, k=top_k)

        search_results = []
        for doc, score in results:
            search_results.append({
                "content": doc.page_content,
                "metadata": doc.metadata,
                "score": float(score),
            })

        return search_results

    def get_retriever(self, top_k: int = 5):
        return self.vectorstore.as_retriever(
            search_type="similarity",
            search_kwargs={"k": top_k},
        )
