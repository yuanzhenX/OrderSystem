-- ============================================================
-- 数据库性能优化索引
-- 针对 board_demo 项目的高频查询路径补充索引
-- 执行前请确保表已存在，按需在 MySQL 中执行
-- ============================================================

-- orders 表：按顾客 ID 查询历史订单（高频查询）
CREATE INDEX IF NOT EXISTS idx_orders_customer_id
    ON orders (customer_id);

-- orders 表：按订单状态过滤（商家管理台高频查询）
CREATE INDEX IF NOT EXISTS idx_orders_status
    ON orders (status);

-- orders 表：按订单号查询（唯一业务键查询）
-- 注意：如果 order_number 已是 UNIQUE，该索引已自动存在，可跳过
CREATE INDEX IF NOT EXISTS idx_orders_order_number
    ON orders (order_number);

-- food 表：按菜品类型过滤（分类展示高频查询）
CREATE INDEX IF NOT EXISTS idx_food_type
    ON food (type);

-- food 表：按上架状态过滤（所有展示查询都带 available=true 条件）
CREATE INDEX IF NOT EXISTS idx_food_available
    ON food (available);

-- food 表：type + available 联合索引（覆盖分类+上架联合过滤场景）
CREATE INDEX IF NOT EXISTS idx_food_type_available
    ON food (type, available);

-- delivery_person 表：user_id 已是 PK（通过 @MapsId），无需额外索引

-- ============================================================
-- 说明：
-- 1. MySQL 5.7 及以下不支持 CREATE INDEX IF NOT EXISTS，请改用：
--    CREATE INDEX idx_name ON table (column);
-- 2. 建议在低峰期执行，大表加索引会有短暂锁表
-- ============================================================
