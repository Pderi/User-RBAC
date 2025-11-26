-- 更新admin用户的密码为admin123
UPDATE users
SET password = 'admin123'
WHERE username = 'admin';