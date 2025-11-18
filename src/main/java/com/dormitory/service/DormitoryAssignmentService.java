package com.dormitory.service;

import com.dormitory.dto.AssignmentRequestDTO;
import com.dormitory.dto.AssignmentResultDTO;
import com.dormitory.entity.*;
import com.dormitory.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service


@Transactional
public class DormitoryAssignmentService {
    private static final Logger log = LoggerFactory.getLogger(DormitoryAssignmentService.class);    
    private final StudentRepository studentRepository;
    private final DormitoryRepository dormitoryRepository;
    private final AssignmentResultRepository assignmentResultRepository;
    private final AiAnalysisService aiAnalysisService;
    
    private final ObjectMapper objectMapper;
    
    public DormitoryAssignmentService(StudentRepository studentRepository, DormitoryRepository dormitoryRepository, 
                                      AssignmentResultRepository assignmentResultRepository, AiAnalysisService aiAnalysisService, 
                                      ObjectMapper objectMapper) {
        this.studentRepository = studentRepository;
        this.dormitoryRepository = dormitoryRepository;
        this.assignmentResultRepository = assignmentResultRepository;
        this.aiAnalysisService = aiAnalysisService;
        this.objectMapper = objectMapper;
    }
    
    /**
     * 执行宿舍分配
     */
    public AssignmentResultDTO performAssignment(AssignmentRequestDTO request) {
        log.info("开始执行宿舍分配，批次: {}, 班级: {}, 性别: {}", 
                request.getBatchName(), request.getClassName(), request.getGender());
        
        // 创建分配结果记录
        AssignmentResult assignmentResult = new AssignmentResult();
        assignmentResult.setBatchName(request.getBatchName());
        assignmentResult.setClassName(request.getClassName());
        assignmentResult.setGender(request.getGender());
        assignmentResult.setStatus(AssignmentResult.AssignmentStatus.PROCESSING);
        assignmentResult = assignmentResultRepository.save(assignmentResult);
        
        try {
            // 获取待分配的学生
            List<Student> students = studentRepository.findUnassignedStudentsByClassAndGender(
                    request.getClassName(), request.getGender());
            
            if (students.isEmpty()) {
                throw new IllegalArgumentException("没有找到待分配的学生");
            }
            
            // 获取可用的宿舍
            List<Dormitory> availableDormitories = getAvailableDormitories(request.getAvailableDormitories(), request.getGender());
            
            if (availableDormitories.isEmpty()) {
                throw new IllegalArgumentException("没有找到可用的宿舍");
            }
            
            // 执行智能分配
            Map<Dormitory, List<Student>> assignments = performIntelligentAssignment(students, availableDormitories);
            
            // 保存分配结果
            saveAssignments(assignments);
            
            // 生成分配详情
            String assignmentDetails = generateAssignmentDetails(assignments);
            assignmentResult.setAssignmentDetails(assignmentDetails);
            
            // 如果启用AI分析，进行智能分析
            if (request.isUseAiAnalysis()) {
                String aiAnalysis = aiAnalysisService.analyzeAssignments(assignments, request.getAiPrompt());
                assignmentResult.setAiAnalysis(aiAnalysis);
            }
            
            assignmentResult.setStatus(AssignmentResult.AssignmentStatus.COMPLETED);
            assignmentResult = assignmentResultRepository.save(assignmentResult);
            
            log.info("宿舍分配完成，批次: {}, 分配了 {} 个宿舍", 
                    request.getBatchName(), assignments.size());
            
            return convertToDTO(assignmentResult, assignments);
            
        } catch (Exception e) {
            log.error("宿舍分配失败", e);
            assignmentResult.setStatus(AssignmentResult.AssignmentStatus.FAILED);
            assignmentResultRepository.save(assignmentResult);
            throw new RuntimeException("宿舍分配失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 执行智能分配算法
     */
    private Map<Dormitory, List<Student>> performIntelligentAssignment(List<Student> students, List<Dormitory> dormitories) {
        Map<Dormitory, List<Student>> assignments = new HashMap<>();
        
        // 按兼容性对学生进行分组
        List<List<Student>> studentGroups = groupStudentsByCompatibility(students);
        
        // 为每个宿舍分配学生
        int dormitoryIndex = 0;
        for (List<Student> group : studentGroups) {
            while (!group.isEmpty() && dormitoryIndex < dormitories.size()) {
                Dormitory dormitory = dormitories.get(dormitoryIndex);
                List<Student> assignedStudents = new ArrayList<>();
                
                // 为当前宿舍分配学生
                Iterator<Student> iterator = group.iterator();
                while (iterator.hasNext() && assignedStudents.size() < dormitory.getCapacity()) {
                    Student student = iterator.next();
                    assignedStudents.add(student);
                    iterator.remove();
                }
                
                if (!assignedStudents.isEmpty()) {
                    assignments.put(dormitory, assignedStudents);
                }
                
                // 如果当前宿舍已满，移动到下一个宿舍
                if (assignedStudents.size() >= dormitory.getCapacity()) {
                    dormitoryIndex++;
                }
            }
        }
        
        return assignments;
    }
    
    /**
     * 根据兼容性对学生进行分组
     */
    private List<List<Student>> groupStudentsByCompatibility(List<Student> students) {
        List<List<Student>> groups = new ArrayList<>();
        List<Student> remainingStudents = new ArrayList<>(students);
        
        while (!remainingStudents.isEmpty()) {
            List<Student> currentGroup = new ArrayList<>();
            Student firstStudent = remainingStudents.remove(0);
            currentGroup.add(firstStudent);
            
            // 寻找与第一个学生兼容的其他学生
            Iterator<Student> iterator = remainingStudents.iterator();
            while (iterator.hasNext() && currentGroup.size() < 7) { // 7人寝室
                Student candidate = iterator.next();
                if (calculateCompatibility(firstStudent, candidate) > 0.6) { // 兼容性阈值
                    currentGroup.add(candidate);
                    iterator.remove();
                }
            }
            
            groups.add(currentGroup);
        }
        
        return groups;
    }
    
    /**
     * 计算两个学生的兼容性
     */
    private double calculateCompatibility(Student student1, Student student2) {
        double compatibility = 0.0;
        int factors = 0;
        
        // 睡觉时间兼容性
        if (student1.getSleepSchedule() != null && student2.getSleepSchedule() != null) {
            compatibility += calculateSleepCompatibility(student1.getSleepSchedule(), student2.getSleepSchedule());
            factors++;
        }
        
        // 游戏偏好兼容性
        if (student1.getGamingPreference() != null && student2.getGamingPreference() != null) {
            compatibility += calculateGamingCompatibility(student1.getGamingPreference(), student2.getGamingPreference());
            factors++;
        }
        
        // 洗澡频率兼容性
        if (student1.getBathingFrequency() != null && student2.getBathingFrequency() != null) {
            compatibility += calculateBathingCompatibility(student1.getBathingFrequency(), student2.getBathingFrequency());
            factors++;
        }
        
        // 篮球偏好兼容性
        if (student1.getsportPreference() != null && student2.getsportPreference() != null) {
            compatibility += calculateSportCompatibility(student1.getsportPreference(), student2.getsportPreference());
            factors++;
        }
        
        // 摄影偏好兼容性
        if (student1.getPhotographyPreference() != null && student2.getPhotographyPreference() != null) {
            compatibility += calculatePhotographyCompatibility(student1.getPhotographyPreference(), student2.getPhotographyPreference());
            factors++;
        }
        
        // 兴趣爱好兼容性
        compatibility += calculateInterestCompatibility(student1.getInterests(), student2.getInterests());
        factors++;
        
        return factors > 0 ? compatibility / factors : 0.0;
    }
    
    private double calculateSleepCompatibility(Student.SleepSchedule sleep1, Student.SleepSchedule sleep2) {
        if (sleep1 == sleep2) return 1.0;
        if ((sleep1 == Student.SleepSchedule.EARLY_BIRD && sleep2 == Student.SleepSchedule.NIGHT_OWL) ||
            (sleep1 == Student.SleepSchedule.NIGHT_OWL && sleep2 == Student.SleepSchedule.EARLY_BIRD)) {
            return 0.2; // 早睡早起和晚睡晚起不太兼容
        }
        return 0.7; // 其他组合中等兼容
    }
    
    private double calculateGamingCompatibility(Student.GamingPreference gaming1, Student.GamingPreference gaming2) {
        if (gaming1 == gaming2) return 1.0;
        if ((gaming1 == Student.GamingPreference.HEAVY_GAMER && gaming2 == Student.GamingPreference.NON_GAMER) ||
            (gaming1 == Student.GamingPreference.NON_GAMER && gaming2 == Student.GamingPreference.HEAVY_GAMER)) {
            return 0.3; // 重度游戏玩家和不玩游戏的不太兼容
        }
        return 0.8; // 其他组合较兼容
    }
    
    private double calculateBathingCompatibility(Student.BathingFrequency bathing1, Student.BathingFrequency bathing2) {
        if (bathing1 == bathing2) return 1.0;
        if ((bathing1 == Student.BathingFrequency.DAILY && bathing2 == Student.BathingFrequency.WEEKLY) ||
            (bathing1 == Student.BathingFrequency.WEEKLY && bathing2 == Student.BathingFrequency.DAILY)) {
            return 0.4; // 每天洗澡和每周洗澡不太兼容
        }
        return 0.7; // 其他组合中等兼容
    }
    
    private double calculateSportCompatibility(Student.sportPreference sport1, Student.sportPreference sport2) {
        if (sport1 == sport2) return 1.0;
        if ((sport1 == Student.sportPreference.LOVE && sport2 == Student.sportPreference.DISLIKE) ||
            (sport1 == Student.sportPreference.DISLIKE && sport2 == Student.sportPreference.LOVE)) {
            return 0.5; // 热爱和不喜欢运动的兼容性一般
        }
        return 0.8; // 其他组合较兼容
    }
    
    private double calculatePhotographyCompatibility(Student.PhotographyPreference photo1, Student.PhotographyPreference photo2) {
        if (photo1 == photo2) return 1.0;
        if ((photo1 == Student.PhotographyPreference.PROFESSIONAL && photo2 == Student.PhotographyPreference.NO_INTEREST) ||
            (photo1 == Student.PhotographyPreference.NO_INTEREST && photo2 == Student.PhotographyPreference.PROFESSIONAL)) {
            return 0.6; // 专业摄影和不感兴趣的兼容性一般
        }
        return 0.8; // 其他组合较兼容
    }
    
    private double calculateInterestCompatibility(String interests1, String interests2) {
        if (interests1 == null || interests2 == null || interests1.isEmpty() || interests2.isEmpty()) {
            return 0.5; // 默认兼容性
        }
        
        try {
            @SuppressWarnings("unchecked")
            List<String> list1 = objectMapper.readValue(interests1, List.class);
            @SuppressWarnings("unchecked")
            List<String> list2 = objectMapper.readValue(interests2, List.class);
            
            if (list1.isEmpty() || list2.isEmpty()) return 0.5;
            
            // 计算交集
            Set<String> set1 = new HashSet<>(list1);
            Set<String> set2 = new HashSet<>(list2);
            set1.retainAll(set2);
            
            // 计算并集
            Set<String> union = new HashSet<>(list1);
            union.addAll(list2);
            
            return union.isEmpty() ? 0.0 : (double) set1.size() / union.size();
        } catch (JsonProcessingException e) {
            log.warn("解析兴趣爱好失败", e);
            return 0.5;
        }
    }
    
    /**
     * 获取可用的宿舍
     */
    private List<Dormitory> getAvailableDormitories(List<String> roomNumbers, Student.Gender gender) {
        if (roomNumbers == null || roomNumbers.isEmpty()) {
            return dormitoryRepository.findAvailableDormitoriesByGender(gender);
        }
        
        return roomNumbers.stream()
                .map(roomNumber -> {
                    // 先尝试按完整宿舍号查找
                    Optional<Dormitory> byFullRoomNumber = dormitoryRepository.findByFullRoomNumber(roomNumber);
                    if (byFullRoomNumber.isPresent()) {
                        return byFullRoomNumber;
                    }
                    // 如果没找到，再按房间号查找
                    return dormitoryRepository.findByRoomNumber(roomNumber);
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(dormitory -> dormitory.getGender() == gender && dormitory.isAvailable())
                .collect(Collectors.toList());
    }
    
    /**
     * 保存分配结果
     */
    private void saveAssignments(Map<Dormitory, List<Student>> assignments) {
        for (Map.Entry<Dormitory, List<Student>> entry : assignments.entrySet()) {
            Dormitory dormitory = entry.getKey();
            List<Student> students = entry.getValue();
            
            for (Student student : students) {
                dormitory.addStudent(student);
                student.setAssignmentStatus(Student.AssignmentStatus.ASSIGNED);
            }
            
            dormitoryRepository.save(dormitory);
            studentRepository.saveAll(students);
        }
    }
    
    /**
     * 生成分配详情
     */
    private String generateAssignmentDetails(Map<Dormitory, List<Student>> assignments) {
        try {
            Map<String, Object> details = new HashMap<>();
            details.put("totalDormitories", assignments.size());
            details.put("totalStudents", assignments.values().stream().mapToInt(List::size).sum());
            
            List<Map<String, Object>> dormitoryDetails = new ArrayList<>();
            for (Map.Entry<Dormitory, List<Student>> entry : assignments.entrySet()) {
                Map<String, Object> dormitoryInfo = new HashMap<>();
                dormitoryInfo.put("dormitoryId", entry.getKey().getId());
                dormitoryInfo.put("roomNumber", entry.getKey().getRoomNumber());
                dormitoryInfo.put("building", entry.getKey().getBuilding());
                dormitoryInfo.put("studentCount", entry.getValue().size());
                
                List<Map<String, Object>> studentInfo = entry.getValue().stream()
                        .map(student -> {
                            Map<String, Object> info = new HashMap<>();
                            info.put("id", student.getId());
                            info.put("name", student.getName());
                            info.put("studentNumber", student.getStudentNumber());
                            return info;
                        })
                        .collect(Collectors.toList());
                
                dormitoryInfo.put("students", studentInfo);
                dormitoryDetails.add(dormitoryInfo);
            }
            
            details.put("dormitories", dormitoryDetails);
            return objectMapper.writeValueAsString(details);
        } catch (JsonProcessingException e) {
            log.error("生成分配详情失败", e);
            return "{}";
        }
    }
    
    /**
     * 转换为DTO
     */
    private AssignmentResultDTO convertToDTO(AssignmentResult assignmentResult, Map<Dormitory, List<Student>> assignments) {
        AssignmentResultDTO dto = new AssignmentResultDTO();
        dto.setId(assignmentResult.getId());
        dto.setBatchName(assignmentResult.getBatchName());
        dto.setClassName(assignmentResult.getClassName());
        dto.setGender(assignmentResult.getGender());
        dto.setAssignmentDetails(assignmentResult.getAssignmentDetails());
        dto.setAiAnalysis(assignmentResult.getAiAnalysis());
        dto.setStatus(AssignmentResultDTO.AssignmentResultStatus.valueOf(assignmentResult.getStatus().name()));
        dto.setCreatedAt(assignmentResult.getCreatedAt());
        dto.setUpdatedAt(assignmentResult.getUpdatedAt());
        
        // 设置扩展信息
        List<AssignmentResultDTO.DormitoryAssignmentDTO> dormitoryAssignments = new ArrayList<>();
        for (Map.Entry<Dormitory, List<Student>> entry : assignments.entrySet()) {
            AssignmentResultDTO.DormitoryAssignmentDTO dormitoryDTO = new AssignmentResultDTO.DormitoryAssignmentDTO();
            dormitoryDTO.setDormitoryId(entry.getKey().getId().toString());
            dormitoryDTO.setRoomNumber(entry.getKey().getRoomNumber());
            dormitoryDTO.setBuilding(entry.getKey().getBuilding());
            
            List<AssignmentResultDTO.StudentInfoDTO> studentDTOs = entry.getValue().stream()
                    .map(student -> {
                        AssignmentResultDTO.StudentInfoDTO studentDTO = new AssignmentResultDTO.StudentInfoDTO();
                        studentDTO.setId(student.getId());
                        studentDTO.setName(student.getName());
                        studentDTO.setStudentNumber(student.getStudentNumber());
                        studentDTO.setInterests(student.getInterests());
                        studentDTO.setSleepSchedule(student.getSleepSchedule());
                        studentDTO.setGamingPreference(student.getGamingPreference());
                        studentDTO.setBathingFrequency(student.getBathingFrequency());
                        studentDTO.setSportPreference(student.getsportPreference());
                        studentDTO.setPhotographyPreference(student.getPhotographyPreference());
                        return studentDTO;
                    })
                    .collect(Collectors.toList());
            
            dormitoryDTO.setStudents(studentDTOs);
            dormitoryAssignments.add(dormitoryDTO);
        }
        
        dto.setDormitoryAssignments(dormitoryAssignments);
        return dto;
    }
    
    /**
     * 获取分配结果
     */
    @Transactional(readOnly = true)
    public List<AssignmentResultDTO> getAssignmentResults() {
        return assignmentResultRepository.findAllOrderByCreatedAtDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据ID获取分配结果
     */
    @Transactional(readOnly = true)
    public Optional<AssignmentResultDTO> getAssignmentResultById(Long id) {
        return assignmentResultRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    /**
     * 根据班级获取分配结果
     */
    @Transactional(readOnly = true)
    public List<AssignmentResultDTO> getAssignmentResultsByClass(String className) {
        return assignmentResultRepository.findByClassNameOrderByCreatedAtDesc(className).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private AssignmentResultDTO convertToDTO(AssignmentResult assignmentResult) {
        AssignmentResultDTO dto = new AssignmentResultDTO();
        dto.setId(assignmentResult.getId());
        dto.setBatchName(assignmentResult.getBatchName());
        dto.setClassName(assignmentResult.getClassName());
        dto.setGender(assignmentResult.getGender());
        dto.setAssignmentDetails(assignmentResult.getAssignmentDetails());
        dto.setAiAnalysis(assignmentResult.getAiAnalysis());
        dto.setStatus(AssignmentResultDTO.AssignmentResultStatus.valueOf(assignmentResult.getStatus().name()));
        dto.setCreatedAt(assignmentResult.getCreatedAt());
        dto.setUpdatedAt(assignmentResult.getUpdatedAt());
        return dto;
    }
}
