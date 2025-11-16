-- 宠物领养系统数据库
DROP DATABASE IF EXISTS pet_adoption1;
CREATE DATABASE pet_adoption1 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pet_adoption1;

-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    email VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    real_name VARCHAR(50) COMMENT '真实姓名',
    id_card VARCHAR(18) COMMENT '身份证号',
    address VARCHAR(200) COMMENT '地址',
    avatar_url VARCHAR(200) COMMENT '头像链接',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    status TINYINT DEFAULT 1 COMMENT '状态 1-正常 0-禁用'
) COMMENT '用户表';

-- 管理员表
CREATE TABLE admin_users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '管理员用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(100) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) DEFAULT 'admin' COMMENT '角色',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    status TINYINT DEFAULT 1 COMMENT '状态 1-正常 0-禁用'
) COMMENT '管理员表';

-- 宠物表
CREATE TABLE pets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '宠物名字',
    type VARCHAR(20) NOT NULL COMMENT '宠物类型(猫/狗/其他)',
    breed VARCHAR(50) COMMENT '品种',
    age INT COMMENT '年龄(月)',
    gender TINYINT COMMENT '性别 1-雄性 0-雌性',
    color VARCHAR(50) COMMENT '颜色',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    health_status VARCHAR(50) COMMENT '健康状况',
    vaccination TINYINT DEFAULT 0 COMMENT '是否已疫苗 1-是 0-否',
    sterilization TINYINT DEFAULT 0 COMMENT '是否已绝育 1-是 0-否',
    description TEXT COMMENT '描述',
    photos TEXT COMMENT '照片链接(JSON数组)',
    location VARCHAR(100) COMMENT '所在地区',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_wechat VARCHAR(50) COMMENT '微信号',
    status TINYINT DEFAULT 1 COMMENT '状态 1-待领养 2-已预约 3-已领养 0-下架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by BIGINT COMMENT '发布者ID',
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_location (location)
) COMMENT '宠物表';

-- 领养申请表
CREATE TABLE adoption_applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    pet_id BIGINT NOT NULL COMMENT '宠物ID',
    user_id BIGINT NOT NULL COMMENT '申请人ID',
    applicant_name VARCHAR(50) NOT NULL COMMENT '申请人姓名',
    applicant_phone VARCHAR(20) NOT NULL COMMENT '申请人电话',
    applicant_wechat VARCHAR(50) COMMENT '申请人微信',
    applicant_address VARCHAR(200) COMMENT '申请人地址',
    experience TEXT COMMENT '养宠经验',
    reason TEXT COMMENT '领养原因',
    living_condition TEXT COMMENT '居住条件',
    family_members TEXT COMMENT '家庭成员情况',
    application_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    status TINYINT DEFAULT 0 COMMENT '状态 0-待审核 1-审核通过 2-审核拒绝 3-已完成领养',
    admin_remark TEXT COMMENT '管理员备注',
    review_time DATETIME COMMENT '审核时间',
    reviewed_by BIGINT COMMENT '审核管理员ID',
    FOREIGN KEY (pet_id) REFERENCES pets(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (reviewed_by) REFERENCES admin_users(id),
    INDEX idx_pet_id (pet_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) COMMENT '领养申请表';

-- 插入测试数据
-- 管理员数据
INSERT INTO admin_users (username, password, real_name, email, phone) VALUES 
('admin', '123456', '系统管理员', 'admin@petadoption.com', '13800138000');

-- 测试用户数据
INSERT INTO users (username, password, email, phone, real_name, address) VALUES 
('user1', '123456', 'user1@example.com', '13800138001', '张三', '北京市朝阳区'),
('user2', '123456', 'user2@example.com', '13800138002', '李四', '上海市浦东新区');

-- 测试宠物数据
INSERT INTO pets (name, type, breed, age, gender, color, weight, health_status, vaccination, sterilization, description, location, contact_phone, created_by) VALUES 
('小白', '猫', '英短', 12, 0, '白色', 3.5, '健康', 1, 1, '温顺可爱的小白猫，很亲人，适合家庭饲养', '北京市', '13800138001', 1),
('旺财', '狗', '金毛', 24, 1, '金色', 25.0, '健康', 1, 0, '活泼友善的金毛犬，喜欢运动，需要有院子的家庭', '上海市', '13800138002', 2),
('咪咪', '猫', '橘猫', 6, 0, '橘色', 2.8, '健康', 1, 0, '年幼的橘猫，非常活泼好动，食量大', '广州市', '13800138003', 1);
