#!/bin/bash

echo "为所有类添加Logger导入..."

# 为所有需要日志的类添加import
for file in src/main/java/com/dormitory/controller/*.java src/main/java/com/dormitory/service/*.java src/main/java/com/dormitory/config/*.java; do
    if grep -q "LoggerFactory.getLogger" "$file" && ! grep -q "import org.slf4j.Logger" "$file"; then
        echo "为 $file 添加Logger导入"
        sed -i '' '/import org.springframework/a\
import org.slf4j.Logger;\
import org.slf4j.LoggerFactory;' "$file"
    fi
done

echo "Logger导入添加完成！"

