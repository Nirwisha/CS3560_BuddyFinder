package com.buddyfinder.classmate.web;

import com.buddyfinder.classmate.application.ClassmateService;
import com.buddyfinder.classmate.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ClassmateController {
    private final ClassmateService service;
    public ClassmateController(ClassmateService service) { this.service = service; }
    @GetMapping("/classmates") public List<Student> classmates(@RequestParam String type, @RequestParam String query) { return service.findClassmates(type, query); }
    @GetMapping("/resources") public StudyResource resource(@RequestParam String subject) { return service.findResource(subject); }
    @PostMapping("/connections/{studentId}") public ResponseEntity<ConnectionRequest> connect(@PathVariable String studentId) {
        ConnectionRequest request = service.connect(studentId);
        return ResponseEntity.accepted().location(URI.create("/api/connections/" + studentId)).body(request);
    }
}
