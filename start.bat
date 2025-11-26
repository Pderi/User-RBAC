@echo off
echo 启动用户权限管理系统...

echo.
echo 1. 启动后端服务...
start "后端服务" cmd /k "mvn spring-boot:run"

echo.
echo 2. 等待后端启动完成...
timeout /t 10 /nobreak > nul

echo.
echo 3. 启动前端服务...
cd frontend
start "前端服务" cmd /k "npm run dev"

echo.
echo 系统启动完成！
echo 后端地址: http://localhost:8080
echo 前端地址: http://localhost:3000
echo 默认账户: admin / admin123

pause
