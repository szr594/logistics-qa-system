from langchain_core.output_parsers import StrOutputParser
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.runnables import RunnableParallel, RunnablePassthrough

from app.core.config import settings
from app.core.llm import get_llm
from app.core.prompt import PROMPT_TEMPLATES, DEFAULT_MODE
from app.core.vectorstore import VectorStoreManager


def build_chain_by_mode(vectorstore_manager: VectorStoreManager, mode: str = None):
    if mode is None:
        mode = DEFAULT_MODE

    template = PROMPT_TEMPLATES.get(mode, PROMPT_TEMPLATES[DEFAULT_MODE])
    prompt = ChatPromptTemplate.from_template(template)
    llm = get_llm()
    output_parser = StrOutputParser()

    if mode == "rag":
        retriever = vectorstore_manager.get_retriever(top_k=settings.TOP_K)
        chain = (
            RunnableParallel(
                context=retriever | format_docs,
                question=RunnablePassthrough(),
            )
            | prompt
            | llm
            | output_parser
        )
    else:
        chain = (
            {"question": RunnablePassthrough()}
            | prompt
            | llm
            | output_parser
        )

    return chain


def format_docs(docs) -> str:
    return "\n\n".join(doc.page_content for doc in docs)
