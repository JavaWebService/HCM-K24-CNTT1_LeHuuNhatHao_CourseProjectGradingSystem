package com.example.coursegrading.controller;

import com.example.coursegrading.dto.*;
import com.example.coursegrading.exception.GlobalExceptionHandler;
import com.example.coursegrading.model.Role;
import com.example.coursegrading.service.AuthService;
import com.example.coursegrading.security.JwtService;
import com.example.coursegrading.security.TokenBlacklistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class, excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class, UserDetailsServiceAutoConfiguration.class})
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private TokenBlacklistService tokenBlacklistService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    void register_Returns201() throws Exception {
        when(authService.register(any())).thenReturn(new UserResponse(1L, "student1", "Student One", "student1@example.com", Role.STUDENT, true, null));
        RegisterRequest request = new RegisterRequest("Student One", "student1", "student1@example.com", "123456");

        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("student1"));
    }

    @Test
    void login_Returns200WithTokens() throws Exception {
        when(authService.login(any())).thenReturn(new AuthResponse("Student One", "access-token", "refresh-token", Role.STUDENT));
        LoginRequest request = new LoginRequest("student1", "123456");

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("access-token"));
    }

    @Test
    void refresh_Returns200WithNewToken() throws Exception {
        when(authService.refresh(any())).thenReturn(new TokenResponse("new-access", "new-refresh"));
        RefreshRequest request = new RefreshRequest("old-refresh");

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.refreshToken").value("new-refresh"));
    }

    @Test
    void forgotPassword_Returns200() throws Exception {
        when(authService.forgotPassword(any())).thenReturn(new ForgotPasswordResponse("reset-token"));
        ForgotPasswordRequest request = new ForgotPasswordRequest("student1@example.com");

        mockMvc.perform(post("/api/v1/auth/forgot-password").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.developmentResetToken").value("reset-token"));
    }

    @Test
    void resetPassword_Returns200() throws Exception {
        doNothing().when(authService).resetPassword(any());
        ResetPasswordRequest request = new ResetPasswordRequest("reset-token", "newpassword");

        mockMvc.perform(post("/api/v1/auth/reset-password").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
