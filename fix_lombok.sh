#!/bin/bash

echo "修复Lombok问题..."

# 修复所有服务类
for file in src/main/java/com/dormitory/service/*.java; do
    echo "修复 $file"
    sed -i '' 's/import lombok.RequiredArgsConstructor;//g' "$file"
    sed -i '' 's/import lombok.extern.slf4j.Slf4j;//g' "$file"
    sed -i '' 's/@RequiredArgsConstructor//g' "$file"
    sed -i '' 's/@Slf4j//g' "$file"
done

# 修复所有控制器类
for file in src/main/java/com/dormitory/controller/*.java; do
    echo "修复 $file"
    sed -i '' 's/import lombok.RequiredArgsConstructor;//g' "$file"
    sed -i '' 's/import lombok.extern.slf4j.Slf4j;//g' "$file"
    sed -i '' 's/@RequiredArgsConstructor//g' "$file"
    sed -i '' 's/@Slf4j//g' "$file"
done

# 修复配置类
for file in src/main/java/com/dormitory/config/*.java; do
    echo "修复 $file"
    sed -i '' 's/import lombok.RequiredArgsConstructor;//g' "$file"
    sed -i '' 's/import lombok.extern.slf4j.Slf4j;//g' "$file"
    sed -i '' 's/@RequiredArgsConstructor//g' "$file"
    sed -i '' 's/@Slf4j//g' "$file"
done

echo "Lombok修复完成！"

