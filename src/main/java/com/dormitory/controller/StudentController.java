package com.dormitory.controller;

import com.dormitory.dto.StudentFormDTO;
import com.dormitory.entity.Student;
import com.dormitory.service.StudentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {
    
    private static final Logger log = LoggerFactory.getLogger(StudentController.class);
    private final StudentService studentService;
    
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }
    
    /**
     * 创建学生信息
     */
    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody StudentFormDTO formDTO) {
        try {
            Student student = studentService.createStudent(formDTO);
            log.info("创建学生成功: {}", student.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(student);
        } catch (IllegalArgumentException e) {
            log.warn("创建学生失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("创建学生异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 更新学生信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN') or hasRole('ROOT')")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentFormDTO formDTO) {
        try {
            Student student = studentService.updateStudent(id, formDTO);
            log.info("更新学生成功: {}", student.getName());
            return ResponseEntity.ok(student);
        } catch (IllegalArgumentException e) {
            log.warn("更新学生失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("更新学生异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 根据ID获取学生信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Optional<Student> student = studentService.getStudentById(id);
        return student.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 根据学号获取学生信息
     */
    @GetMapping("/by-student-number/{studentNumber}")
    public ResponseEntity<Student> getStudentByStudentNumber(@PathVariable String studentNumber) {
        Optional<Student> student = studentService.getStudentByStudentNumber(studentNumber);
        return student.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 获取所有学生
     */
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }
    
    /**
     * 根据班级获取学生列表
     */
    @GetMapping("/by-class/{className}")
    public ResponseEntity<List<Student>> getStudentsByClass(@PathVariable String className) {
        List<Student> students = studentService.getStudentsByClass(className);
        return ResponseEntity.ok(students);
    }
    
    /**
     * 根据班级和性别获取学生列表
     */
    @GetMapping("/by-class-and-gender")
    public ResponseEntity<List<Student>> getStudentsByClassAndGender(
            @RequestParam String className,
            @RequestParam Student.Gender gender) {
        List<Student> students = studentService.getStudentsByClassAndGender(className, gender);
        return ResponseEntity.ok(students);
    }
    
    /**
     * 获取未分配的学生
     */
    @GetMapping("/unassigned")
    public ResponseEntity<List<Student>> getUnassignedStudents() {
        List<Student> students = studentService.getUnassignedStudents();
        return ResponseEntity.ok(students);
    }
    
    /**
     * 根据班级获取未分配的学生
     */
    @GetMapping("/unassigned/by-class/{className}")
    public ResponseEntity<List<Student>> getUnassignedStudentsByClass(@PathVariable String className) {
        List<Student> students = studentService.getUnassignedStudentsByClass(className);
        return ResponseEntity.ok(students);
    }
    
    /**
     * 根据班级和性别获取未分配的学生
     */
    @GetMapping("/unassigned/by-class-and-gender")
    public ResponseEntity<List<Student>> getUnassignedStudentsByClassAndGender(
            @RequestParam String className,
            @RequestParam Student.Gender gender) {
        List<Student> students = studentService.getUnassignedStudentsByClassAndGender(className, gender);
        return ResponseEntity.ok(students);
    }
    
    /**
     * 删除学生
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ROOT')")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            log.info("删除学生成功: {}", id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.warn("删除学生失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("删除学生异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 统计班级学生数量
     */
    @GetMapping("/count/by-class/{className}")
    public ResponseEntity<Long> countStudentsByClass(@PathVariable String className) {
        Long count = studentService.countStudentsByClass(className);
        return ResponseEntity.ok(count);
    }
    
    /**
     * 统计班级已分配学生数量
     */
    @GetMapping("/count/assigned/by-class/{className}")
    public ResponseEntity<Long> countAssignedStudentsByClass(@PathVariable String className) {
        Long count = studentService.countAssignedStudentsByClass(className);
        return ResponseEntity.ok(count);
    }
    
    /**
     * 根据兴趣爱好查找相似学生
     */
    @GetMapping("/similar-by-interest")
    public ResponseEntity<List<Student>> findSimilarStudentsByInterest(
            @RequestParam String interest,
            @RequestParam Student.Gender gender) {
        List<Student> students = studentService.findSimilarStudentsByInterest(interest, gender);
        return ResponseEntity.ok(students);
    }
    
    /**
     * 获取学生信息收集表单的选项数据
     */
    @GetMapping("/form-options")
    public ResponseEntity<Map<String, Object>> getFormOptions() {
        Map<String, Object> options = new java.util.HashMap<>();
        
        // 睡觉时间选项
        options.put("sleepSchedules", Student.SleepSchedule.values());
        
        // 游戏偏好选项
        options.put("gamingPreferences", Student.GamingPreference.values());
        
        // 洗澡频率选项
        options.put("bathingFrequencies", Student.BathingFrequency.values());
        
        // 篮球偏好选项
        options.put("sportPreferences", Student.sportPreference.values());
        
        // 摄影偏好选项
        options.put("photographyPreferences", Student.PhotographyPreference.values());
        
        // 性别选项
        options.put("genders", Student.Gender.values());
        
        return ResponseEntity.ok(options);
    }
    
    /**
     * 批量导入用户信息（CSV格式）
     * CSV格式：姓名,学号,密码（身份证号）,班级
     */
    @PostMapping("/import-csv")
    public ResponseEntity<Map<String, Object>> importUsersFromCsv(@RequestParam("file") MultipartFile file) {
        try {
            log.info("开始批量导入学生信息，文件大小: {} bytes", file.getSize());
            
            if (file.isEmpty()) {
                log.warn("上传的文件为空");
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "文件不能为空"));
            }
            
            if (!file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
                log.warn("文件格式不正确: {}", file.getOriginalFilename());
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "只支持CSV格式文件"));
            }
            
            Map<String, Object> result = studentService.importUsersFromCsv(file);
            log.info("批量导入完成，成功: {}, 失败: {}", result.get("successCount"), result.get("failureCount"));
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("批量导入学生信息异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "导入失败: " + e.getMessage()));
        }
    }
}
