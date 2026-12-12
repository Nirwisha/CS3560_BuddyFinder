package com.buddyfinder.classmate.acceptance;

import com.buddyfinder.classmate.application.ClassmateService;
import com.buddyfinder.classmate.domain.BrokerUnavailableException;
import com.buddyfinder.classmate.domain.ConnectionRequest;
import com.buddyfinder.classmate.domain.InvalidMatchTypeException;
import com.buddyfinder.classmate.domain.ResourceNotFoundException;
import com.buddyfinder.classmate.domain.Student;
import com.buddyfinder.classmate.domain.StudentNotFoundException;
import com.buddyfinder.classmate.domain.StudyResource;
import com.buddyfinder.classmate.domain.SubjectNotFoundException;
import com.buddyfinder.classmate.domain.UpstreamUnavailableException;
import com.buddyfinder.classmate.web.ApiExceptionHandler;
import com.buddyfinder.classmate.web.ClassmateController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

public class ClassmateAcceptanceTest {
    private ClassmateService classmateService;
    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {
        classmateService = mock(ClassmateService.class);
        mockMvc = standaloneSetup(new ClassmateController(classmateService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    public void testAC1ComputerScienceSearchReturnsAlexAndJordan() throws Exception {
        when(classmateService.findClassmates("subject", "Computer Science"))
                .thenReturn(List.of(
                        new Student("S-1", "Alex", "Computer Science"),
                        new Student("S-2", "Jordan", "Computer Science")));

        MvcResult result = mockMvc.perform(get("/api/classmates")
                        .param("type", "subject")
                        .param("query", "Computer Science"))
                .andExpect(status().isOk())
                .andReturn();
        String expected = "[{\"id\":\"S-1\",\"name\":\"Alex\",\"subject\":\"Computer Science\"},{\"id\":\"S-2\",\"name\":\"Jordan\",\"subject\":\"Computer Science\"}]";
        String actual = result.getResponse().getContentAsString();

        assertEquals(expected, actual);
    }

    @Test
    public void testAC2AlexSearchReturnsAlex() throws Exception {
        when(classmateService.findClassmates("name", "Alex"))
                .thenReturn(List.of(new Student("S-1", "Alex", "Computer Science")));

        MvcResult result = mockMvc.perform(get("/api/classmates")
                        .param("type", "name")
                        .param("query", "Alex"))
                .andExpect(status().isOk())
                .andReturn();
        String expected = "[{\"id\":\"S-1\",\"name\":\"Alex\",\"subject\":\"Computer Science\"}]";
        String actual = result.getResponse().getContentAsString();

        assertEquals(expected, actual);
    }

    @Test
    public void testAC3ChemistrySearchReturnsEmptyList() throws Exception {
        when(classmateService.findClassmates("subject", "Chemistry"))
                .thenReturn(List.of());

        MvcResult result = mockMvc.perform(get("/api/classmates")
                        .param("type", "subject")
                        .param("query", "Chemistry"))
                .andExpect(status().isOk())
                .andReturn();
        String expected = "[]";
        String actual = result.getResponse().getContentAsString();

        assertEquals(expected, actual);
    }

    @Test
    public void testAC4ComputerScienceResourceReturnsBookTitle() throws Exception {
        when(classmateService.findResource("Computer Science"))
                .thenReturn(new StudyResource("Clean Code"));

        mockMvc.perform(get("/api/resources").param("subject", "Computer Science"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    public void testAC5RepeatedResourceRequestReturnsCachedResult() throws Exception {
        StudyResource resource = new StudyResource("Clean Code");
        when(classmateService.findResource("Computer Science")).thenReturn(resource);

        MvcResult firstResult = mockMvc.perform(get("/api/resources")
                        .param("subject", "Computer Science"))
                .andExpect(status().isOk())
                .andReturn();
        MvcResult secondResult = mockMvc.perform(get("/api/resources")
                        .param("subject", "Computer Science"))
                .andExpect(status().isOk())
                .andReturn();
        String firstActual = firstResult.getResponse().getContentAsString();
        String secondActual = secondResult.getResponse().getContentAsString();

        assertEquals(firstActual, secondActual);
    }

    @Test
    public void testAC6UnavailableOpenLibraryReturns502() throws Exception {
        when(classmateService.findResource("Biology"))
                .thenThrow(new UpstreamUnavailableException(new IllegalStateException("offline")));

        mockMvc.perform(get("/api/resources").param("subject", "Biology"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("UPSTREAM_UNAVAILABLE"));
    }

    @Test
    public void testAC7ValidConnectionReturns202() throws Exception {
        when(classmateService.connect("1"))
                .thenReturn(new ConnectionRequest(
                        "request-1", "S-1", "Alex", "Computer Science"));

        mockMvc.perform(post("/api/connections/1"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.studentId").value("S-1"));
    }

    @Test
    public void testAC8UnknownStudentReturns404() throws Exception {
        when(classmateService.connect("99"))
                .thenThrow(new StudentNotFoundException("99"));

        mockMvc.perform(post("/api/connections/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("STUDENT_NOT_FOUND"));
    }

    @Test
    public void testAC9UnavailableRabbitMqReturns503() throws Exception {
        when(classmateService.connect("1"))
                .thenThrow(new BrokerUnavailableException(new IllegalStateException("offline")));

        mockMvc.perform(post("/api/connections/1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("BROKER_UNAVAILABLE"));
    }

    @Test
    public void testInvalidMatchingTypeReturns400() throws Exception {
        when(classmateService.findClassmates(eq("invalid"), eq("Alex")))
                .thenThrow(new InvalidMatchTypeException("invalid"));

        mockMvc.perform(get("/api/classmates")
                        .param("type", "invalid")
                        .param("query", "Alex"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_MATCH_TYPE"));
    }

    @Test
    public void testUnknownSubjectReturns404() throws Exception {
        when(classmateService.findResource("Chemistry"))
                .thenThrow(new SubjectNotFoundException("Chemistry"));

        mockMvc.perform(get("/api/resources").param("subject", "Chemistry"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("SUBJECT_NOT_FOUND"));
    }

    @Test
    public void testMissingResourceReturns404() throws Exception {
        when(classmateService.findResource("Biology"))
                .thenThrow(new ResourceNotFoundException("Biology"));

        mockMvc.perform(get("/api/resources").param("subject", "Biology"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));
    }
}
