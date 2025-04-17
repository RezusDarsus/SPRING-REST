package com.rezi.rest.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rezi.rest.entity.*;
import com.rezi.rest.repository.*;
import com.rezi.rest.service.*;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class injector {

    private final TrainingService trainingService;
    private final TrainerService trainerService;
    private final TraineeService traineeService;
    private final UserRepo userRepo;
    private final TrainingTypeRepo trainingTypeRepo;
    private final TrainerRepo trainerRepo;
    private final TraineeRepo traineeRepo;

    @Value("${data.storage}")
    private String dataFilePath;

    @PostConstruct
    public void loadData() {
        log.info("Loading data from: {}", dataFilePath);

        try {
            File file = new File(dataFilePath);
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            DataWrapper dataWrapper = objectMapper.readValue(file, DataWrapper.class);

            for (TrainingType trainingType : dataWrapper.getTrainingTypes()) {
                trainingTypeRepo.findByTrainingTypeName(trainingType.getTrainingTypeName())
                        .orElseGet(() -> trainingTypeRepo.save(trainingType));
            }

            for (Trainer trainerData : dataWrapper.getTrainers()) {
                User user = trainerData.getUser();

                User existingUser = userRepo.findByUsername(user.getUserName())
                        .orElseGet(() -> userRepo.save(user));

                TrainingType spec = trainingTypeRepo.findByTrainingTypeName(
                        trainerData.getSpecialization().getTrainingTypeName()
                ).orElseGet(() -> trainingTypeRepo.save(trainerData.getSpecialization()));

                trainerData.setUser(existingUser);
                trainerData.setSpecialization(spec);

                if (!trainerRepo.existsByUser_UserName(existingUser.getUserName())) {
                    Trainer savedTrainer = trainerService.createTrainer(trainerData);
                    log.info("Created Trainer: {}", savedTrainer.getUser().getUserName());
                }
            }


            for (Trainer trainerData : dataWrapper.getTrainers()) {
                User user = trainerData.getUser();

                User tempUser = user;
                User foundOrSavedUser = userRepo.findByUsername(user.getUserName())
                        .orElseGet(() -> userRepo.save(tempUser));

                TrainingType specialization = trainingTypeRepo.findByTrainingTypeName(
                        trainerData.getSpecialization().getTrainingTypeName()
                ).orElseThrow(() -> new IllegalArgumentException("Specialization not found"));

                trainerData.setUser(foundOrSavedUser);
                trainerData.setSpecialization(specialization);

                if (!trainerRepo.existsByUser_UserName(foundOrSavedUser.getUserName())) {
                    Trainer savedTrainer = trainerService.createTrainer(trainerData);
                    log.info("Created Trainer: {}", savedTrainer.getUser().getUserName());
                } else {
                    log.info("Trainer already exists: {}", foundOrSavedUser.getUserName());
                }
            }

            for (TrainingData trainingData : dataWrapper.getTrainings()) {
                Trainee trainee = traineeRepo.findByUsername(
                        trainingData.getTrainee().getUser().getUserName()
                ).orElseThrow(() -> new IllegalArgumentException("Trainee not found"));

                Trainer trainer = trainerRepo.findByUsername(
                        trainingData.getTrainer().getUser().getUserName()
                ).orElseThrow(() -> new IllegalArgumentException("Trainer not found"));

                TrainingType trainingType = trainingTypeRepo.findByTrainingTypeName(
                        trainingData.getTrainingType().getTrainingTypeName()
                ).orElseThrow(() -> new IllegalArgumentException("TrainingType not found"));

                Training training = new Training(
                        trainingData.getTrainingId(),
                        trainee,
                        trainer,
                        trainingType,
                        trainingData.getTrainingName(),
                        trainingData.getTrainingDate(),
                        trainingData.getTrainingDurationMinutes()
                );
                Training savedTraining = trainingService.createTraining(training);
                log.info("Created Training: {}", savedTraining.getTrainingName());
            }

        } catch (IOException e) {
            log.error("Error reading data file: {}", e.getMessage());
        }
    }

    @Getter
    @Data
    static class DataWrapper {
        private List<TrainingType> trainingTypes;
        private List<Trainee> trainees;
        private List<Trainer> trainers;
        private List<TrainingData> trainings;
    }

    @Getter
    static class TrainingData {
        private int trainingId;
        private Trainee trainee;
        private Trainer trainer;
        private String trainingName;
        private TrainingType trainingType;
        private LocalDate trainingDate;
        private Long trainingDurationMinutes;
    }

}
