# 宿舍分配助手系统

一个基于Spring Boot 3和智能算法的宿舍分配系统，能够根据学生的兴趣爱好、生活习惯等信息进行智能宿舍分配。

## 功能特性

### 🎯 核心功能
- **学生信息收集**: 收集学生的基本信息、生活习惯、兴趣爱好等
- **智能宿舍分配**: 基于兼容性算法进行宿舍分配
- **AI智能分析**: 集成大模型API进行分配结果分析
- **数据导出**: 支持Excel格式的数据导出
- **管理后台**: 完整的管理界面，支持学生、宿舍、分配结果管理

### 📊 分配算法
系统采用多维度兼容性算法，考虑以下因素：
- 睡觉时间偏好（早睡早起/晚睡晚起/灵活调整）
- 游戏偏好（重度玩家/休闲玩家/不玩游戏）
- 洗澡频率（每天/隔天/每周/不规律）
- 篮球偏好（热爱/喜欢/一般/不喜欢）
- 摄影偏好（专业/爱好/偶尔/不感兴趣）
- 其他兴趣爱好匹配度

- 

## 技术栈

### 后端
- **Spring Boot 3.2.0**: 主框架
- **Spring Data JPA**: 数据访问层
- **H2 Database**: 开发数据库（可配置MySQL）
- **Apache POI**: Excel文件处理
- **Jackson**: JSON处理
- **Lombok**: 代码简化

### 前端
- **HTML5 + CSS3**: 页面结构
- **Bootstrap 5**: UI框架
- **Font Awesome**: 图标库
- **Vanilla JavaScript**: 交互逻辑

## 快速开始

### 环境要求
- Java 17+
- Maven 3.6+
- 现代浏览器（Chrome、Firefox、Safari、Edge）

### 安装步骤

1. **克隆项目**
```bash
git clone <repository-url>
cd dormitory_assistant
```

2. **配置数据库**（可选）
默认使用H2内存数据库，如需使用MySQL，请修改`application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/dormitory_assistant
    username: your_username
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

3. **配置AI API**（可选）
如需使用AI分析功能，请在`application.yml`中配置：
```yaml
ai:
  model:
    api-key: your-api-key
    base-url: https://api.openai.com/v1
    model-name: gpt-3.5-turbo
```

4. **启动应用**
```bash
mvn spring-boot:run
```

5. **访问系统**
打开浏览器访问：http://localhost:8080

## 使用指南

### 学生信息登记
1. 访问系统首页
2. 填写学生基本信息（姓名、学号、性别、班级）
3. 填写生活习惯信息（睡觉时间、洗澡频率等）
4. 填写兴趣爱好信息
5. 提交表单

### 宿舍管理
1. 进入管理后台
2. 点击"宿舍管理"标签
3. 添加宿舍信息（宿舍楼、宿舍号、性别、容量）
4. 查看宿舍使用统计

### 执行宿舍分配
1. 进入管理后台
2. 点击"宿舍分配"标签
3. 填写分配参数：
   - 批次名称
   - 班级名称
   - 性别
   - 可用宿舍号（可选）
   - 是否启用AI分析
4. 点击"开始分配"

### 查看分配结果
1. 进入管理后台
2. 点击"分配结果"标签
3. 查看分配历史
4. 导出Excel报告

## API接口

### 学生管理
- `POST /api/students` - 创建学生
- `GET /api/students` - 获取所有学生
- `GET /api/students/{id}` - 获取学生详情
- `PUT /api/students/{id}` - 更新学生信息
- `DELETE /api/students/{id}` - 删除学生

### 宿舍管理
- `POST /api/dormitories` - 创建宿舍
- `GET /api/dormitories` - 获取所有宿舍
- `GET /api/dormitories/available` - 获取可用宿舍
- `PUT /api/dormitories/{id}` - 更新宿舍信息
- `DELETE /api/dormitories/{id}` - 删除宿舍

### 宿舍分配
- `POST /api/assignments/perform` - 执行分配
- `GET /api/assignments/results` - 获取分配结果
- `GET /api/assignments/results/{id}` - 获取分配详情

### 数据导出
- `GET /api/export/students/excel` - 导出学生信息
- `GET /api/export/assignment-results/{id}/excel` - 导出分配结果
- `GET /api/export/all-assignment-results/excel` - 导出所有分配结果

## 配置说明

### 数据库配置
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb  # H2内存数据库
    # url: jdbc:mysql://localhost:3306/dormitory_assistant  # MySQL
    username: sa
    password: password
  jpa:
    hibernate:
      ddl-auto: create-drop  # 开发环境，生产环境建议使用update
```

### AI模型配置
```yaml
ai:
  model:
    api-key: ${AI_API_KEY:your-api-key-here}
    base-url: ${AI_BASE_URL:https://api.openai.com/v1}
    model-name: ${AI_MODEL_NAME:gpt-3.5-turbo}
```

## 部署说明

### 开发环境
```bash
mvn spring-boot:run
```

### 生产环境
1. **打包应用**
```bash
mvn clean package
```

2. **运行JAR文件**
```bash
java -jar target/dormitory-assistant-1.0.0.jar
```

3. **Docker部署**（可选）
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/dormitory-assistant-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 扩展功能

### 自定义分配算法
可以在`DormitoryAssignmentService`中修改`calculateCompatibility`方法来自定义兼容性计算逻辑。

### 添加新的学生属性
1. 在`Student`实体中添加新字段
2. 更新`StudentFormDTO`
3. 修改前端表单
4. 更新兼容性计算算法

### 集成其他AI服务
修改`AiAnalysisService`中的`callAiApi`方法来适配其他AI服务提供商。

## 常见问题

### Q: 如何修改宿舍容量？
A: 在宿舍管理页面编辑宿舍信息，或直接修改数据库中的`capacity`字段。

### Q: AI分析功能如何使用？
A: 需要在`application.yml`中配置有效的AI API密钥，然后在分配时勾选"启用AI智能分析"。

### Q: 如何备份数据？
A: 使用数据导出功能导出Excel文件，或直接备份数据库文件。

### Q: 支持多少学生？
A: 理论上无限制，但建议单次分配不超过1000名学生以确保性能。

## 贡献指南

1. Fork项目
2. 创建功能分支
3. 提交更改
4. 推送到分支
5. 创建Pull Request

## 许可证

MIT License

## 联系方式

如有问题或建议，请通过以下方式联系：
- 提交Issue
- 发送邮件至：[your-email@example.com]

---

**注意**: 这是一个演示项目，生产环境使用前请进行充分测试和安全评估。
