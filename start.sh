#!/bin/bash

echo "=========================================="
echo "会员储值系统 - 启动脚本"
echo "=========================================="

# 清理端口
echo "清理端口..."
lsof -ti:8004 | xargs kill -9 2>/dev/null
lsof -ti:3004 | xargs kill -9 2>/dev/null

# 后端目录
cd backend

# 检查Maven
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到Maven，请先安装Maven"
    exit 1
fi

# 编译并启动后端
echo "编译后端..."
mvn clean compile -q

echo "启动后端服务 (端口: 8004)..."
mvn spring-boot:run &
BACKEND_PID=$!

# 等待后端启动
sleep 15

# 前端目录
cd ../frontend

# 检查Node.js和npm
if ! command -v npm &> /dev/null; then
    echo "错误: 未找到npm，请先安装Node.js"
    exit 1
fi

# 安装依赖并启动前端
echo "安装前端依赖..."
npm install

echo "启动前端服务 (端口: 3004)..."
npm run dev
