#!/bin/bash

echo "=========================================="
echo "宿舍分配助手系统启动脚本"
echo "=========================================="

# 检查Java版本
echo "检查Java版本..."
java -version

# 检查Maven
echo "检查Maven..."
./mvnw --version

# 启动系统
echo "启动宿舍分配助手系统..."
echo "系统将在 http://localhost:8081 启动"
echo ""
echo "默认管理员账户："
echo "用户名: root"
echo "密码: 123456"
echo ""
echo "按 Ctrl+C 停止系统"
echo "=========================================="

./mvnw spring-boot:run
