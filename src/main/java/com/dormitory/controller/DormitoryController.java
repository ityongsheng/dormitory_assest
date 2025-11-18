package com.dormitory.controller;

import com.dormitory.entity.Dormitory;
import com.dormitory.entity.Student;
import com.dormitory.service.DormitoryService;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/dormitories")


@CrossOrigin(origins = "*")
public class DormitoryController {
    private static final Logger log = LoggerFactory.getLogger(DormitoryController.class);    
    private final DormitoryService dormitoryService;
    
    public DormitoryController(DormitoryService dormitoryService) {
        this.dormitoryService = dormitoryService;
    }    
    /**
     * 创建宿舍
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ROOT')")
    public ResponseEntity<Dormitory> createDormitory(@RequestBody CreateDormitoryRequest request) {
        try {
            Dormitory dormitory = dormitoryService.createDormitory(
                    request.getBuilding(),
                    request.getRoomNumber(),
                    request.getFullRoomNumber(),
                    request.getGender(),
                    request.getCapacity(),
                    request.getDescription()
            );
            log.info("创建宿舍成功: {}", dormitory.getRoomNumber());
            return ResponseEntity.status(HttpStatus.CREATED).body(dormitory);
        } catch (IllegalArgumentException e) {
            log.warn("创建宿舍失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("创建宿舍异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 更新宿舍信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<Dormitory> updateDormitory(@PathVariable Long id, @RequestBody UpdateDormitoryRequest request) {
        try {
            Dormitory dormitory = dormitoryService.updateDormitory(
                    id,
                    request.getBuilding(),
                    request.getRoomNumber(),
                    request.getGender(),
                    request.getCapacity(),
                    request.getDescription()
            );
            log.info("更新宿舍成功: {}", dormitory.getRoomNumber());
            return ResponseEntity.ok(dormitory);
        } catch (IllegalArgumentException e) {
            log.warn("更新宿舍失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("更新宿舍异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 根据ID获取宿舍
     */
    @GetMapping("/{id}")
    public ResponseEntity<Dormitory> getDormitoryById(@PathVariable Long id) {
        Optional<Dormitory> dormitory = dormitoryService.getDormitoryById(id);
        return dormitory.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 根据宿舍号获取宿舍
     */
    @GetMapping("/by-room-number/{roomNumber}")
    public ResponseEntity<Dormitory> getDormitoryByRoomNumber(@PathVariable String roomNumber) {
        Optional<Dormitory> dormitory = dormitoryService.getDormitoryByRoomNumber(roomNumber);
        return dormitory.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 获取所有宿舍
     */
    @GetMapping
    public ResponseEntity<List<Dormitory>> getAllDormitories() {
        List<Dormitory> dormitories = dormitoryService.getAllDormitories();
        return ResponseEntity.ok(dormitories);
    }
    
    /**
     * 根据性别获取宿舍列表
     */
    @GetMapping("/by-gender/{gender}")
    public ResponseEntity<List<Dormitory>> getDormitoriesByGender(@PathVariable Student.Gender gender) {
        List<Dormitory> dormitories = dormitoryService.getDormitoriesByGender(gender);
        return ResponseEntity.ok(dormitories);
    }
    
    /**
     * 获取可用的宿舍
     */
    @GetMapping("/available")
    public ResponseEntity<List<Dormitory>> getAvailableDormitories() {
        List<Dormitory> dormitories = dormitoryService.getAvailableDormitories();
        return ResponseEntity.ok(dormitories);
    }
    
    /**
     * 根据性别获取可用的宿舍
     */
    @GetMapping("/available/by-gender/{gender}")
    public ResponseEntity<List<Dormitory>> getAvailableDormitoriesByGender(@PathVariable Student.Gender gender) {
        List<Dormitory> dormitories = dormitoryService.getAvailableDormitoriesByGender(gender);
        return ResponseEntity.ok(dormitories);
    }
    
    /**
     * 根据宿舍楼获取宿舍列表
     */
    @GetMapping("/by-building/{building}")
    public ResponseEntity<List<Dormitory>> getDormitoriesByBuilding(@PathVariable String building) {
        List<Dormitory> dormitories = dormitoryService.getDormitoriesByBuilding(building);
        return ResponseEntity.ok(dormitories);
    }
    
    /**
     * 根据宿舍楼和性别获取宿舍列表
     */
    @GetMapping("/by-building-and-gender")
    public ResponseEntity<List<Dormitory>> getDormitoriesByBuildingAndGender(
            @RequestParam String building,
            @RequestParam Student.Gender gender) {
        List<Dormitory> dormitories = dormitoryService.getDormitoriesByBuildingAndGender(building, gender);
        return ResponseEntity.ok(dormitories);
    }
    
    /**
     * 统计可用宿舍数量
     */
    @GetMapping("/count/available")
    public ResponseEntity<Long> countAvailableDormitories() {
        Long count = dormitoryService.countAvailableDormitories();
        return ResponseEntity.ok(count);
    }
    
    /**
     * 根据性别统计可用宿舍数量
     */
    @GetMapping("/count/available/by-gender/{gender}")
    public ResponseEntity<Long> countAvailableDormitoriesByGender(@PathVariable Student.Gender gender) {
        Long count = dormitoryService.countAvailableDormitoriesByGender(gender);
        return ResponseEntity.ok(count);
    }
    
    /**
     * 更新宿舍状态
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Dormitory> updateDormitoryStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request) {
        try {
            Dormitory dormitory = dormitoryService.updateDormitoryStatus(id, request.getStatus());
            log.info("更新宿舍状态成功: {} -> {}", dormitory.getRoomNumber(), request.getStatus());
            return ResponseEntity.ok(dormitory);
        } catch (IllegalArgumentException e) {
            log.warn("更新宿舍状态失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("更新宿舍状态异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 删除宿舍
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDormitory(@PathVariable Long id) {
        try {
            dormitoryService.deleteDormitory(id);
            log.info("删除宿舍成功: {}", id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.warn("删除宿舍失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            log.warn("删除宿舍失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("删除宿舍异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 批量创建宿舍
     */
    @PostMapping("/batch")
    public ResponseEntity<List<Dormitory>> batchCreateDormitories(@RequestBody BatchCreateDormitoryRequest request) {
        try {
            List<Dormitory> dormitories = dormitoryService.batchCreateDormitories(
                    request.getBuilding(),
                    request.getRoomPrefix(),
                    request.getGender(),
                    request.getStartRoom(),
                    request.getEndRoom(),
                    request.getCapacity()
            );
            log.info("批量创建宿舍成功: {} 个", dormitories.size());
            return ResponseEntity.status(HttpStatus.CREATED).body(dormitories);
        } catch (Exception e) {
            log.error("批量创建宿舍异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 获取宿舍使用统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<DormitoryService.DormitoryStatistics> getDormitoryStatistics() {
        DormitoryService.DormitoryStatistics statistics = dormitoryService.getDormitoryStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    // 请求DTO类
    public static class CreateDormitoryRequest {
        private String building;
        private String roomNumber;
        private String fullRoomNumber;
        private Student.Gender gender;
        private Integer capacity;
        private String description;
        
        // Getters and Setters
        public String getBuilding() { return building; }
        public void setBuilding(String building) { this.building = building; }
        public String getRoomNumber() { return roomNumber; }
        public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
        public String getFullRoomNumber() { return fullRoomNumber; }
        public void setFullRoomNumber(String fullRoomNumber) { this.fullRoomNumber = fullRoomNumber; }
        public Student.Gender getGender() { return gender; }
        public void setGender(Student.Gender gender) { this.gender = gender; }
        public Integer getCapacity() { return capacity; }
        public void setCapacity(Integer capacity) { this.capacity = capacity; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
    
    public static class UpdateDormitoryRequest {
        private String building;
        private String roomNumber;
        private Student.Gender gender;
        private Integer capacity;
        private String description;
        
        // Getters and Setters
        public String getBuilding() { return building; }
        public void setBuilding(String building) { this.building = building; }
        public String getRoomNumber() { return roomNumber; }
        public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
        public Student.Gender getGender() { return gender; }
        public void setGender(Student.Gender gender) { this.gender = gender; }
        public Integer getCapacity() { return capacity; }
        public void setCapacity(Integer capacity) { this.capacity = capacity; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
    
    public static class UpdateStatusRequest {
        private Dormitory.DormitoryStatus status;
        
        public Dormitory.DormitoryStatus getStatus() { return status; }
        public void setStatus(Dormitory.DormitoryStatus status) { this.status = status; }
    }
    
    public static class BatchCreateDormitoryRequest {
        private String building;
        private String roomPrefix;
        private Student.Gender gender;
        private int startRoom;
        private int endRoom;
        private int capacity;
        
        // Getters and Setters
        public String getBuilding() { return building; }
        public void setBuilding(String building) { this.building = building; }
        public String getRoomPrefix() { return roomPrefix; }
        public void setRoomPrefix(String roomPrefix) { this.roomPrefix = roomPrefix; }
        public Student.Gender getGender() { return gender; }
        public void setGender(Student.Gender gender) { this.gender = gender; }
        public int getStartRoom() { return startRoom; }
        public void setStartRoom(int startRoom) { this.startRoom = startRoom; }
        public int getEndRoom() { return endRoom; }
        public void setEndRoom(int endRoom) { this.endRoom = endRoom; }
        public int getCapacity() { return capacity; }
        public void setCapacity(int capacity) { this.capacity = capacity; }
    }
}
