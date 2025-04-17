package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rezi.rest.api.AuthController;
import com.rezi.rest.models.auth.ChangePasswordRequest;
import com.rezi.rest.models.auth.LoginRequest;
import com.rezi.rest.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(classes = com.rezi.rest.Main.class)

class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private UserService userService;

    @Test
    void loginSuccess() throws Exception {
        LoginRequest request = new LoginRequest("alex", "password123");
        Mockito.when(userService.isInvalidPassword("alex", "password123")).thenReturn(false);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    void loginFailure() throws Exception {
        LoginRequest request = new LoginRequest("matt", "wrongpass");
        Mockito.when(userService.isInvalidPassword("matt", "wrongpass")).thenReturn(true);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void changePasswordSuccess() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest("lucas", "oldpass", "newpass");
        Mockito.doNothing().when(userService).updatePassword("lucas", "oldpass", "newpass");

        mockMvc.perform(put("/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully"));
    }

    @Test
    void changePasswordFailure() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest("lucas", "wrongold", "newpass");
        Mockito.doThrow(new IllegalArgumentException("Old password is incorrect"))
                .when(userService).updatePassword("lucas", "wrongold", "newpass");

        mockMvc.perform(put("/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Old password is incorrect"));
    }

}
