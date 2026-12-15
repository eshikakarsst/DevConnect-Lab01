package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:developer-controller-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
@AutoConfigureMockMvc
@Transactional
class DeveloperControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private SkillRepository skillRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void patchesOnlySuppliedFieldsAndRejectsNullForRequiredFields() throws Exception {
        Developer developer = createDeveloper("Original Name", "original@example.com", "5550000200");

        mockMvc.perform(patch("/api/v1/developers/{id}", developer.getDeveloperId())
                        .contentType("application/json")
                        .content("{\"name\":\"Updated Name\",\"city\":\"Toronto\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.email").value("original@example.com"));

        mockMvc.perform(patch("/api/v1/developers/{id}", developer.getDeveloperId())
                        .contentType("application/json")
                        .content("{\"bio\":null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/developers/{id}", developer.getDeveloperId())
                        .contentType("application/json")
                        .content("{\"city\":null}"))
                .andExpect(status().isOk());

        Developer persisted = developerRepository.findById(developer.getDeveloperId()).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("Updated Name", persisted.getName());
        org.junit.jupiter.api.Assertions.assertNull(persisted.getCity());
    }

    @Test
    void returnsNotFoundForUnknownIdsAndConflictForDuplicatePutValues() throws Exception {
        Developer first = createDeveloper("First Developer", "first@example.com", "5550000201");
        Developer second = createDeveloper("Second Developer", "second@example.com", "5550000202");

        mockMvc.perform(get("/api/v1/developers/{id}", 999999))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/v1/developers/{id}", 999999)
                        .contentType("application/json")
                        .content(developerJson("Missing Developer", "missing@example.com", "5550000203")))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/v1/developers/{id}", 999999)
                        .contentType("application/json")
                        .content("{\"name\":\"Unknown\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/v1/developers/{id}", first.getDeveloperId())
                        .contentType("application/json")
                        .content(developerJson(
                                "First Developer", second.getEmail(), "5550000204")))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsDuplicateCreateValuesAndReturnsMatchingAndEmptySearchResults() throws Exception {
        Skill java = skillRepository.save(new Skill("Java", "Programming"));
        Developer existing = createDeveloper("Skilled Developer", "skilled@example.com", "5550000205");
        existing.addSkill(java);
        developerRepository.save(existing);

        mockMvc.perform(post("/api/v1/developers")
                        .contentType("application/json")
                        .content(developerJson("Duplicate Email", existing.getEmail(), "5550000206")))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/developers")
                        .contentType("application/json")
                        .content(developerJson("Duplicate Phone", "new@example.com", existing.getPhoneNumber())))
                .andExpect(status().isConflict());

        existing.setGithubInURL("shared-handle");
        existing.setLinkedInURL("https://www.linkedin.com/in/shared-profile");
        developerRepository.save(existing);
        mockMvc.perform(post("/api/v1/developers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Duplicate Social URLs",
                                  "email": "social@example.com",
                                  "phoneNumber": "5550000208",
                                  "bio": "Developer profile",
                                  "yearsOfExperience": 3.0,
                                  "gitHubUrl": "shared-handle",
                                  "linkedInUrl": "https://www.linkedin.com/in/shared-profile"
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void listsDevelopersAndPersistsRowsAfterClearingThePersistenceContext() throws Exception {
        Developer developer = createDeveloper("Persistent Developer", "persist@example.com", "5550000207");
        Long developerId = developer.getDeveloperId();

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        developerRepository.flush();
        entityManager.clear();
        org.junit.jupiter.api.Assertions.assertTrue(
                developerRepository.findById(developerId).isPresent());
    }

    @Test
    void createsGetsReplacesAndValidatesDevelopers() throws Exception {
        String createBody = """
                {
                  "name": "Ada Lovelace",
                  "email": "ada@example.com",
                  "phoneNumber": "5550000210",
                  "bio": "Analytical Engine pioneer",
                  "yearsOfExperience": 5.5,
                  "gitHubUrl": "ada-lovelace",
                  "linkedInUrl": "https://www.linkedin.com/in/ada-lovelace"
                }
                """;

        String createdResponse = mockMvc.perform(post("/api/v1/developers")
                        .contentType("application/json")
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.githubUrl").value("ada-lovelace"))
                .andExpect(jsonPath("$.linkedinUrl").value("https://www.linkedin.com/in/ada-lovelace"))
                .andExpect(jsonPath("$.skills", hasSize(0)))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long developerId = Long.parseLong(
                com.jayway.jsonpath.JsonPath.read(createdResponse, "$.id").toString());

        mockMvc.perform(get("/api/v1/developers/{id}", developerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(developerId))
                .andExpect(jsonPath("$.name").value("Ada Lovelace"));

        String replaceBody = """
                {
                  "name": "Ada Byron",
                  "email": "ada.byron@example.com",
                  "phoneNumber": "5550000211",
                  "bio": "Mathematician and writer",
                  "yearsOfExperience": 6.0
                }
                """;

        mockMvc.perform(put("/api/v1/developers/{id}", developerId)
                        .contentType("application/json")
                        .content(replaceBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ada Byron"))
                .andExpect(jsonPath("$.email").value("ada.byron@example.com"))
                .andExpect(jsonPath("$.yearsOfExperience").value(6.0))
                .andExpect(jsonPath("$.githubUrl").isEmpty())
                .andExpect(jsonPath("$.linkedinUrl").isEmpty());

        mockMvc.perform(post("/api/v1/developers")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Missing Experience",
                                  "email": "missing-exp@example.com",
                                  "phoneNumber": "5550000212",
                                  "bio": "Profile"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/developers/{id}", developerId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Invalid Phone",
                                  "email": "ada.byron@example.com",
                                  "phoneNumber": "123",
                                  "bio": "Profile",
                                  "yearsOfExperience": 2.0
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDuplicateAndInvalidPatchValuesAndClearsOptionalFields() throws Exception {
        Developer first = createDeveloper("First Patch", "first-patch@example.com", "5550000220");
        first.setGithubInURL("first-gh");
        first.setLinkedInURL("https://www.linkedin.com/in/first-patch");
        first = developerRepository.save(first);

        Developer second = createDeveloper("Second Patch", "second-patch@example.com", "5550000221");
        second.setGithubInURL("second-gh");
        second.setLinkedInURL("https://www.linkedin.com/in/second-patch");
        second = developerRepository.save(second);

        mockMvc.perform(patch("/api/v1/developers/{id}", first.getDeveloperId())
                        .contentType("application/json")
                        .content("{\"email\":\"" + second.getEmail() + "\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/v1/developers/{id}", first.getDeveloperId())
                        .contentType("application/json")
                        .content("{\"phoneNumber\":\"" + second.getPhoneNumber() + "\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/v1/developers/{id}", first.getDeveloperId())
                        .contentType("application/json")
                        .content("{\"gitHubUrl\":\"second-gh\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/v1/developers/{id}", first.getDeveloperId())
                        .contentType("application/json")
                        .content("{\"linkedInUrl\":\"https://www.linkedin.com/in/second-patch\"}"))
                .andExpect(status().isConflict());

        for (String invalidPatch : new String[]{
                "{\"name\":null}",
                "{\"email\":null}",
                "{\"phoneNumber\":null}",
                "{\"name\":\"   \"}",
                "{\"bio\":\"   \"}"
        }) {
            mockMvc.perform(patch("/api/v1/developers/{id}", first.getDeveloperId())
                            .contentType("application/json")
                            .content(invalidPatch))
                    .andExpect(status().isBadRequest());
        }

        mockMvc.perform(patch("/api/v1/developers/{id}", first.getDeveloperId())
                        .contentType("application/json")
                        .content("{\"yearsOfExperience\":null,\"gitHubUrl\":null,\"linkedInUrl\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yearsOfExperience").isEmpty())
                .andExpect(jsonPath("$.githubUrl").isEmpty())
                .andExpect(jsonPath("$.linkedinUrl").isEmpty());
    }

    private Developer createDeveloper(String name, String email, String phoneNumber) {
        Developer developer = new Developer();
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio("Developer profile");
        developer.setYearsOfExperience(3.0);
        return developerRepository.save(developer);
    }

    private String developerJson(String name, String email, String phoneNumber) {
        return """
                {
                  "name": "%s",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "Developer profile",
                  "yearsOfExperience": 3.0
                }
                """.formatted(name, email, phoneNumber);
    }
}
