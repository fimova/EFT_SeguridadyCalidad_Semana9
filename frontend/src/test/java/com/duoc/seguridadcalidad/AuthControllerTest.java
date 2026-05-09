package com.duoc.seguridadcalidad;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.http.MediaType;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BackendService backendService;

    @MockitoBean
    private JwtCookieService jwtCookieService;

    @Test
    void login_shouldReturnNoContent_whenSuccess() throws Exception {

        AuthResponse res = new AuthResponse("token123");

        when(backendService.login(any())).thenReturn(res);
        when(jwtCookieService.createAuthCookie(any()))
                .thenReturn(ResponseCookie.from("jwt", "token123").build());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user\",\"password\":\"pass\"}"))
                .andExpect(status().isNoContent());
    }

    @Test
    void login_shouldReturnStatusFromBackend_whenHttpException() throws Exception {

        when(backendService.login(any()))
                .thenThrow(new HttpClientErrorException(HttpStatus.UNAUTHORIZED, "Invalid"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"bad\",\"password\":\"bad\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_shouldReturn503_whenBackendDown() throws Exception {

        when(backendService.login(any()))
                .thenThrow(new ResourceAccessException("down"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user\",\"password\":\"pass\"}"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void login_shouldReturn500_whenUnexpectedError() throws Exception {

        when(backendService.login(any()))
                .thenThrow(new RuntimeException());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user\",\"password\":\"pass\"}"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void session_shouldReturnUnauthorized_whenNoToken() throws Exception {

        when(jwtCookieService.extractToken(any())).thenReturn(null);

        mockMvc.perform(get("/api/auth/session"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void session_shouldReturnNoContent_whenTokenExists() throws Exception {

        when(jwtCookieService.extractToken(any())).thenReturn("token");

        mockMvc.perform(get("/api/auth/session"))
                .andExpect(status().isNoContent());
    }

    @Test
    void logout_shouldReturnNoContent() throws Exception {

        when(jwtCookieService.clearAuthCookie())
                .thenReturn(ResponseCookie.from("jwt", "").build());

        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent());
    }
}
