package com.buddyfinder.classmate.application;

import com.buddyfinder.classmate.domain.*;
import org.springframework.stereotype.Service;
import java.util.List;

// Facade coordinates the domain operations exposed by the REST controller.
@Service
public class ClassmateService {
    private final StudentCatalog catalog;
    private final MatchingStrategyFactory strategyFactory;
    private final ResourceProvider resourceProvider;
    private final ConnectionPublisher connectionPublisher;

    public ClassmateService(StudentCatalog catalog, MatchingStrategyFactory strategyFactory,
                            ResourceProvider resourceProvider, ConnectionPublisher connectionPublisher) {
        this.catalog = catalog; this.strategyFactory = strategyFactory; this.resourceProvider = resourceProvider; this.connectionPublisher = connectionPublisher;
    }
    public List<Student> findClassmates(String type, String query) {
        MatchingStrategy strategy = strategyFactory.createStrategy(type);
        return catalog.findAll().stream().filter(student -> strategy.matches(student, query)).toList();
    }
    public StudyResource findResource(String subject) {
        boolean subjectExists = catalog.findAll().stream()
                .anyMatch(student -> student.subject().equalsIgnoreCase(subject.trim()));
        if (!subjectExists) throw new SubjectNotFoundException(subject);
        return resourceProvider.findResource(subject);
    }
    public ConnectionRequest connect(String studentId) {
        Student student = catalog.findById(studentId).orElseThrow(() -> new StudentNotFoundException(studentId));
        ConnectionRequest request = new ConnectionRequestBuilder().setStudent(student).build();
        connectionPublisher.publish(request);
        return request;
    }
}
