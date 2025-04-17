package com.rezi.rest.service;


import com.rezi.rest.config.CustomMetricsConfig;
import com.rezi.rest.models.trainee.TraineeProfileResponse;
import com.rezi.rest.models.trainer.TrainerShortInfo;
import com.rezi.rest.entity.Trainee;
import com.rezi.rest.entity.Trainer;
import com.rezi.rest.repository.TraineeRepo;
import com.rezi.rest.repository.TrainerRepo;
import com.rezi.rest.repository.UserRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@Log
@RequiredArgsConstructor
public class TraineeService {
    private final TraineeRepo traineeRepo;
    private final TrainerRepo trainerRepo;
    private final UserRepo userRepo;

    private final CustomMetricsConfig customMetrics;

    public Trainee createTrainee(Trainee trainee) {
        Trainee saved = traineeRepo.save(trainee);
        customMetrics.incrementTraineeRegistered();
        log.info("created Trainee");
        return saved;
    }

    public void deleteTrainee(String username) {
        traineeRepo.deleteByUsername(username);
        log.info("deleting trainee with ID");
    }
    public Optional<Trainee> getTraineeByUsername(String username) {
            Optional<Trainee> trainee = traineeRepo.findByUsername(username);
            if (trainee.isPresent()) {
                log.info("select trainee with username");
            }else
                log.warning("no user found");
        return trainee;
    }
    public Trainee updateTrainee(@Valid Trainee trainee) {
        Trainee existingTrainee = traineeRepo.findByUsername(trainee.getUser().getUserName())
                .orElseThrow(() -> {
                    log.warning("No trainee found with username '" + trainee.getUser().getUserName() + "'");
                    return new IllegalArgumentException("Trainee not found");
                });

        log.info("Updating trainee with username");

        existingTrainee.setAddress(trainee.getAddress());
        existingTrainee.setDateOfBirth(trainee.getDateOfBirth());
        existingTrainee.setUser(trainee.getUser());

        return traineeRepo.save(existingTrainee);
    }
    public Optional<TraineeProfileResponse> getTraineeProfile(String username) {
        return traineeRepo.findByUsername(username)
                .map(this::mapToDto);
    }
    private TraineeProfileResponse mapToDto(Trainee trainee) {
        TraineeProfileResponse dto = new TraineeProfileResponse();
        dto.setFirstName(trainee.getUser().getFirstName());
        dto.setLastName(trainee.getUser().getLastName());
        dto.setDateOfBirth(trainee.getDateOfBirth());
        dto.setAddress(trainee.getAddress());

        List<Trainer> trainers = trainerRepo.findByTraineeUsername(trainee.getUser().getUserName());

        dto.setTrainers(
                trainers.stream().map(trainer -> {
                    TrainerShortInfo info = new TrainerShortInfo();
                    info.setUsername(trainer.getUser().getUserName());
                    info.setFirstName(trainer.getUser().getFirstName());
                    info.setLastName(trainer.getUser().getLastName());
                    info.setSpecialization(trainer.getSpecialization().getTrainingTypeName());
                    return info;
                }).toList()
        );

        return dto;
    }





}
