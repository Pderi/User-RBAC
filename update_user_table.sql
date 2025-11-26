-- 更新用户表结构，使邮箱字段可以为空
USE rbac_system;
-- 修改邮箱字段，移除NOT NULL约束
ALTER TABLE users
MODIFY COLUMN email VARCHAR(100) UNIQUE COMMENT '邮箱';
-- 确保real_name字段有NOT NULL约束
ALTER TABLE users
MODIFY COLUMN real_name VARCHAR(50) NOT NULL COMMENT '真实姓名';