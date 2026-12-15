package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:project-controller-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
@AutoConfigureMockMvc
@Transactional
class ProjectControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Test
    void supportsProjectCrudAndSearchOperations() throws Exception {
        Skill java = skillRepository.save(new Skill("Java", "Programming"));
        Developer owner = new Developer();
        owner.setName("Project Owner");
        owner.setEmail("owner@example.com");
        owner.setPhoneNumber("5550000100");
        owner.setBio("Builds software");
        owner.addSkill(java);
        owner = developerRepository.save(owner);

        String createBody = """
                {
                  "title": "Initial project",
                  "description": "Initial description",
                  "ownerId": %d
                }
                """.formatted(owner.getDeveloperId());

        String response = mockMvc.perform(post("/api/v1/projects")
                        .contentType("application/json")
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Initial project"))
                .andExpect(jsonPath("$.status").value(ProjectStatus.OPEN.name()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long projectId = Long.parseLong(
                com.jayway.jsonpath.JsonPath.read(response, "$.id").toString());

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId));

        String updateBody = """
                {
                  "title": "Revised project",
                  "description": "Revised description",
                  "status": "IN_PROGRESS",
                  "ownerId": %d
                }
                """.formatted(owner.getDeveloperId());
        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType("application/json")
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Revised project"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType("application/json")
                        .content("{\"title\":\"Patched project\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Patched project"))
                .andExpect(jsonPath("$.description").value("Revised description"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", owner.getDeveloperId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void rejectsIncompleteFullUpdates() throws Exception {
        mockMvc.perform(put("/api/v1/projects/1")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Incomplete update",
                                  "description": "Missing required full-update fields"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void distinguishesMissingOwnersFromNullPatchFieldsAndUnknownProjects() throws Exception {
        Developer owner = createOwner();
        Project project = new Project();
        project.setTitle("Existing project");
        project.setDescription("Existing description");
        project.setStatus(ProjectStatus.OPEN);
        project.setOwner(owner);
        project = projectRepository.save(project);
        Long projectId = project.getProjectId();

        mockMvc.perform(get("/api/v1/projects/{id}", 999999))
                .andExpect(status().isNotFound());

        String missingOwnerUpdate = """
                {
                  "title": "Changed",
                  "description": "Changed description",
                  "status": "OPEN",
                  "ownerId": 999999
                }
                """;
        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType("application/json")
                        .content(missingOwnerUpdate))
                .andExpect(status().isNotFound());

        String nullStatusUpdate = """
                {
                  "title": "Changed",
                  "description": "Changed description",
                  "status": null,
                  "ownerId": %d
                }
                """.formatted(owner.getDeveloperId());
        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType("application/json")
                        .content(nullStatusUpdate))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType("application/json")
                        .content("{\"description\":null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType("application/json")
                        .content("{\"ownerId\":999999}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Existing project"))
                .andExpect(jsonPath("$.description").value("Existing description"));
    }

    @Test
    void handlesMissingCreateOwnerValidationErrorsMemberSkillSearchAndOwnerReassignment() throws Exception {
        mockMvc.perform(post("/api/v1/projects")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Orphan project",
                                  "description": "Owner does not exist",
                                  "ownerId": 999999
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/projects")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "   ",
                                  "description": "Missing owner"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/projects/{id}", 999999)
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Unknown",
                                  "description": "Project does not exist",
                                  "status": "OPEN",
                                  "ownerId": 999999
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/v1/projects/{id}", 999999)
                        .contentType("application/json")
                        .content("{\"title\":\"Unknown\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", 999999))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        Developer owner = createOwner();
        Developer newOwner = new Developer();
        newOwner.setName("New Owner");
        newOwner.setEmail("new-owner@example.com");
        newOwner.setPhoneNumber("5550000101");
        newOwner.setBio("Co-maintainer");
        Skill kotlin = skillRepository.save(new Skill("Kotlin", "Programming"));
        newOwner.addSkill(kotlin);
        newOwner = developerRepository.save(newOwner);

        Project project = new Project();
        project.setTitle("Team project");
        project.setDescription("Includes skilled member");
        project.setStatus(ProjectStatus.OPEN);
        project.setOwner(owner);
        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setDeveloper(newOwner);
        member.setMemberRole(MemberRole.CONTRIBUTOR);
        project.getMembers().add(member);
        project = projectRepository.save(project);

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "kotlin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(project.getProjectId()));

        for (String invalidPatch : new String[]{
                "{\"title\":null}",
                "{\"title\":\"   \"}",
                "{\"description\":\"   \"}",
                "{\"status\":null}",
                "{\"ownerId\":null}"
        }) {
            mockMvc.perform(patch("/api/v1/projects/{id}", project.getProjectId())
                            .contentType("application/json")
                            .content(invalidPatch))
                    .andExpect(status().isBadRequest());
        }

        mockMvc.perform(patch("/api/v1/projects/{id}", project.getProjectId())
                        .contentType("application/json")
                        .content("{\"ownerId\":" + newOwner.getDeveloperId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(newOwner.getDeveloperId()))
                .andExpect(jsonPath("$.ownerName").value("New Owner"));
    }

    private Developer createOwner() {
        Developer owner = new Developer();
        owner.setName("Project Owner");
        owner.setEmail("owner@example.com");
        owner.setPhoneNumber("5550000100");
        owner.setBio("Builds software");
        return developerRepository.save(owner);
    }
}
