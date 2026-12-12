package com.buddyfinder.classmate.web;

import com.buddyfinder.classmate.application.ClassmateService;
import com.buddyfinder.classmate.domain.ConnectionRequest;
import com.buddyfinder.classmate.domain.Student;
import com.buddyfinder.classmate.domain.StudyResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ClassmateController {
    private final ClassmateService classmateService;

    public ClassmateController(ClassmateService classmateService) {
        this.classmateService = classmateService;
    }

    @GetMapping("/classmates")
    public List<Student> findClassmates(
            @RequestParam String type,
            @RequestParam String query) {
        return classmateService.findClassmates(type, query);
    }

    @GetMapping("/resources")
    public StudyResource findResource(@RequestParam String subject) {
        return classmateService.findResource(subject);
    }

    @PostMapping("/connections/{studentId}")
    public ResponseEntity<ConnectionRequest> connect(@PathVariable String studentId) {
        ConnectionRequest request = classmateService.connect(studentId);
        return ResponseEntity.accepted().location(URI.create("/api/connections/" + studentId)).body(request);
    }
}
