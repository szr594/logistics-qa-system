CREATE DATABASE IF NOT EXISTS logistics_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE logistics_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    role VARCHAR(20) DEFAULT 'user',
    phone VARCHAR(20),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 运单表
CREATE TABLE IF NOT EXISTS waybills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    waybill_no VARCHAR(30) NOT NULL UNIQUE,
    sender_name VARCHAR(50) NOT NULL,
    sender_phone VARCHAR(20) NOT NULL,
    sender_addr VARCHAR(200) NOT NULL,
    receiver_name VARCHAR(50) NOT NULL,
    receiver_phone VARCHAR(20) NOT NULL,
    receiver_addr VARCHAR(200) NOT NULL,
    cargo_name VARCHAR(100) NOT NULL,
    cargo_weight DECIMAL(10,2) NOT NULL,
    cargo_volume DECIMAL(10,3) NOT NULL,
    status VARCHAR(20) DEFAULT '待取件',
    fee DECIMAL(10,2),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 货物表
CREATE TABLE IF NOT EXISTS cargo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cargo_name VARCHAR(100) NOT NULL,
    cargo_type VARCHAR(50),
    weight DECIMAL(10,2),
    volume DECIMAL(10,3),
    unit VARCHAR(20),
    description VARCHAR(500)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 知识库表
CREATE TABLE IF NOT EXISTS knowledge_base (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 聊天记录表
CREATE TABLE IF NOT EXISTS chat_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入测试用户数据
INSERT INTO users (username, password, role, phone, create_time) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f8832', 'admin', '13800000001', NOW()),
('user1', 'e10adc3949ba59abbe56e057f20f8832', 'user', '13800000002', NOW()),
('user2', 'e10adc3949ba59abbe56e057f20f8832', 'user', '13800000003', NOW());

-- 插入测试运单数据
INSERT INTO waybills (waybill_no, sender_name, sender_phone, sender_addr, receiver_name, receiver_phone, receiver_addr, cargo_name, cargo_weight, cargo_volume, status, fee, create_time) VALUES
('LQ2026010112341001', '张三', '13800000001', '北京市朝阳区建国路88号', '李四', '13900000001', '上海市浦东新区陆家嘴路100号', '电子产品', 5.00, 0.50, '运输中', 35.00, NOW()),
('LQ2026010212341002', '王五', '13800000002', '广州市天河区中山大道100号', '赵六', '13900000002', '深圳市南山区科技路50号', '服装', 10.00, 1.00, '已送达', 60.00, NOW()),
('LQ2026010312341003', '钱七', '13800000003', '成都市武侯区天府大道200号', '孙八', '13900000003', '重庆市渝中区解放碑路30号', '食品', 20.00, 2.00, '待取件', 50.00, NOW());

-- 插入测试货物数据
INSERT INTO cargo (cargo_name, cargo_type, weight, volume, unit, description) VALUES
('电子产品', '贵重物品', 5.00, 0.50, '件', '高价值电子产品，需要轻拿轻放'),
('服装', '普通货物', 10.00, 1.00, '箱', '季节性服装，防潮存放'),
('食品', '冷链货物', 20.00, 2.00, '箱', '需要冷链运输，温度2-8度'),
('家具', '大件货物', 50.00, 5.00, '件', '大型家具，需要专车运输'),
('药品', '特殊货物', 3.00, 0.20, '盒', '需要恒温运输，严禁挤压');

-- 插入测试知识库数据
INSERT INTO knowledge_base (title, content, category, update_time) VALUES
('物流费用计算标准', '物流费用计算公式：总费用 = 基础费用(10元) + max(重量费用, 体积费用)。重量费用 = 重量 × 5元/kg，体积费用 = 体积 × 2元/m³。取两者较大值计费。冷链物流额外加收20%冷链费用。', '费用计算', NOW()),
('快递时效说明', '同城快递：1-2天送达；省内快递：2-3天送达；跨省快递：3-5天送达；偏远地区：5-7天送达。冷链快递时效略有延长，具体视距离和温度要求而定。', '运输时效', NOW()),
('货物损坏索赔流程', '1.收货时当场验货并拍照留证；2.在签收单上注明损坏情况；3.保留原包装和损坏物品；4.48小时内联系物流公司客服提交索赔申请；5.提供照片、签收单等证据材料；6.等待审核，一般7-15个工作日处理完毕。赔偿标准按实际价值或运费3倍计算。', '索赔流程', NOW()),
('冷链物流操作规范', '冷链物流要求：1.运输温度2-8度（药品）、0-4度（食品）；2.全程温度监控，每30分钟记录一次；3.使用专用冷链箱和冰袋；4.装卸时间不超过15分钟；5.到达后立即存入冷库；6.温度异常立即预警并处理。', '冷链物流', NOW()),
('运输方式选择指南', '运输方式选择建议：1.同城小件：快递配送（经济快捷）；2.省内中件：零担物流（性价比高）；3.跨省大件：整车运输（时效可控）；4.贵重物品：专车护送（安全可靠）；5.冷链货物：冷链专线（保障品质）；6.紧急货物：航空快运（时效最快）。', '运输方式', NOW());
