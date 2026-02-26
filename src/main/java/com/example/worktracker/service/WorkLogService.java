package com.example.worktracker.service;

import com.example.worktracker.entity.WorkLog;
import com.example.worktracker.repository.WorkLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkLogService {

    private final WorkLogRepository repo;

    public WorkLogService(WorkLogRepository repo) {
        this.repo = repo;
    }

    public WorkLog saveLog(WorkLog log) {
        return repo.save(log);
    }

    // public List<WorkLog> getAllLogs() {
    // return repo.findAll();
    // }

    public void deleteLog(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        repo.deleteById(id);
    }

    public List<WorkLog> getLogsByEmail(String email) {
        return repo.findByUserEmail(email);
    }

    public WorkLog updateLog(Long id, WorkLog updatedLog) {
        // Find the existing log entry
        WorkLog existingLog = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Log not found with id: " + id));

        // Update fields
        existingLog.setDate(updatedLog.getDate());
        existingLog.setTask(updatedLog.getTask());
        existingLog.setUserEmail(updatedLog.getUserEmail());

        // Update new fields
        existingLog.setCategory(updatedLog.getCategory());

        // Save the updated log
        return repo.save(existingLog);
    }

    public List<WorkLog> getAllLogs() {
        return repo.findAll();
    }

}
