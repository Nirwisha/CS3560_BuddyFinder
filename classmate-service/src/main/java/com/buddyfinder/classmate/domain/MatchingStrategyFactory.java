package com.buddyfinder.classmate.domain;

import org.springframework.stereotype.Component;

@Component
public class MatchingStrategyFactory {
    public MatchingStrategy createStrategy(String type) {
        return switch (type.toLowerCase()) {
            case "subject" -> new SubjectMatchingStrategy();
            case "name" -> new NameMatchingStrategy();
            default -> throw new InvalidMatchTypeException(type);
        };
    }
}
