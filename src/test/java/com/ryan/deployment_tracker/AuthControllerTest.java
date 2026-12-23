package com.ryan.deployment_tracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.ryan.deployment_tracker.entity.AppUser;
import com.ryan.deployment_tracker.repository.AppUserRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Test
    void shouldNotAllowRegistrationAsAdmin() throws Exception{

        String userJson = """
            {
                "username": "securitytest-admin",
                "password": "password123",
                "role": "ADMIN"
            }
        """;

        mockMvc.perform(post("/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(userJson))
            .andExpect(status().isCreated());

        AppUser user = appUserRepository.findByUsername("securitytest-admin").orElseThrow();

        assertEquals("USER", user.getRole());
    }

    @Test
    void shouldRejectDuplicateUsername() throws Exception{

        String userJson = """
            {
                "username": "duplicateuser",
                "password": "password123"
            }
        """;

        mockMvc.perform(post("/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(userJson))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(userJson))
            .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectShortPassword() throws Exception {
        
        String userJson = """
            {
                "username": "shortpassword",
                "password": "123"
            }
        """;

        mockMvc.perform(post("/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(userJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectBlankUsername() throws Exception {
        
        String userJson = """
            {
                "username": "   ",
                "password": "password123"
            }
        """;

        mockMvc.perform(post("/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(userJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectBlankPassword() throws Exception {
        
        String userJson = """
            {
                "username": "blankpassword",
                "password": "   "
            }
        """;

        mockMvc.perform(post("/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(userJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectLongPassword() throws Exception {
        String longPassword = "a".repeat(65);

        String userJson = """
            {
                "username": "longpassword",
                "password": "%s"
            }
        """.formatted(longPassword);

        mockMvc.perform(post("/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(userJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldStoreHashedPassword() throws Exception {
        
        String userJson = """
            {
                "username": "hashtestuser",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(userJson))
            .andExpect(status().isCreated());

        AppUser user = appUserRepository.findByUsername("hashtestuser").orElseThrow();

        assertNotEquals("password123", user.getPassword());
    }
}