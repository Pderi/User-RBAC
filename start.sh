#!/bin/bash

echo "启动用户权限管理系统..."

echo ""
echo "1. 启动后端服务..."
mvn spring-boot:run &
BACKEND_PID=$!

echo ""
echo "2. 等待后端启动完成..."
sleep 10

echo ""
echo "3. 启动前端服务..."
cd frontend
npm run dev &
FRONTEND_PID=$!

echo ""
echo "系统启动完成！"
echo "后端地址: http://localhost:8080"
echo "前端地址: http://localhost:3000"
echo "默认账户: admin / admin123"

# 等待用户按Ctrl+C退出
trap "kill $BACKEND_PID $FRONTEND_PID; exit" INT
wait
