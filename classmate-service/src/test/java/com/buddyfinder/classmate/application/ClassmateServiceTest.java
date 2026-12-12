package com.buddyfinder.classmate.application;

import com.buddyfinder.classmate.domain.ConnectionPublisher;
import com.buddyfinder.classmate.domain.ConnectionRequest;
import com.buddyfinder.classmate.domain.MatchingStrategyFactory;
import com.buddyfinder.classmate.domain.ResourceProvider;
import com.buddyfinder.classmate.domain.Student;
import com.buddyfinder.classmate.domain.StudentCatalog;
import com.buddyfinder.classmate.domain.StudentNotFoundException;
import com.buddyfinder.classmate.domain.StudyResource;
import com.buddyfinder.classmate.domain.SubjectNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ClassmateServiceTest {
    @Test
    public void testFindClassmatesBySubject() {
        ClassmateService service = createService(mock(ResourceProvider.class), mock(ConnectionPublisher.class));

        int expected = 2;
        int actual = service.findClassmates("subject", "Computer Science").size();

        assertEquals(expected, actual);
    }

    @Test
    public void testFindClassmatesByName() {
        ClassmateService service = createService(mock(ResourceProvider.class), mock(ConnectionPublisher.class));

        List<Student> expected = List.of(new Student("S-1", "Alex", "Computer Science"));
        List<Student> actual = service.findClassmates("name", "Alex");

        assertEquals(expected, actual);
    }

    @Test
    public void testFindResourceForUnknownSubjectThrowsSubjectNotFoundException() {
        ResourceProvider resourceProvider = mock(ResourceProvider.class);
        ClassmateService service = createService(resourceProvider, mock(ConnectionPublisher.class));

        SubjectNotFoundException exception = assertThrows(
                SubjectNotFoundException.class,
                () -> service.findResource("Chemistry"));
        String expectedMessage = "Subject not found: Chemistry";
        String actualMessage = exception.getMessage();

        assertEquals(expectedMessage, actualMessage);
        verify(resourceProvider, never()).findResource("Chemistry");
    }

    @Test
    public void testFindResourceDelegatesToResourceProvider() {
        ResourceProvider resourceProvider = mock(ResourceProvider.class);
        StudyResource resource = new StudyResource("Clean Code");
        when(resourceProvider.findResource("Computer Science")).thenReturn(resource);
        ClassmateService service = createService(resourceProvider, mock(ConnectionPublisher.class));

        StudyResource expected = resource;
        StudyResource actual = service.findResource("Computer Science");

        assertEquals(expected, actual);
    }

    @Test
    public void testConnectPublishesConnectionRequest() {
        ConnectionPublisher connectionPublisher = mock(ConnectionPublisher.class);
        ClassmateService service = createService(mock(ResourceProvider.class), connectionPublisher);

        ConnectionRequest actual = service.connect("1");

        assertEquals("S-1", actual.studentId());
        verify(connectionPublisher).publish(actual);
    }

    @Test
    public void testConnectWithUnknownStudentThrowsStudentNotFoundException() {
        ConnectionPublisher connectionPublisher = mock(ConnectionPublisher.class);
        ClassmateService service = createService(mock(ResourceProvider.class), connectionPublisher);

        StudentNotFoundException exception = assertThrows(
                StudentNotFoundException.class,
                () -> service.connect("99"));
        String expectedMessage = "Student not found: 99";
        String actualMessage = exception.getMessage();

        assertEquals(expectedMessage, actualMessage);
        verify(connectionPublisher, never()).publish(org.mockito.ArgumentMatchers.any());
    }

    private ClassmateService createService(
            ResourceProvider resourceProvider,
            ConnectionPublisher connectionPublisher) {
        return new ClassmateService(
                new StudentCatalog(),
                new MatchingStrategyFactory(),
                resourceProvider,
                connectionPublisher);
    }
}
