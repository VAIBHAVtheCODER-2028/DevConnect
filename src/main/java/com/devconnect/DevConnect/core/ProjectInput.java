package com.devconnect.DevConnect.core;

import java.util.List;

public final class ProjectInput extends SubmittedFields {
    private String name;
    private String description;
    private String status = "OPEN";
    private String repository;
    private String website;
    private List<String> stack;
    private Long ownerId;
    private List<Long> memberIds;

    public void setName(String value)           { name = supplied("name", value); }
    public void setDescription(String value)    { description = supplied("description", value); }
    public void setStatus(String value)         { status = supplied("status", value); }
    public void setRepositoryUrl(String value)  { repository = supplied("repositoryUrl", value); }
    public void setLiveUrl(String value)        { website = supplied("liveUrl", value); }
    public void setTechStack(List<String> tags) { stack = supplied("techStack", tags); }
    public void setOwnerId(Long id)             { ownerId = supplied("ownerId", id); }
    public void setMemberIds(List<Long> ids)    { memberIds = supplied("memberIds", ids); }

    void apply(Project project, boolean replace, People people, SkillCatalog catalog) {
        if (replace || has("name")) project.name = required("name", name);
        if (replace || has("status")) project.status = required("status", status);
        if (replace || has("description")) project.description = description;
        if (replace || has("repositoryUrl")) project.repository = repository;
        if (replace || has("liveUrl")) project.website = website;
        if (replace || has("ownerId")) {
            project.owner = ownerId == null ? null : people.get(ownerId);
        }
        if (replace || has("memberIds")) {
            project.setTeam(people.inOrder(memberIds));
        }
        if (replace || has("techStack")) catalog.assign(project.stack, stack);
        project.markUpdated();
    }
}
