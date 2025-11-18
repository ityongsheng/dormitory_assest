#!/bin/bash

echo "启动宿舍分配助手系统..."

# 设置Java环境
export JAVA_HOME=/Users/liyongsheng/Library/Java/JavaVirtualMachines/openjdk-24.0.1/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH

echo "Java版本:"
java -version

echo "开始编译项目..."
./mvnw clean compile -DskipTests

if [ $? -eq 0 ]; then
    echo "编译成功，启动应用..."
    ./mvnw spring-boot:run -DskipTests
else
    echo "编译失败，请检查错误信息"
    exit 1
fi

