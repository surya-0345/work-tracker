package com.example.worktracker.controller;

import com.example.worktracker.entity.WorkLog;
import com.example.worktracker.service.WorkLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/logs")
public class WorkLogController {

    private final WorkLogService service;

    public WorkLogController(WorkLogService service) {
        this.service = service;
    }

    @PostMapping
    public WorkLog createLog(@RequestBody WorkLog log) {
        return service.saveLog(log);
    }

//    @GetMapping
//    public List<WorkLog> getLogs() {
//        return service.getAllLogs();
//    }

    @GetMapping
    public List<WorkLog> getLogs(@RequestParam String email) {
        // Admin email can access all logs
        if ("suryaprakash0345@gmail.com".equalsIgnoreCase(email.trim())) {
            return service.getAllLogs();
        } else {
            return service.getLogsByEmail(email);
        }
    }



//    @GetMapping("/{email}")
//    public List<WorkLog> getLogsByEmail(@PathVariable String email) {
//        return service.getLogsByEmail(email);
//    }

    @DeleteMapping("/{id}")
    public void deleteLog(@PathVariable Long id) {
        service.deleteLog(id);
    }

//    @PutMapping("/logs/{id}")
//    public WorkLog updateLog(@PathVariable Long id, @RequestBody WorkLog log) {
//        return service.updateLog(id, log);
//    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkLog> updateLog(@PathVariable Long id, @RequestBody WorkLog updatedLog) {
        WorkLog log = service.updateLog(id, updatedLog);
        return ResponseEntity.ok(log);
    }


}
