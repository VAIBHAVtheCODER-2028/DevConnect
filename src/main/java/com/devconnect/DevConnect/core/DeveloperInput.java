package com.devconnect.DevConnect.core;

import java.util.List;
import java.util.Locale;

public final class DeveloperInput extends SubmittedFields {
    private String name;
    private String phone;
    private String email;
    private String bio;
    private String city;
    private String linkedIn;
    private String github;
    private Double experience;
    private List<String> skills;

    public void setName(String value)          { name = supplied("name", value); }
    public void setPhoneNumber(String value)   { phone = supplied("phoneNumber", value); }
    public void setEmail(String value)         { email = supplied("email", value); }
    public void setBio(String value)           { bio = supplied("bio", value); }
    public void setCity(String value)          { city = supplied("city", value); }
    public void setLinkedInURL(String value)   { linkedIn = supplied("linkedInURL", value); }
    public void setGithubInURL(String value)   { github = supplied("githubInURL", value); }
    public void setYearsOfExperience(Double n) { experience = supplied("yearsOfExperience", n); }
    public void setSkills(List<String> names)  { skills = supplied("skills", names); }

    void apply(Developer profile, boolean replace, SkillCatalog catalog) {
        if (replace || has("name")) profile.name = required("name", name);
        if (replace || has("phoneNumber")) profile.phone = required("phoneNumber", phone);
        if (replace || has("email")) profile.email = required("email", email).toLowerCase(Locale.ROOT);
        if (replace || has("bio")) profile.bio = bio;
        if (replace || has("city")) profile.city = city;
        if (replace || has("linkedInURL")) profile.linkedIn = linkedIn;
        if (replace || has("githubInURL")) profile.github = github;
        if (replace || has("yearsOfExperience")) profile.experience = experience;
        if (replace || has("skills")) catalog.assign(profile.skills, skills);
    }
}
