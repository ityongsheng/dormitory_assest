package com.dormitory.service;

import com.dormitory.entity.Dormitory;
import com.dormitory.entity.Student;
import com.dormitory.repository.DormitoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service


@Transactional
public class DormitoryService {
    private static final Logger log = LoggerFactory.getLogger(DormitoryService.class);    
    private final DormitoryRepository dormitoryRepository;
    
    public DormitoryService(DormitoryRepository dormitoryRepository) {
        this.dormitoryRepository = dormitoryRepository;
    }    
    /**
     * 创建宿舍
     */
    public Dormitory createDormitory(String building, String roomNumber, String fullRoomNumber, Student.Gender gender, Integer capacity, String description) {
        // 检查完整宿舍号是否已存在
        if (dormitoryRepository.findByFullRoomNumber(fullRoomNumber).isPresent()) {
            throw new IllegalArgumentException("宿舍号已存在: " + fullRoomNumber);
        }
        
        Dormitory dormitory = new Dormitory();
        dormitory.setBuilding(building);
        dormitory.setRoomNumber(roomNumber);
        dormitory.setFullRoomNumber(fullRoomNumber);
        dormitory.setGender(gender);
        dormitory.setCapacity(capacity != null ? capacity : 7); // 默认7人寝室
        dormitory.setAssignedCount(0);
        dormitory.setStatus(Dormitory.DormitoryStatus.AVAILABLE);
        dormitory.setDescription(description);
        
        return dormitoryRepository.save(dormitory);
    }
    
    /**
     * 更新宿舍信息
     */
    public Dormitory updateDormitory(Long id, String building, String roomNumber, Student.Gender gender, Integer capacity, String description) {
        Dormitory dormitory = dormitoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("宿舍不存在: " + id));
        
        // 检查宿舍号是否被其他宿舍使用
        Optional<Dormitory> existingDormitory = dormitoryRepository.findByRoomNumber(roomNumber);
        if (existingDormitory.isPresent() && !existingDormitory.get().getId().equals(id)) {
            throw new IllegalArgumentException("宿舍号已被其他宿舍使用: " + roomNumber);
        }
        
        dormitory.setBuilding(building);
        dormitory.setRoomNumber(roomNumber);
        dormitory.setGender(gender);
        dormitory.setCapacity(capacity);
        dormitory.setDescription(description);
        
        return dormitoryRepository.save(dormitory);
    }
    
    /**
     * 根据ID获取宿舍
     */
    @Transactional(readOnly = true)
    public Optional<Dormitory> getDormitoryById(Long id) {
        return dormitoryRepository.findById(id);
    }
    
    /**
     * 根据宿舍号获取宿舍
     */
    @Transactional(readOnly = true)
    public Optional<Dormitory> getDormitoryByRoomNumber(String roomNumber) {
        return dormitoryRepository.findByRoomNumber(roomNumber);
    }
    
    /**
     * 获取所有宿舍
     */
    @Transactional(readOnly = true)
    public List<Dormitory> getAllDormitories() {
        return dormitoryRepository.findAll();
    }
    
    /**
     * 根据性别获取宿舍列表
     */
    @Transactional(readOnly = true)
    public List<Dormitory> getDormitoriesByGender(Student.Gender gender) {
        return dormitoryRepository.findByGenderAndStatus(gender, Dormitory.DormitoryStatus.AVAILABLE);
    }
    
    /**
     * 获取可用的宿舍
     */
    @Transactional(readOnly = true)
    public List<Dormitory> getAvailableDormitories() {
        return dormitoryRepository.findAvailableDormitories();
    }
    
    /**
     * 根据性别获取可用的宿舍
     */
    @Transactional(readOnly = true)
    public List<Dormitory> getAvailableDormitoriesByGender(Student.Gender gender) {
        return dormitoryRepository.findAvailableDormitoriesByGender(gender);
    }
    
    /**
     * 根据宿舍楼获取宿舍列表
     */
    @Transactional(readOnly = true)
    public List<Dormitory> getDormitoriesByBuilding(String building) {
        return dormitoryRepository.findByBuilding(building);
    }
    
    /**
     * 根据宿舍楼和性别获取宿舍列表
     */
    @Transactional(readOnly = true)
    public List<Dormitory> getDormitoriesByBuildingAndGender(String building, Student.Gender gender) {
        return dormitoryRepository.findByBuildingAndGender(building, gender);
    }
    
    /**
     * 统计可用宿舍数量
     */
    @Transactional(readOnly = true)
    public Long countAvailableDormitories() {
        return dormitoryRepository.countAvailableDormitories();
    }
    
    /**
     * 根据性别统计可用宿舍数量
     */
    @Transactional(readOnly = true)
    public Long countAvailableDormitoriesByGender(Student.Gender gender) {
        return dormitoryRepository.countAvailableDormitoriesByGender(gender);
    }
    
    /**
     * 更新宿舍状态
     */
    public Dormitory updateDormitoryStatus(Long id, Dormitory.DormitoryStatus status) {
        Dormitory dormitory = dormitoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("宿舍不存在: " + id));
        
        dormitory.setStatus(status);
        return dormitoryRepository.save(dormitory);
    }
    
    /**
     * 删除宿舍
     */
    public void deleteDormitory(Long id) {
        Dormitory dormitory = dormitoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("宿舍不存在: " + id));
        
        // 检查宿舍是否有学生
        if (!dormitory.getStudents().isEmpty()) {
            throw new IllegalStateException("宿舍中还有学生，无法删除");
        }
        
        dormitoryRepository.delete(dormitory);
    }
    
    /**
     * 批量创建宿舍
     */
    public List<Dormitory> batchCreateDormitories(String building, String roomPrefix, Student.Gender gender, 
                                                  int startRoom, int endRoom, int capacity) {
        List<Dormitory> dormitories = new java.util.ArrayList<>();
        
        for (int i = startRoom; i <= endRoom; i++) {
            String roomNumber = roomPrefix + String.format("%03d", i);
            
            // 检查宿舍号是否已存在
            if (dormitoryRepository.findByRoomNumber(roomNumber).isPresent()) {
                log.warn("宿舍号已存在，跳过: {}", roomNumber);
                continue;
            }
            
            Dormitory dormitory = new Dormitory();
            dormitory.setBuilding(building);
            dormitory.setRoomNumber(roomNumber);
            dormitory.setGender(gender);
            dormitory.setCapacity(capacity);
            dormitory.setAssignedCount(0);
            dormitory.setStatus(Dormitory.DormitoryStatus.AVAILABLE);
            
            dormitories.add(dormitoryRepository.save(dormitory));
        }
        
        return dormitories;
    }
    
    /**
     * 获取宿舍使用统计
     */
    @Transactional(readOnly = true)
    public DormitoryStatistics getDormitoryStatistics() {
        List<Dormitory> allDormitories = dormitoryRepository.findAll();
        
        long totalDormitories = allDormitories.size();
        long availableDormitories = allDormitories.stream()
                .filter(Dormitory::isAvailable)
                .count();
        long fullDormitories = allDormitories.stream()
                .filter(d -> d.getStatus() == Dormitory.DormitoryStatus.FULL)
                .count();
        long maintenanceDormitories = allDormitories.stream()
                .filter(d -> d.getStatus() == Dormitory.DormitoryStatus.MAINTENANCE)
                .count();
        
        int totalCapacity = allDormitories.stream()
                .mapToInt(Dormitory::getCapacity)
                .sum();
        int assignedStudents = allDormitories.stream()
                .mapToInt(Dormitory::getAssignedCount)
                .sum();
        
        return new DormitoryStatistics(
                totalDormitories,
                availableDormitories,
                fullDormitories,
                maintenanceDormitories,
                totalCapacity,
                assignedStudents
        );
    }
    
    /**
     * 宿舍统计信息
     */
    public static class DormitoryStatistics {
        public final long totalDormitories;
        public final long availableDormitories;
        public final long fullDormitories;
        public final long maintenanceDormitories;
        public final int totalCapacity;
        public final int assignedStudents;
        
        public DormitoryStatistics(long totalDormitories, long availableDormitories, long fullDormitories, 
                                  long maintenanceDormitories, int totalCapacity, int assignedStudents) {
            this.totalDormitories = totalDormitories;
            this.availableDormitories = availableDormitories;
            this.fullDormitories = fullDormitories;
            this.maintenanceDormitories = maintenanceDormitories;
            this.totalCapacity = totalCapacity;
            this.assignedStudents = assignedStudents;
        }
        
        public double getUtilizationRate() {
            return totalCapacity > 0 ? (double) assignedStudents / totalCapacity : 0.0;
        }
    }
}
