package com.devconnect.DevConnect.core;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectView(
        long id,
        String name,
        String description,
        List<String> techStack,
        String status,
        String repositoryUrl,
        String liveUrl,
        Long ownerId,
        Owner owner,
        List<Long> memberIds,
        List<Member> members,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record Owner(long id, String name, String email) {}
    public record Member(long developerId, String developerName, String role) {}
}
