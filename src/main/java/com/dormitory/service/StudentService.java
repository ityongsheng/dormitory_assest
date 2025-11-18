package com.dormitory.service;

import com.dormitory.dto.StudentFormDTO;
import com.dormitory.entity.Student;
import com.dormitory.repository.StudentRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@Transactional
public class StudentService {
    
    private static final Logger log = LoggerFactory.getLogger(StudentService.class);
    private final StudentRepository studentRepository;
    private final ObjectMapper objectMapper;
    
    public StudentService(StudentRepository studentRepository, ObjectMapper objectMapper) {
        this.studentRepository = studentRepository;
        this.objectMapper = objectMapper;
    }
    
    /**
     * 创建学生信息
     */
    public Student createStudent(StudentFormDTO formDTO) {
        // 检查学号是否已存在
        if (studentRepository.findByStudentNumber(formDTO.getStudentNumber()).isPresent()) {
            throw new IllegalArgumentException("学号已存在: " + formDTO.getStudentNumber());
        }
        
        Student student = new Student();
        student.setName(formDTO.getName());
        student.setStudentNumber(formDTO.getStudentNumber());
        student.setGender(formDTO.getGender());
        student.setClassName(formDTO.getClassName());
        student.setPhone(formDTO.getPhone());
        student.setEmail(formDTO.getEmail());
        student.setSleepSchedule(formDTO.getSleepSchedule());
        student.setGamingPreference(formDTO.getGamingPreference());
        student.setBathingFrequency(formDTO.getBathingFrequency());
        student.setsportPreference(formDTO.getSportPreference());
        student.setPhotographyPreference(formDTO.getPhotographyPreference());
        student.setAdditionalInfo(formDTO.getAdditionalInfo());
        
        // 将兴趣爱好列表转换为JSON字符串
        if (formDTO.getInterests() != null && !formDTO.getInterests().isEmpty()) {
            try {
                student.setInterests(objectMapper.writeValueAsString(formDTO.getInterests()));
            } catch (JsonProcessingException e) {
                log.error("转换兴趣爱好为JSON失败", e);
                student.setInterests("[]");
            }
        } else {
            student.setInterests("[]");
        }
        
        return studentRepository.save(student);
    }
    
    /**
     * 更新学生信息
     */
    public Student updateStudent(Long id, StudentFormDTO formDTO) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在: " + id));
        
        // 检查学号是否被其他学生使用
        Optional<Student> existingStudent = studentRepository.findByStudentNumber(formDTO.getStudentNumber());
        if (existingStudent.isPresent() && !existingStudent.get().getId().equals(id)) {
            throw new IllegalArgumentException("学号已被其他学生使用: " + formDTO.getStudentNumber());
        }
        
        student.setName(formDTO.getName());
        student.setStudentNumber(formDTO.getStudentNumber());
        student.setGender(formDTO.getGender());
        student.setClassName(formDTO.getClassName());
        student.setPhone(formDTO.getPhone());
        student.setEmail(formDTO.getEmail());
        student.setSleepSchedule(formDTO.getSleepSchedule());
        student.setGamingPreference(formDTO.getGamingPreference());
        student.setBathingFrequency(formDTO.getBathingFrequency());
        student.setsportPreference(formDTO.getSportPreference());
        student.setPhotographyPreference(formDTO.getPhotographyPreference());
        student.setAdditionalInfo(formDTO.getAdditionalInfo());
        
        // 更新兴趣爱好
        if (formDTO.getInterests() != null && !formDTO.getInterests().isEmpty()) {
            try {
                student.setInterests(objectMapper.writeValueAsString(formDTO.getInterests()));
            } catch (JsonProcessingException e) {
                log.error("转换兴趣爱好为JSON失败", e);
                student.setInterests("[]");
            }
        } else {
            student.setInterests("[]");
        }
        
        return studentRepository.save(student);
    }
    
    /**
     * 根据ID获取学生信息
     */
    @Transactional(readOnly = true)
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }
    
    /**
     * 根据学号获取学生信息
     */
    @Transactional(readOnly = true)
    public Optional<Student> getStudentByStudentNumber(String studentNumber) {
        return studentRepository.findByStudentNumber(studentNumber);
    }
    
    /**
     * 获取所有学生
     */
    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
    
    /**
     * 根据班级获取学生列表
     */
    @Transactional(readOnly = true)
    public List<Student> getStudentsByClass(String className) {
        return studentRepository.findByClassName(className);
    }
    
    /**
     * 根据班级和性别获取学生列表
     */
    @Transactional(readOnly = true)
    public List<Student> getStudentsByClassAndGender(String className, Student.Gender gender) {
        return studentRepository.findByClassNameAndGender(className, gender);
    }
    
    /**
     * 获取未分配的学生
     */
    @Transactional(readOnly = true)
    public List<Student> getUnassignedStudents() {
        return studentRepository.findUnassignedStudents();
    }
    
    /**
     * 根据班级获取未分配的学生
     */
    @Transactional(readOnly = true)
    public List<Student> getUnassignedStudentsByClass(String className) {
        return studentRepository.findUnassignedStudentsByClass(className);
    }
    
    /**
     * 根据班级和性别获取未分配的学生
     */
    @Transactional(readOnly = true)
    public List<Student> getUnassignedStudentsByClassAndGender(String className, Student.Gender gender) {
        return studentRepository.findUnassignedStudentsByClassAndGender(className, gender);
    }
    
    /**
     * 删除学生
     */
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在: " + id));
        
        // 如果学生已分配宿舍，需要先从宿舍中移除
        if (student.getAssignedDormitory() != null) {
            student.getAssignedDormitory().removeStudent(student);
        }
        
        studentRepository.delete(student);
    }
    
    /**
     * 统计班级学生数量
     */
    @Transactional(readOnly = true)
    public Long countStudentsByClass(String className) {
        return studentRepository.countByClassName(className);
    }
    
    /**
     * 统计班级已分配学生数量
     */
    @Transactional(readOnly = true)
    public Long countAssignedStudentsByClass(String className) {
        return studentRepository.countAssignedStudentsByClassName(className);
    }
    
    /**
     * 根据兴趣爱好查找相似学生
     */
    @Transactional(readOnly = true)
    public List<Student> findSimilarStudentsByInterest(String interest, Student.Gender gender) {
        return studentRepository.findSimilarStudentsByInterest(interest, gender);
    }
    
    /**
     * 从CSV文件批量导入用户信息
     * CSV格式：姓名,学号,密码（身份证号）,班级
     */
    @Transactional
    public Map<String, Object> importUsersFromCsv(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        List<String> successList = new ArrayList<>();
        List<String> failureList = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                // 跳过空行和标题行
                if (line.trim().isEmpty() || lineNumber == 1) {
                    continue;
                }
                
                try {
                    // 解析CSV行
                    String[] fields = parseCsvLine(line);
                    
                    if (fields.length < 4) {
                        failureList.add("第" + lineNumber + "行: 数据格式不正确，需要姓名、学号、密码、班级四列");
                        failureCount++;
                        continue;
                    }
                    
                    String name = fields[0].trim();
                    String studentNumber = fields[1].trim();
                    String password = fields[2].trim();
                    String className = fields[3].trim();
                    
                    // 验证必填字段
                    if (name.isEmpty() || studentNumber.isEmpty() || password.isEmpty() || className.isEmpty()) {
                        failureList.add("第" + lineNumber + "行: 姓名、学号、密码、班级不能为空");
                        failureCount++;
                        continue;
                    }
                    
                    // 检查学号是否已存在
                    if (studentRepository.findByStudentNumber(studentNumber).isPresent()) {
                        failureList.add("第" + lineNumber + "行: 学号已存在 - " + studentNumber);
                        failureCount++;
                        continue;
                    }
                    
                    // 创建学生对象（用户）
                    Student student = new Student();
                    student.setName(name);
                    student.setStudentNumber(studentNumber);
                    student.setPassword(password); // 存储身份证号作为密码
                    student.setGender(Student.Gender.MALE); // 默认性别，后续可以手动调整
                    student.setClassName(className); // 从CSV导入的班级
                    student.setAssignmentStatus(Student.AssignmentStatus.PENDING);
                    student.setInterests("[]"); // 默认空兴趣爱好
                    
                    // 保存学生
                    studentRepository.save(student);
                    successList.add("第" + lineNumber + "行: " + name + " (" + studentNumber + ") - " + className);
                    successCount++;
                    
                    log.info("成功导入用户: {} - {} - {}", name, studentNumber, className);
                    
                } catch (Exception e) {
                    failureList.add("第" + lineNumber + "行: 处理失败 - " + e.getMessage());
                    failureCount++;
                    log.error("处理第{}行数据失败: {}", lineNumber, e.getMessage());
                }
            }
            
        } catch (Exception e) {
            log.error("读取CSV文件失败", e);
            throw new RuntimeException("读取CSV文件失败: " + e.getMessage());
        }
        
        result.put("success", true);
        result.put("successCount", successCount);
        result.put("failureCount", failureCount);
        result.put("successList", successList);
        result.put("failureList", failureList);
        result.put("message", String.format("导入完成！成功: %d条，失败: %d条", successCount, failureCount));
        
        return result;
    }
    
    /**
     * 解析CSV行，处理逗号分隔的值
     */
    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        
        fields.add(currentField.toString());
        return fields.toArray(new String[0]);
    }
}
