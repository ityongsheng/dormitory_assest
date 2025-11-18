package com.dormitory.controller;

import com.dormitory.dto.AssignmentRequestDTO;
import com.dormitory.dto.AssignmentResultDTO;
import com.dormitory.service.DormitoryAssignmentService;
import jakarta.validation.Valid;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/assignments")


@CrossOrigin(origins = "*")
public class AssignmentController {
    private static final Logger log = LoggerFactory.getLogger(AssignmentController.class);    
    private final DormitoryAssignmentService assignmentService;
    
    public AssignmentController(DormitoryAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }    
    /**
     * 执行宿舍分配
     */
    @PostMapping("/perform")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ROOT')")
    public ResponseEntity<AssignmentResultDTO> performAssignment(@Valid @RequestBody AssignmentRequestDTO request) {
        try {
            AssignmentResultDTO result = assignmentService.performAssignment(request);
            log.info("宿舍分配完成，批次: {}", request.getBatchName());
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            log.warn("宿舍分配失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("宿舍分配异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 获取所有分配结果
     */
    @GetMapping("/results")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ROOT')")
    public ResponseEntity<List<AssignmentResultDTO>> getAssignmentResults() {
        List<AssignmentResultDTO> results = assignmentService.getAssignmentResults();
        return ResponseEntity.ok(results);
    }
    
    /**
     * 根据ID获取分配结果
     */
    @GetMapping("/results/{id}")
    public ResponseEntity<AssignmentResultDTO> getAssignmentResultById(@PathVariable Long id) {
        Optional<AssignmentResultDTO> result = assignmentService.getAssignmentResultById(id);
        return result.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 根据班级获取分配结果
     */
    @GetMapping("/results/by-class/{className}")
    public ResponseEntity<List<AssignmentResultDTO>> getAssignmentResultsByClass(@PathVariable String className) {
        List<AssignmentResultDTO> results = assignmentService.getAssignmentResultsByClass(className);
        return ResponseEntity.ok(results);
    }
}
