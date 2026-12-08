package com.academicerp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// The one place that holds the min/max number of courses (values from application.properties).
@Component
public class SelectionRules {

    private final int minCourses;
    private final int maxCourses;

    public SelectionRules(@Value("${app.selection.min-courses}") int minCourses,
                          @Value("${app.selection.max-courses}") int maxCourses) {
        this.minCourses = minCourses;
        this.maxCourses = maxCourses;
    }

    public int getMinCourses() { return minCourses; }
    public int getMaxCourses() { return maxCourses; }

    public boolean isValidCount(long count) {
        return count >= minCourses && count <= maxCourses;
    }
}
