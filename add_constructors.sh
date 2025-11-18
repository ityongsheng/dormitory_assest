#!/bin/bash

echo "为所有类添加构造函数..."

# 为DormitoryController添加构造函数
echo "处理 DormitoryController..."
if ! grep -q "public DormitoryController" src/main/java/com/dormitory/controller/DormitoryController.java; then
    sed -i '' '/private final DormitoryService dormitoryService;/a\
    \
    public DormitoryController(DormitoryService dormitoryService) {\
        this.dormitoryService = dormitoryService;\
    }' src/main/java/com/dormitory/controller/DormitoryController.java
fi

# 为AssignmentController添加构造函数
echo "处理 AssignmentController..."
if ! grep -q "public AssignmentController" src/main/java/com/dormitory/controller/AssignmentController.java; then
    sed -i '' '/private final DormitoryAssignmentService assignmentService;/a\
    \
    public AssignmentController(DormitoryAssignmentService assignmentService) {\
        this.assignmentService = assignmentService;\
    }' src/main/java/com/dormitory/controller/AssignmentController.java
fi

# 为DormitoryAssignmentService添加构造函数
echo "处理 DormitoryAssignmentService..."
if ! grep -q "public DormitoryAssignmentService" src/main/java/com/dormitory/service/DormitoryAssignmentService.java; then
    sed -i '' '/private final AiAnalysisService aiAnalysisService;/a\
    \
    public DormitoryAssignmentService(StudentRepository studentRepository, DormitoryRepository dormitoryRepository, AiAnalysisService aiAnalysisService) {\
        this.studentRepository = studentRepository;\
        this.dormitoryRepository = dormitoryRepository;\
        this.aiAnalysisService = aiAnalysisService;\
    }' src/main/java/com/dormitory/service/DormitoryAssignmentService.java
fi

# 为DormitoryService添加构造函数
echo "处理 DormitoryService..."
if ! grep -q "public DormitoryService" src/main/java/com/dormitory/service/DormitoryService.java; then
    sed -i '' '/private final DormitoryRepository dormitoryRepository;/a\
    \
    public DormitoryService(DormitoryRepository dormitoryRepository) {\
        this.dormitoryRepository = dormitoryRepository;\
    }' src/main/java/com/dormitory/service/DormitoryService.java
fi

# 为ExportService添加构造函数
echo "处理 ExportService..."
if ! grep -q "public ExportService" src/main/java/com/dormitory/service/ExportService.java; then
    sed -i '' '/private final ObjectMapper objectMapper;/a\
    \
    public ExportService(StudentRepository studentRepository, AssignmentResultRepository assignmentResultRepository, ObjectMapper objectMapper) {\
        this.studentRepository = studentRepository;\
        this.assignmentResultRepository = assignmentResultRepository;\
        this.objectMapper = objectMapper;\
    }' src/main/java/com/dormitory/service/ExportService.java
fi

# 为DataInitializer添加构造函数
echo "处理 DataInitializer..."
if ! grep -q "public DataInitializer" src/main/java/com/dormitory/config/DataInitializer.java; then
    sed -i '' '/private final DormitoryService dormitoryService;/a\
    \
    public DataInitializer(StudentRepository studentRepository, DormitoryRepository dormitoryRepository, DormitoryService dormitoryService) {\
        this.studentRepository = studentRepository;\
        this.dormitoryRepository = dormitoryRepository;\
        this.dormitoryService = dormitoryService;\
    }' src/main/java/com/dormitory/config/DataInitializer.java
fi

echo "构造函数添加完成！"
