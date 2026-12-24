package com.ryan.deployment_tracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import org.junit.jupiter.api.BeforeEach;
import com.ryan.deployment_tracker.entity.AppUser;
import com.ryan.deployment_tracker.repository.AppUserRepository;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class DeploymentControllerTest{

    @Autowired
    MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @BeforeEach
    void setup() {
        if (appUserRepository.findByUsername("admin").isEmpty()) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setPassword("password123");
            admin.setRole("ADMIN");

            appUserRepository.save(admin);
        }
    }

    @Test
    void shouldCreateDeployment() throws Exception{
        String deploymentJson = """
            {
                "applicationName": "deployment-tracker",
                "enviornment": "dev",
                "version": "1.0.0",
                "status": "SUCCESS",
                "description": "Test deployment description"
            }
            """;

            mockMvc.perform(post("/deployments")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(deploymentJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicationName").value("deployment-tracker"))
                .andExpect(jsonPath("$.enviornment").value("dev"))
                .andExpect(jsonPath("$.description").value("Test deployment description"));
    }

    @Test
    void shouldRejectDeploymentWithBlankApplicationName() throws Exception{

        String deploymentJson = """
            {
                "applicationName": "",
                "enviornment": "dev",
                "version": "1.0.0",
                "status": "SUCCESS"
            }""";

        mockMvc.perform(post("/deployments")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(deploymentJson))
            .andExpect(status().isBadRequest());
        
    }

    @Test
    void shouldDeleteDeployment() throws Exception{

        String deploymentJson = """
            {
                "applicationName": "delete-test",
                "enviornment": "dev",
                "version": "1.0.0",
                "status": "SUCCESS"
            }
        """;

        String response = mockMvc.perform(post("/deployments")
        .with(csrf())
        .contentType(MediaType.APPLICATION_JSON)
        .content(deploymentJson))
        .andExpect(status().isCreated())
        .andReturn()
        .getResponse()
        .getContentAsString();

        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
            .matcher(response);

        matcher.find();
        Long id = Long.parseLong(matcher.group(1));

        mockMvc.perform(delete("/deployments/" + id)
            .with(csrf()))
            .andExpect(status().isNoContent());
    }

    @Test
    void shouldPreventRegularUserFromDeletingDeployment() throws Exception {

        String deploymentJson = """
            {
                "applicationName": "ownership-test",
                "enviornment": "dev",
                "version": "1.0.0",
                "status": "SUCCESS"
            }
        """;

        String response = mockMvc.perform(post("/deployments")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(deploymentJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
            .matcher(response);

        matcher.find();
        Long id = Long.parseLong(matcher.group(1));

        mockMvc.perform(delete("/deployments/" + id)
            .with(user("regularuser").roles("USER"))
            .with(csrf()))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldGetDeploymentById() throws Exception{

        String deploymentJson = """
            {
                "applicationName": "get-test",
                "enviornment": "dev",
                "version": "1.0.0",
                "status": "SUCCESS",
                "description": "Test deployment description"
            }
        """;

        String response = mockMvc.perform(post("/deployments")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(deploymentJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

         Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
            .matcher(response);

        matcher.find();
        Long id = Long.parseLong(matcher.group(1));

        mockMvc.perform(get("/deployments/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.applicationName").value("get-test"))
            .andExpect(jsonPath("$.enviornment").value("dev"));
    }

    @Test
    void shouldPreventUserFromGettingAnotherUsersDeployment() throws Exception {

        String deploymentJson = """
            {
                "applicationName": "private-test",
                "enviornment": "dev",
                "version": "1.0.0",
                "status": "SUCCESS"
            }
        """;

        String response = mockMvc.perform(post("/deployments")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(deploymentJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
                .matcher(response);

        matcher.find();
        Long id = Long.parseLong(matcher.group(1));

        mockMvc.perform(get("/deployments/" + id)
            .with(user("otheruser").roles("USER")))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateDeployment() throws Exception {

        String deploymentJson = """
            {
                "applicationName": "update-test",
                "enviornment": "dev",
                "version": "1.0.0",
                "status": "SUCCESS",
                "description": "Original description"
            }
        """;

        String response = mockMvc.perform(post("/deployments")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(deploymentJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
            .matcher(response);

        matcher.find();
        Long id = Long.parseLong(matcher.group(1));

        String updateJson = """
            {
                "applicationName": "updated-test",
                "enviornment": "prod",
                "version": "2.0.0",
                "status": "SUCCESS",
                "description": "Updated description"
            }
        """;

        mockMvc.perform(put("/deployments/" + id)
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(updateJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.applicationName").value("updated-test"))
            .andExpect(jsonPath("$.enviornment").value("prod"))
            .andExpect(jsonPath("$.version").value("2.0.0"))
            .andExpect(jsonPath("$.description").value("Updated description"));
    }

    @Test
    void shouldPreventAdminFromUpdatingAnotherAdminsDeployment() throws Exception {
        
        String deploymentJson = """
            {
                "applicationName": "private-update",
                "enviornment": "dev",
                "version": "1.0.0",
                "status": "SUCCESS"
            }
            """;

        String response = mockMvc.perform(post("/deployments")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(deploymentJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
            .matcher(response);

        matcher.find();
        Long id = Long.parseLong(matcher.group(1));

        String updateJson = """
            {
                "applicationName": "unauthorized-update",
                "enviornment": "prod",
                "version": "2.0.0",
                "status": "SUCCESS"
            }
            """;

        mockMvc.perform(put("/deployments/" + id)
            .with(user("otheradmin").roles("ADMIN"))
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(updateJson))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldPreventAdminFromDeletingAnotherAdminsDeployment() throws Exception {
        
        String deploymentJson = """
            {
                "applicationName": "private-delete",
                "enviornment": "dev",
                "version": "1.0.0",
                "status": "SUCCESS"
            }
            """;

        String response = mockMvc.perform(post("/deployments")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(deploymentJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
            .matcher(response);

        matcher.find();
        Long id = Long.parseLong(matcher.group(1));

        mockMvc.perform(delete("/deployments/" + id)
            .with(user("otheradmin").roles("ADMIN"))
            .with(csrf()))
            .andExpect(status().isNotFound());
    }
}