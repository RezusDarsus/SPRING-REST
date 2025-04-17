package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rezi.rest.api.AuthController;
import com.rezi.rest.api.TrainingController;
import com.rezi.rest.models.training.AddTrainingRequest;
import com.rezi.rest.service.TrainingService;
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

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(classes = com.rezi.rest.Main.class)
class TrainingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private TrainingService trainingService;

    private String validJsonBody() throws Exception {
        AddTrainingRequest req = new AddTrainingRequest();
        req.setTrainerUsername("trainer1");
        req.setTraineeUsername("trainee1");
        req.setTrainingName("Strength");
        req.setTrainingDate(LocalDate.of(2024, 4, 1));
        req.setTrainingDuration(60);
        return objectMapper.writeValueAsString(req);
    }

    @Test
    void testAddTrainingSuccess() throws Exception {
        AddTrainingRequest req = new AddTrainingRequest();
        req.setTrainerUsername("trainer1");
        req.setTraineeUsername("trainee1");
        req.setTrainingName("Strength");
        req.setTrainingDate(LocalDate.of(2024, 4, 1));
        req.setTrainingDuration(60);

        Mockito.when(userService.isInvalidPassword("trainer1", "pass")).thenReturn(false);
        Mockito.doNothing().when(trainingService).createTraining(Mockito.any(AddTrainingRequest.class));

        mockMvc.perform(post("/training")
                        .header("X-Username", "trainer1")
                        .header("X-Password", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void testAddTrainingUnauthorized() throws Exception {
        String json = validJsonBody();

        Mockito.when(userService.isInvalidPassword("trainer1", "wrongpass")).thenReturn(true);

        mockMvc.perform(post("/training")
                        .header("X-Username", "trainer1")
                        .header("X-Password", "wrongpass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void testAddTrainingForbidden() throws Exception {
        AddTrainingRequest req = new AddTrainingRequest();
        req.setTrainerUsername("trainerX");
        req.setTraineeUsername("traineeX");
        req.setTrainingName("Strength");
        req.setTrainingDate(LocalDate.of(2024, 4, 1));
        req.setTrainingDuration(60);

        Mockito.when(userService.isInvalidPassword("hacker", "pass")).thenReturn(false);

        mockMvc.perform(post("/training")
                        .header("X-Username", "hacker")
                        .header("X-Password", "pass")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

}
