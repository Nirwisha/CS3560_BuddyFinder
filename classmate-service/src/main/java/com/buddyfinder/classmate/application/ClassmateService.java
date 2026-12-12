package com.buddyfinder.classmate.application;

import com.buddyfinder.classmate.domain.ConnectionPublisher;
import com.buddyfinder.classmate.domain.ConnectionRequest;
import com.buddyfinder.classmate.domain.ConnectionRequestBuilder;
import com.buddyfinder.classmate.domain.MatchingStrategy;
import com.buddyfinder.classmate.domain.MatchingStrategyFactory;
import com.buddyfinder.classmate.domain.ResourceProvider;
import com.buddyfinder.classmate.domain.Student;
import com.buddyfinder.classmate.domain.StudentCatalog;
import com.buddyfinder.classmate.domain.StudentNotFoundException;
import com.buddyfinder.classmate.domain.StudyResource;
import com.buddyfinder.classmate.domain.SubjectNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassmateService {
    private final StudentCatalog catalog;
    private final MatchingStrategyFactory strategyFactory;
    private final ResourceProvider resourceProvider;
    private final ConnectionPublisher connectionPublisher;

    public ClassmateService(
            StudentCatalog catalog,
            MatchingStrategyFactory strategyFactory,
            ResourceProvider resourceProvider,
            ConnectionPublisher connectionPublisher) {
        this.catalog = catalog;
        this.strategyFactory = strategyFactory;
        this.resourceProvider = resourceProvider;
        this.connectionPublisher = connectionPublisher;
    }

    public List<Student> findClassmates(String type, String query) {
        MatchingStrategy strategy = strategyFactory.createStrategy(type);
        return catalog.findAll()
                .stream()
                .filter(student -> strategy.matches(student, query))
                .toList();
    }

    public StudyResource findResource(String subject) {
        if (!catalog.subjectExists(subject)) {
            throw new SubjectNotFoundException(subject);
        }
        return resourceProvider.findResource(subject);
    }

    public ConnectionRequest connect(String studentId) {
        Student student = catalog.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        ConnectionRequest request = new ConnectionRequestBuilder()
                .setStudent(student)
                .build();
        connectionPublisher.publish(request);
        return request;
    }
}
