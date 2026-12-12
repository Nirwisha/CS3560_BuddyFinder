package com.buddyfinder.classmate.infrastructure;

import com.buddyfinder.classmate.domain.StudyResource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CachedResourceProxyTest {
    @Test
    public void testRepeatedResourceRequestUsesCache() {
        OpenLibraryAdapter adapter = mock(OpenLibraryAdapter.class);
        StudyResource resource = new StudyResource("Clean Code");
        when(adapter.findResource("Computer Science")).thenReturn(resource);
        CachedResourceProxy proxy = new CachedResourceProxy(adapter);

        StudyResource expected = resource;
        StudyResource firstActual = proxy.findResource("Computer Science");
        StudyResource secondActual = proxy.findResource("computer science");

        assertEquals(expected, firstActual);
        assertEquals(expected, secondActual);
        verify(adapter, times(1)).findResource("Computer Science");
    }
}
