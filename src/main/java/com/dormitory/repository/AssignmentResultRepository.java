package com.dormitory.repository;

import com.dormitory.entity.AssignmentResult;
import com.dormitory.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentResultRepository extends JpaRepository<AssignmentResult, Long> {
    
    // 根据批次名称查找分配结果
    List<AssignmentResult> findByBatchName(String batchName);
    
    // 根据班级查找分配结果
    List<AssignmentResult> findByClassName(String className);
    
    // 根据性别查找分配结果
    List<AssignmentResult> findByGender(Student.Gender gender);
    
    // 根据状态查找分配结果
    List<AssignmentResult> findByStatus(AssignmentResult.AssignmentStatus status);
    
    // 根据班级和性别查找分配结果
    List<AssignmentResult> findByClassNameAndGender(String className, Student.Gender gender);
    
    // 查找最新的分配结果
    @Query("SELECT ar FROM AssignmentResult ar ORDER BY ar.createdAt DESC")
    List<AssignmentResult> findAllOrderByCreatedAtDesc();
    
    // 根据班级查找最新的分配结果
    @Query("SELECT ar FROM AssignmentResult ar WHERE ar.className = :className ORDER BY ar.createdAt DESC")
    List<AssignmentResult> findByClassNameOrderByCreatedAtDesc(@Param("className") String className);
}
