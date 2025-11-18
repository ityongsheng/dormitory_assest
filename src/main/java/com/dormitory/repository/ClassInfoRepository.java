package com.dormitory.repository;

import com.dormitory.entity.ClassInfo;
import com.dormitory.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassInfoRepository extends JpaRepository<ClassInfo, Long> {
    
    // 根据班级名称查找班级信息
    Optional<ClassInfo> findByClassName(String className);
    
    // 根据性别查找班级
    List<ClassInfo> findByGender(Student.Gender gender);
    
    // 查找所有班级
    @Query("SELECT c FROM ClassInfo c ORDER BY c.className")
    List<ClassInfo> findAllOrderByClassName();
    
    // 统计班级数量
    @Query("SELECT COUNT(c) FROM ClassInfo c")
    Long countClasses();
    
    // 根据性别统计班级数量
    @Query("SELECT COUNT(c) FROM ClassInfo c WHERE c.gender = :gender")
    Long countClassesByGender(@Param("gender") Student.Gender gender);
}
