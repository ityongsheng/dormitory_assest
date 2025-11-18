#!/bin/bash

echo "为所有类添加日志记录器..."

# 为ExportController添加日志记录器
echo "处理 ExportController..."
sed -i '' '/public class ExportController/a\
    private static final Logger log = LoggerFactory.getLogger(ExportController.class);' src/main/java/com/dormitory/controller/ExportController.java

# 为ExportService添加日志记录器
echo "处理 ExportService..."
sed -i '' '/public class ExportService/a\
    private static final Logger log = LoggerFactory.getLogger(ExportService.class);' src/main/java/com/dormitory/service/ExportService.java

# 为DormitoryAssignmentService添加日志记录器
echo "处理 DormitoryAssignmentService..."
sed -i '' '/public class DormitoryAssignmentService/a\
    private static final Logger log = LoggerFactory.getLogger(DormitoryAssignmentService.class);' src/main/java/com/dormitory/service/DormitoryAssignmentService.java

# 为DormitoryController添加日志记录器
echo "处理 DormitoryController..."
sed -i '' '/public class DormitoryController/a\
    private static final Logger log = LoggerFactory.getLogger(DormitoryController.class);' src/main/java/com/dormitory/controller/DormitoryController.java

# 为DormitoryService添加日志记录器
echo "处理 DormitoryService..."
sed -i '' '/public class DormitoryService/a\
    private static final Logger log = LoggerFactory.getLogger(DormitoryService.class);' src/main/java/com/dormitory/service/DormitoryService.java

# 为DataInitializer添加日志记录器
echo "处理 DataInitializer..."
sed -i '' '/public class DataInitializer/a\
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);' src/main/java/com/dormitory/config/DataInitializer.java

# 为AssignmentController添加日志记录器
echo "处理 AssignmentController..."
sed -i '' '/public class AssignmentController/a\
    private static final Logger log = LoggerFactory.getLogger(AssignmentController.class);' src/main/java/com/dormitory/controller/AssignmentController.java

echo "日志记录器添加完成！"

