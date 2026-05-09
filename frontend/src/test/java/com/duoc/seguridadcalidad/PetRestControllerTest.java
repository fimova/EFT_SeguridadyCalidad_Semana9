package com.duoc.seguridadcalidad;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.http.MediaType;

@WebMvcTest(PetRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class PetRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BackendService backendService;

    @MockitoBean
    private JwtCookieService jwtCookieService;

    @Test
    void getAll_shouldReturnPets() throws Exception {
        List<Map<String, Object>> pets = List.of(Map.of("name", "Firulais"));

        when(backendService.getPets()).thenReturn(pets);

        mockMvc.perform(get("/api/pets"))
                .andExpect(status().isOk());
    }

    @Test
    void getAvailable_shouldReturnPets() throws Exception {
        when(backendService.getAvailablePets()).thenReturn(List.of());

        mockMvc.perform(get("/api/pets/available"))
                .andExpect(status().isOk());
    }

    @Test
    void create_shouldReturnUnauthorized_whenNoToken() throws Exception {

        when(jwtCookieService.extractToken(any())).thenReturn(null);

        mockMvc.perform(post("/api/pets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_shouldReturnCreated_whenTokenPresent() throws Exception {

        when(jwtCookieService.extractToken(any())).thenReturn("token123");
        when(backendService.createPet(any(), any())).thenReturn(Map.of("id", 1));

        mockMvc.perform(post("/api/pets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isCreated());
    }

    @Test
    void delete_shouldReturnUnauthorized_whenNoToken() throws Exception {

        when(jwtCookieService.extractToken(any())).thenReturn(null);

        mockMvc.perform(delete("/api/pets/1"))
                .andExpect(status().isUnauthorized());
    }
}