#!/bin/bash

echo "为所有服务类添加日志记录器..."

# 为所有服务类添加日志记录器
for file in src/main/java/com/dormitory/service/*.java; do
    echo "处理 $file"
    # 在@Service后添加日志记录器
    sed -i '' '/@Service/a\
    private static final Logger log = LoggerFactory.getLogger('"$(basename "$file" .java)"'.class);' "$file"
done

# 为所有控制器类添加日志记录器
for file in src/main/java/com/dormitory/controller/*.java; do
    echo "处理 $file"
    # 在类声明后添加日志记录器
    sed -i '' '/public class/a\
    private static final Logger log = LoggerFactory.getLogger('"$(basename "$file" .java)"'.class);' "$file"
done

# 为配置类添加日志记录器
for file in src/main/java/com/dormitory/config/*.java; do
    echo "处理 $file"
    # 在类声明后添加日志记录器
    sed -i '' '/public class/a\
    private static final Logger log = LoggerFactory.getLogger('"$(basename "$file" .java)"'.class);' "$file"
done

echo "日志记录器添加完成！"

