package com.example.worktracker.repository;

import com.example.worktracker.entity.WorkLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkLogRepository extends JpaRepository<WorkLog,Long> {

    List<WorkLog> findByUserEmail(String userEmail);


}
