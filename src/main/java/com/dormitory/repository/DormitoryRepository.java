package com.dormitory.repository;

import com.dormitory.entity.Dormitory;
import com.dormitory.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DormitoryRepository extends JpaRepository<Dormitory, Long> {
    
    // 根据宿舍号查找宿舍
    Optional<Dormitory> findByRoomNumber(String roomNumber);
    
    // 根据完整宿舍号查找宿舍
    Optional<Dormitory> findByFullRoomNumber(String fullRoomNumber);
    
    // 根据性别查找可用宿舍
    List<Dormitory> findByGenderAndStatus(Student.Gender gender, Dormitory.DormitoryStatus status);
    
    // 查找可用的宿舍
    @Query("SELECT d FROM Dormitory d WHERE d.status = 'AVAILABLE' AND d.assignedCount < d.capacity")
    List<Dormitory> findAvailableDormitories();
    
    // 根据性别查找可用宿舍
    @Query("SELECT d FROM Dormitory d WHERE d.gender = :gender AND d.status = 'AVAILABLE' AND d.assignedCount < d.capacity")
    List<Dormitory> findAvailableDormitoriesByGender(@Param("gender") Student.Gender gender);
    
    // 根据宿舍楼查找宿舍
    List<Dormitory> findByBuilding(String building);
    
    // 根据宿舍楼和性别查找宿舍
    List<Dormitory> findByBuildingAndGender(String building, Student.Gender gender);
    
    // 统计可用宿舍数量
    @Query("SELECT COUNT(d) FROM Dormitory d WHERE d.status = 'AVAILABLE' AND d.assignedCount < d.capacity")
    Long countAvailableDormitories();
    
    // 根据性别统计可用宿舍数量
    @Query("SELECT COUNT(d) FROM Dormitory d WHERE d.gender = :gender AND d.status = 'AVAILABLE' AND d.assignedCount < d.capacity")
    Long countAvailableDormitoriesByGender(@Param("gender") Student.Gender gender);
    
    // 查找容量最大的可用宿舍
    @Query("SELECT d FROM Dormitory d WHERE d.gender = :gender AND d.status = 'AVAILABLE' AND d.assignedCount < d.capacity ORDER BY d.capacity - d.assignedCount DESC")
    List<Dormitory> findAvailableDormitoriesByGenderOrderByCapacity(@Param("gender") Student.Gender gender);
}
