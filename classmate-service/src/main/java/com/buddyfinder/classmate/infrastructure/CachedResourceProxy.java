package com.buddyfinder.classmate.infrastructure;

import com.buddyfinder.classmate.domain.ResourceProvider;
import com.buddyfinder.classmate.domain.StudyResource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Primary
public class CachedResourceProxy implements ResourceProvider {
    private final ResourceProvider resourceProvider;
    private final Map<String, StudyResource> cache = new ConcurrentHashMap<>();

    public CachedResourceProxy(OpenLibraryAdapter resourceProvider) {
        this.resourceProvider = resourceProvider;
    }

    @Override
    public StudyResource findResource(String subject) {
        String cacheKey = subject.trim().toLowerCase();
        return cache.computeIfAbsent(cacheKey, ignored -> resourceProvider.findResource(subject));
    }
}
