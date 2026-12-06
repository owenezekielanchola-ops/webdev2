package com.example.tasktracker.api;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.tasktracker.model.Owner;
import com.example.tasktracker.repository.OwnerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiSecurityMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OwnerRepository ownerRepository;

    @Test
    void publicHealthEndpoint_returns200DatabaseUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("UP"));
    }

    @Test
    void anonymousGetPets_returns401() throws Exception {
        mockMvc.perform(get("/api/pets"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void readerPostOwnerWithValidCsrf_returns403() throws Exception {
        mockMvc.perform(post("/api/owners")
                        .with(user("staff_reader").roles("READER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Test\",\"phone\":\"09171112222\",\"email\":\"t@example.test\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void managerPostOwnerWithoutCsrf_returns403() throws Exception {
        mockMvc.perform(post("/api/owners")
                        .with(user("clinic_manager").roles("MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Test\",\"phone\":\"09171112222\",\"email\":\"t@example.test\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Invalid or missing CSRF token"));
    }

    @Test
    void managerPostOwnerInvalidPayload_returns400FieldErrors() throws Exception {
        mockMvc.perform(post("/api/owners")
                        .with(user("clinic_manager").roles("MANAGER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"\",\"phone\":\"123\",\"email\":\"bad\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void managerGetPetsInvalidSortField_returns400() throws Exception {
        mockMvc.perform(get("/api/pets?sort=nonExistentField")
                        .with(user("clinic_manager").roles("MANAGER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void managerCreatePetWithPaddedDuplicateMicrochip_returns409Duplicate() throws Exception {
        mockMvc.perform(post("/api/pets")
                        .with(user("clinic_manager").roles("MANAGER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"microchipNumber\":\" MC-1001 \",\"name\":\"Dup\",\"species\":\"Dog\",\"ownerId\":1}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Microchip number already exists: MC-1001"));
    }

    @Test
    void managerCreateAndDeleteOwner_persistsAndDeletes204() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/owners")
                        .with(user("clinic_manager").roles("MANAGER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"MockMvc Owner\",\"phone\":\"09176667788\",\"email\":\"mockmvc@example.test\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("MockMvc Owner"))
                .andReturn();

        String body = createResult.getResponse().getContentAsString();
        Owner created = ownerRepository.findAll().stream()
                .filter(o -> "mockmvc@example.test".equals(o.getEmail()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(delete("/api/owners/" + created.getId())
                        .with(user("clinic_manager").roles("MANAGER"))
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
