package com.devconnect.DevConnect.core;

import java.time.LocalDateTime;
import java.util.List;

public record DeveloperView(
        long id,
        String name,
        String phoneNumber,
        String email,
        String bio,
        String city,
        List<String> skills,
        String linkedInURL,
        String githubInURL,
        Double yearsOfExperience,
        LocalDateTime createdAt
) {}
