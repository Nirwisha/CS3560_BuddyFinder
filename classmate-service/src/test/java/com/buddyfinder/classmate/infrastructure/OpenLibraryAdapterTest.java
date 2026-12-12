package com.buddyfinder.classmate.infrastructure;

import com.buddyfinder.classmate.domain.ResourceNotFoundException;
import com.buddyfinder.classmate.domain.StudyResource;
import com.buddyfinder.classmate.domain.UpstreamUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;

import java.io.IOException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class OpenLibraryAdapterTest {
    private RestTemplate restTemplate;
    private MockRestServiceServer server;
    private OpenLibraryAdapter adapter;

    @BeforeEach
    public void setUp() {
        adapter = new OpenLibraryAdapter(
                new RestTemplateBuilder(),
                "https://openlibrary.test/search.json",
                2000,
                3000);
        restTemplate = new RestTemplate();
        ReflectionTestUtils.setField(adapter, "restTemplate", restTemplate);
        server = MockRestServiceServer.bindTo(restTemplate).build();
    }

    @Test
    public void testSuccessfulResponseReturnsStudyResource() {
        server.expect(once(), requestTo("https://openlibrary.test/search.json?q=Clean%20Code%20Robert%20C.%20Martin&limit=1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"docs\":[{\"title\":\"Clean Code\"}]}",
                        org.springframework.http.MediaType.APPLICATION_JSON));

        StudyResource expected = new StudyResource("Clean Code");
        StudyResource actual = adapter.findResource("Computer Science");

        assertEquals(expected, actual);
        server.verify();
    }

    @Test
    public void testEmptyResponseThrowsResourceNotFoundException() {
        server.expect(requestTo("https://openlibrary.test/search.json?q=Unknown&limit=1"))
                .andRespond(withSuccess("{\"docs\":[]}",
                        org.springframework.http.MediaType.APPLICATION_JSON));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> adapter.findResource("Unknown"));
        String expectedMessage = "No resource found for subject: Unknown";
        String actualMessage = exception.getMessage();

        assertEquals(expectedMessage, actualMessage);
    }

    @Test
    public void testApiFailureThrowsUpstreamUnavailableException() {
        server.expect(requestTo("https://openlibrary.test/search.json?q=Campbell%20Biology&limit=1"))
                .andRespond(withException(new IOException("Open Library unavailable")));

        UpstreamUnavailableException exception = assertThrows(
                UpstreamUnavailableException.class,
                () -> adapter.findResource("Biology"));
        String expectedMessage = "Open Library is unavailable";
        String actualMessage = exception.getMessage();

        assertEquals(expectedMessage, actualMessage);
    }
}
