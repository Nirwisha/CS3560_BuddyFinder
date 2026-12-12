package com.buddyfinder.classmate.infrastructure;

import com.buddyfinder.classmate.domain.ResourceProvider;
import com.buddyfinder.classmate.domain.StudyResource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Proxy adds an in-memory cache around the external resource provider.
@Component
@Primary
public class CachedResourceProxy implements ResourceProvider {
    private final ResourceProvider resourceProvider;
    private final Map<String, StudyResource> cache = new ConcurrentHashMap<>();

    public CachedResourceProxy(OpenLibraryAdapter resourceProvider) { this.resourceProvider = resourceProvider; }
    @Override public StudyResource findResource(String subject) {
        String key = subject.trim().toLowerCase();
        return cache.computeIfAbsent(key, ignored -> resourceProvider.findResource(subject));
    }
}
