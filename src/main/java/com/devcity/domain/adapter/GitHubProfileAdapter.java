package com.devcity.domain.adapter;

import com.devcity.domain.builder.ProjectDossierBuilder;
import com.devcity.domain.model.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Adapter Pattern: Adapts raw external GitHub data structures into
 * clean domain entities (Developer, ProjectDossier, and Skill-Shaped RoomType).
 */
public class GitHubProfileAdapter {

    public Developer adapt(RawGitHubProfile raw) {
        Developer dev = new Developer();
        dev.setId(raw.login != null ? raw.login.toLowerCase() : "dev-" + System.currentTimeMillis());
        dev.setUsername(raw.login != null ? raw.login : "developer");
        dev.setDisplayName(raw.name != null && !raw.name.isBlank() ? raw.name : dev.getUsername());
        dev.setBio(raw.bio != null ? raw.bio : "Software builder exploring DevCity.");
        dev.setAvatarSprite("avatar_blue");
        dev.setPrimaryRole("Software Engineer");
        dev.setLevel(DeveloperLevel.STUDIO);
        dev.setDistrict(CityDistrict.WEB_STREET);
        dev.setPrivacy(ApartmentPrivacy.PUBLIC);
        dev.setHomeAddress("101 Web Street");
        dev.setStatusMessage("Exploring DevCity & building open world ideas!");

        List<ProjectDossier> projects = new ArrayList<>();
        if (raw.repositories != null) {
            for (Map<String, Object> repo : raw.repositories) {
                projects.add(adaptRepository(repo));
            }
        }
        dev.setProjects(projects);
        return dev;
    }

    public ProjectDossier adaptRepository(Map<String, Object> repo) {
        String name = (String) repo.getOrDefault("name", "Project");
        String desc = (String) repo.getOrDefault("description", "No description provided");
        String language = (String) repo.getOrDefault("language", "Java");
        int stars = repo.containsKey("stargazers_count") ? ((Number) repo.get("stargazers_count")).intValue() : 0;
        int forks = repo.containsKey("forks_count") ? ((Number) repo.get("forks_count")).intValue() : 0;
        String htmlUrl = (String) repo.getOrDefault("html_url", "https://github.com");

        RoomType category = inferRoomCategory(language, desc);
        ProjectDossierBuilder builder = new ProjectDossierBuilder();
        builder.id(name.toLowerCase().replaceAll("[^a-z0-9]", "-"))
               .title(name)
               .summary(desc != null ? desc : "A software system.")
               .purpose("Streamline developer productivity and showcase modular engineering.")
               .architectureNotes("Built with layered modular design and clean encapsulation.")
               .platform("Cross-Platform / Cloud")
               .status(ProjectStatus.ACTIVE)
               .role("Creator & Lead Architect")
               .category(category)
               .repositoryUrl(htmlUrl)
               .metrics(stars, forks, 85)
               .addTool(language);

        if ("Java".equalsIgnoreCase(language)) {
            builder.tools(Arrays.asList("Java 17", "Spring Boot", "Maven", "JUnit 5"));
            builder.addPattern("Composite").addPattern("Strategy").addPattern("Builder");
        } else if ("Rust".equalsIgnoreCase(language)) {
            builder.tools(Arrays.asList("Rust", "Cargo", "Bevy Engine", "Tokio"));
            builder.addPattern("Entity-Component-System (ECS)").addPattern("Adapter");
        } else if ("Python".equalsIgnoreCase(language)) {
            builder.tools(Arrays.asList("Python 3", "PyTorch", "FastAPI", "NumPy"));
            builder.addPattern("Factory").addPattern("Strategy");
        } else if ("TypeScript".equalsIgnoreCase(language) || "JavaScript".equalsIgnoreCase(language)) {
            builder.tools(Arrays.asList("TypeScript", "React", "Vite", "TailwindCSS"));
            builder.addPattern("Observer").addPattern("Composite");
        }

        return builder.build();
    }

    private RoomType inferRoomCategory(String language, String description) {
        String text = ((language != null ? language : "") + " " + (description != null ? description : "")).toLowerCase();
        if (text.contains("react") || text.contains("vue") || text.contains("css") || text.contains("ui") || text.contains("frontend")) {
            return RoomType.STUDIO;
        } else if (text.contains("ai") || text.contains("ml") || text.contains("data") || text.contains("model") || text.contains("vision")) {
            return RoomType.LAB;
        } else if (text.contains("ctf") || text.contains("security") || text.contains("crypto") || text.contains("exploit")) {
            return RoomType.VAULT;
        } else if (text.contains("algorithm") || text.contains("leetcode") || text.contains("competitive") || text.contains("cp")) {
            return RoomType.DOJO;
        } else if (text.contains("docker") || text.contains("k8s") || text.contains("devops") || text.contains("ci") || text.contains("cloud")) {
            return RoomType.GARAGE;
        }
        return RoomType.SERVER_ROOM;
    }
}
