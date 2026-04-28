DROP DATABASE food_ordering;
-- 创建数据库
CREATE DATABASE IF NOT EXISTS food_ordering;
USE food_ordering;

-- 菜品表
CREATE TABLE food (
                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                      name VARCHAR(100) NOT NULL,
                      price DECIMAL(10, 2) NOT NULL,
                      description TEXT,
                      image VARCHAR(255)
);


-- 订单表
CREATE TABLE `orders` (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         order_number VARCHAR(50) NOT NULL UNIQUE,
                         create_time TIMESTAMP NOT NULL,
                         total_price DECIMAL(10, 2) NOT NULL,
                         status VARCHAR(20) NOT NULL
);

-- 订单商品项表
CREATE TABLE order_item (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            order_id BIGINT NOT NULL,
                            food_id BIGINT NOT NULL,
                            quantity INT NOT NULL,
                            subtotal DECIMAL(10, 2) NOT NULL,
                            FOREIGN KEY (order_id) REFERENCES `orders`(id) ON DELETE CASCADE,
                            FOREIGN KEY (food_id) REFERENCES food(id)
);


-- 添加菜品示例数据
INSERT INTO food (name, price, description, image) VALUES
                                                       ('宫保鸡丁', 38.00, '经典川菜，鸡肉嫩滑，花生酥脆', 'gongbao.jpg'),
                                                       ('鱼香肉丝', 32.00, '酸甜可口，下饭神器', 'yuxiang.jpg'),
                                                       ('麻婆豆腐', 18.00, '麻辣鲜香，豆腐嫩滑', 'mapo.jpg'),
                                                       ('糖醋排骨', 42.00, '酸甜开胃，肉质鲜嫩', 'tangcu.jpg'),
                                                       ('西湖醋鱼', 68.00, '杭州名菜，鱼肉鲜嫩', 'xihu.jpg');