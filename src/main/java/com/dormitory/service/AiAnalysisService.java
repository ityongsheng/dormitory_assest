package com.dormitory.service;

import com.dormitory.entity.Dormitory;
import com.dormitory.entity.Student;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiAnalysisService {
    
    private static final Logger log = LoggerFactory.getLogger(AiAnalysisService.class);
    
    @Value("${ai.model.api-key}")
    private String apiKey;
    
    @Value("${ai.model.base-url}")
    private String baseUrl;
    
    @Value("${ai.model.model-name}")
    private String modelName;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper;
    
    public AiAnalysisService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    /**
     * 分析宿舍分配结果
     */
    public String analyzeAssignments(Map<Dormitory, List<Student>> assignments, String customPrompt) {
        try {
            String prompt = buildAnalysisPrompt(assignments, customPrompt);
            return callAiApi(prompt);
        } catch (Exception e) {
            log.error("AI分析失败", e);
            return "AI分析暂时不可用，请稍后重试。";
        }
    }
    
    /**
     * 构建分析提示词
     */
    private String buildAnalysisPrompt(Map<Dormitory, List<Student>> assignments, String customPrompt) {
        StringBuilder prompt = new StringBuilder();
        
        if (customPrompt != null && !customPrompt.trim().isEmpty()) {
            prompt.append("自定义分析要求：").append(customPrompt).append("\n\n");
        }
        
        prompt.append("请分析以下宿舍分配结果，从以下角度进行评估：\n");
        prompt.append("1. 整体分配合理性\n");
        prompt.append("2. 室友兼容性分析\n");
        prompt.append("3. 生活习惯匹配度\n");
        prompt.append("4. 兴趣爱好相似性\n");
        prompt.append("5. 潜在冲突风险\n");
        prompt.append("6. 改进建议\n\n");
        
        prompt.append("分配详情：\n");
        
        for (Map.Entry<Dormitory, List<Student>> entry : assignments.entrySet()) {
            Dormitory dormitory = entry.getKey();
            List<Student> students = entry.getValue();
            
            prompt.append("宿舍：").append(dormitory.getBuilding()).append("-").append(dormitory.getRoomNumber()).append("\n");
            prompt.append("学生信息：\n");
            
            for (Student student : students) {
                prompt.append("- ").append(student.getName()).append("(").append(student.getStudentNumber()).append(")\n");
                prompt.append("  睡觉时间：").append(student.getSleepSchedule() != null ? student.getSleepSchedule().getDescription() : "未填写").append("\n");
                prompt.append("  游戏偏好：").append(student.getGamingPreference() != null ? student.getGamingPreference().getDescription() : "未填写").append("\n");
                prompt.append("  洗澡频率：").append(student.getBathingFrequency() != null ? student.getBathingFrequency().getDescription() : "未填写").append("\n");
                prompt.append("  运动偏好：").append(student.getsportPreference() != null ? student.getsportPreference().getDescription() : "未填写").append("\n");
                prompt.append("  摄影偏好：").append(student.getPhotographyPreference() != null ? student.getPhotographyPreference().getDescription() : "未填写").append("\n");
                
                if (student.getInterests() != null && !student.getInterests().isEmpty()) {
                    try {
                        @SuppressWarnings("unchecked")
                        List<String> interests = objectMapper.readValue(student.getInterests(), List.class);
                        prompt.append("  兴趣爱好：").append(String.join("、", interests)).append("\n");
                    } catch (JsonProcessingException e) {
                        prompt.append("  兴趣爱好：").append(student.getInterests()).append("\n");
                    }
                }
                
                if (student.getAdditionalInfo() != null && !student.getAdditionalInfo().trim().isEmpty()) {
                    prompt.append("  其他信息：").append(student.getAdditionalInfo()).append("\n");
                }
                prompt.append("\n");
            }
            prompt.append("\n");
        }
        
        prompt.append("请提供详细的分析报告，包括每个宿舍的兼容性评分（1-10分）和具体的分析理由。");
        
        return prompt.toString();
    }
    
    /**
     * 调用AI API
     */
    private String callAiApi(String prompt) {
        try {
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);
            requestBody.put("messages", List.of(
                    Map.of("role", "user", "content", prompt)
            ));
            requestBody.put("max_tokens", 2000);
            requestBody.put("temperature", 0.7);
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            // 发送请求
            String url = baseUrl + "/chat/completions";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                
                if (choices != null && !choices.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    return (String) message.get("content");
                }
            }
            
            log.error("AI API响应异常: {}", response.getBody());
            return "AI分析服务暂时不可用，请稍后重试。";
            
        } catch (Exception e) {
            log.error("调用AI API失败", e);
            return "AI分析服务暂时不可用，请稍后重试。";
        }
    }
    
    /**
     * 分析学生信息并给出宿舍分配建议
     */
    public String analyzeStudentForAssignment(Student student, List<Student> potentialRoommates) {
        try {
            String prompt = buildStudentAnalysisPrompt(student, potentialRoommates);
            return callAiApi(prompt);
        } catch (Exception e) {
            log.error("学生AI分析失败", e);
            return "AI分析暂时不可用。";
        }
    }
    
    /**
     * 构建学生分析提示词
     */
    private String buildStudentAnalysisPrompt(Student student, List<Student> potentialRoommates) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("请分析以下学生的宿舍分配建议：\n\n");
        
        prompt.append("目标学生：").append(student.getName()).append("(").append(student.getStudentNumber()).append(")\n");
        prompt.append("睡觉时间：").append(student.getSleepSchedule() != null ? student.getSleepSchedule().getDescription() : "未填写").append("\n");
        prompt.append("游戏偏好：").append(student.getGamingPreference() != null ? student.getGamingPreference().getDescription() : "未填写").append("\n");
        prompt.append("洗澡频率：").append(student.getBathingFrequency() != null ? student.getBathingFrequency().getDescription() : "未填写").append("\n");
        prompt.append("运动偏好：").append(student.getsportPreference() != null ? student.getsportPreference().getDescription() : "未填写").append("\n");
        prompt.append("摄影偏好：").append(student.getPhotographyPreference() != null ? student.getPhotographyPreference().getDescription() : "未填写").append("\n");
        
        if (student.getInterests() != null && !student.getInterests().isEmpty()) {
            try {
                List<String> interests = objectMapper.readValue(student.getInterests(), List.class);
                prompt.append("兴趣爱好：").append(String.join("、", interests)).append("\n");
            } catch (JsonProcessingException e) {
                prompt.append("兴趣爱好：").append(student.getInterests()).append("\n");
            }
        }
        
        if (student.getAdditionalInfo() != null && !student.getAdditionalInfo().trim().isEmpty()) {
            prompt.append("其他信息：").append(student.getAdditionalInfo()).append("\n");
        }
        
        prompt.append("\n潜在室友：\n");
        for (int i = 0; i < potentialRoommates.size(); i++) {
            Student roommate = potentialRoommates.get(i);
            prompt.append(i + 1).append(". ").append(roommate.getName()).append("(").append(roommate.getStudentNumber()).append(")\n");
            prompt.append("   睡觉时间：").append(roommate.getSleepSchedule() != null ? roommate.getSleepSchedule().getDescription() : "未填写").append("\n");
            prompt.append("   游戏偏好：").append(roommate.getGamingPreference() != null ? roommate.getGamingPreference().getDescription() : "未填写").append("\n");
            prompt.append("   洗澡频率：").append(roommate.getBathingFrequency() != null ? roommate.getBathingFrequency().getDescription() : "未填写").append("\n");
            prompt.append("   运动偏好：").append(roommate.getsportPreference() != null ? roommate.getsportPreference().getDescription() : "未填写").append("\n");
            prompt.append("   摄影偏好：").append(roommate.getPhotographyPreference() != null ? roommate.getPhotographyPreference().getDescription() : "未填写").append("\n");
            
            if (roommate.getInterests() != null && !roommate.getInterests().isEmpty()) {
                try {
                    @SuppressWarnings("unchecked")
                    List<String> interests = objectMapper.readValue(roommate.getInterests(), List.class);
                    prompt.append("   兴趣爱好：").append(String.join("、", interests)).append("\n");
                } catch (JsonProcessingException e) {
                    prompt.append("   兴趣爱好：").append(roommate.getInterests()).append("\n");
                }
            }
            prompt.append("\n");
        }
        
        prompt.append("请分析目标学生与每个潜在室友的兼容性，给出兼容性评分（1-10分）和具体的分析理由，并推荐最适合的室友组合。");
        
        return prompt.toString();
    }
}
