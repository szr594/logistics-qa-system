import asyncio
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.api.chat import router as chat_router
from app.api.knowledge import router as knowledge_router
from app.core.config import settings
from app.core.vectorstore import VectorStoreManager

logger = logging.getLogger(__name__)

SEED_KNOWLEDGE = [
    "物流费用计算公式：总费用 = 基础费用(10元) + max(重量费用, 体积费用)。重量费用 = 重量 × 5元/kg，体积费用 = 体积 × 2元/m³。取两者较大值计费。冷链物流额外加收20%冷链费用。",
    "同城快递：1-2天送达；省内快递：2-3天送达；跨省快递：3-5天送达；偏远地区：5-7天送达。冷链快递时效略有延长，具体视距离和温度要求而定。",
    "货物损坏索赔流程：1.收货时当场验货并拍照留证；2.在签收单上注明损坏情况；3.保留原包装和损坏物品；4.48小时内联系物流公司客服提交索赔申请；5.提供照片、签收单等证据材料；6.等待审核，一般7-15个工作日处理完毕。赔偿标准按实际价值或运费3倍计算。",
    "冷链物流操作规范：1.运输温度2-8度（药品）、0-4度（食品）；2.全程温度监控，每30分钟记录一次；3.使用专用冷链箱和冰袋；4.装卸时间不超过15分钟；5.到达后立即存入冷库；6.温度异常立即预警并处理。",
    "运输方式选择建议：1.同城小件：快递配送（经济快捷）；2.省内中件：零担物流（性价比高）；3.跨省大件：整车运输（时效可控）；4.贵重物品：专车护送（安全可靠）；5.冷链货物：冷链专线（保障品质）；6.紧急货物：航空快运（时效最快）。",
    "运单状态流转规则：待取件→已取件→运输中→已送达→已签收。已取消和异常为终止状态。异常运单可恢复为运输中。",
    "物流费用计算示例：货物重量10kg，体积1m³。重量费用=10×5=50元，体积费用=1×2=2元。取较大值50元，加上基础费用10元，总费用=60元。",
    "危险品运输规定：1.需提前申报危险品类别和UN编号；2.使用UN认证的危险品包装；3.运输车辆配备灭火器和应急物资；4.驾驶员需持危险品运输资格证；5.运输路线避开人口密集区。",
    "快递签收注意事项：1.当面检查包裹外观是否完好；2.核对运单信息是否一致；3.有破损可拒收并要求赔偿；4.代收需取得收件人授权；5.签收后发现问题需在24小时内反馈。",
]


@asynccontextmanager
async def lifespan(app: FastAPI):
    logger.info("正在初始化向量库...")
    vectorstore_manager = VectorStoreManager()
    vectorstore_manager.initialize()
    app.state.vectorstore_manager = vectorstore_manager

    try:
        from app.services.knowledge_service import KnowledgeService
        knowledge_service = KnowledgeService(vectorstore_manager)
        result = await knowledge_service.seed_from_texts(SEED_KNOWLEDGE, source="builtin_seed")
        logger.info(f"知识播种完成：{result['chunks']} 个文本块，{result['documents']} 篇文档")
    except Exception as e:
        logger.warning(f"知识播种失败（可能已存在）：{e}")

    yield
    del app.state.vectorstore_manager


app = FastAPI(
    title="物流行业智能问答AI服务",
    description="基于LangChain RAG的物流领域智能问答系统AI服务，支持Zero-shot/Few-shot/CoT/RAG四种提示工程",
    version="1.0.0",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(chat_router, prefix="/api/chat", tags=["智能问答"])
app.include_router(knowledge_router, prefix="/api/knowledge", tags=["知识库管理"])


@app.get("/health")
async def health_check():
    return {"status": "healthy", "service": "ai-service"}
